package com.skysoftsolutions.localaiapp.core.database

import android.content.Context
import androidx.room.Room
import androidx.test.core.app.ApplicationProvider
import androidx.test.ext.junit.runners.AndroidJUnit4
import com.skysoftsolutions.localaiapp.core.database.dao.ChantDao
import com.skysoftsolutions.localaiapp.core.database.dao.SankalpDao
import com.skysoftsolutions.localaiapp.core.database.entity.DailyChantSummaryEntity
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.runBlocking
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith

@RunWith(AndroidJUnit4::class)
class RadheRadheDatabaseTest {

    private lateinit var db: RadheRadheDatabase
    private lateinit var chantDao: ChantDao
    private lateinit var sankalpDao: SankalpDao

    @Before
    fun setup() {
        val context = ApplicationProvider.getApplicationContext<Context>()
        db = Room.inMemoryDatabaseBuilder(context, RadheRadheDatabase::class.java)
            .allowMainThreadQueries()
            .build()
        chantDao = db.chantDao()
        sankalpDao = db.sankalpDao()
    }

    @After
    fun teardown() {
        db.close()
    }

    @Test
    fun rapid108Taps_completesMalaWithoutLosingAnyCountOrDuplicatingSession() = runBlocking {
        val today = "2026-04-15"
        var malaCompletedTimes = 0

        for (i in 1..108) {
            val res = chantDao.applyChantDeltaTransaction(
                todayKey = today,
                delta = 1L,
                dailyGoal = 108L,
                defaultSessionTarget = 108,
                nowMillis = 1_000_000L + i
            )
            if (res.completedMalaIncremented) {
                malaCompletedTimes++
            }
        }

        val state = chantDao.getActiveState()!!
        val summary = chantDao.getDailySummary(today)!!
        val sessions = chantDao.getAllSessionsOnce()

        assertEquals(1, malaCompletedTimes)
        assertEquals(0, state.currentMalaBeads)
        assertEquals(108L, state.sessionChantCount)
        assertEquals(1, state.sessionMalasCompleted)
        assertEquals(108L, summary.totalChants)
        assertEquals(1, summary.completedMalas)
        assertTrue(summary.goalCompleted)
        assertEquals(1, sessions.size)
        assertEquals(108L, sessions.first().chantCount)
    }

    @Test
    fun decrementFloor_neverProducesNegativeCounts() = runBlocking {
        val today = "2026-04-15"
        chantDao.applyChantDeltaTransaction(today, 1L, 108L, 108, 1000L)
        chantDao.applyChantDeltaTransaction(today, -1L, 108L, 108, 1001L)
        chantDao.applyChantDeltaTransaction(today, -1L, 108L, 108, 1002L)

        val state = chantDao.getActiveState()!!
        val summary = chantDao.getDailySummary(today)!!

        assertEquals(0, state.currentMalaBeads)
        assertEquals(0L, state.sessionChantCount)
        assertEquals(0L, summary.totalChants)
    }

    @Test
    fun changingDailySankalp_preservesRecordedChants() = runBlocking {
        val today = "2026-04-15"
        repeat(54) { idx ->
            chantDao.applyChantDeltaTransaction(today, 1L, 108L, 108, 2000L + idx)
        }

        sankalpDao.setActiveGoalTransaction(
            dailyTarget = 1_008L,
            todayKey = today,
            nowMillis = 5000L,
            chantDao = chantDao
        )

        val summary = chantDao.getDailySummary(today)!!
        val activeSankalp = sankalpDao.getActiveSankalp()!!

        assertEquals(54L, summary.totalChants)
        assertEquals(1_008L, summary.dailyGoal)
        assertFalse(summary.goalCompleted)
        assertEquals(1_008L, activeSankalp.dailyTarget)
    }

    @Test
    fun midnightTransition_startsFreshDayWhileKeepingPreviousDayIntact() = runBlocking {
        val day1 = "2026-04-15"
        val day2 = "2026-04-16"

        repeat(20) {
            chantDao.applyChantDeltaTransaction(day1, 1L, 108L, 108, 10_000L + it)
        }
        repeat(5) {
            chantDao.applyChantDeltaTransaction(day2, 1L, 108L, 108, 90_000L + it)
        }

        val day1Summary = chantDao.getDailySummary(day1)!!
        val day2Summary = chantDao.getDailySummary(day2)!!
        val state = chantDao.getActiveState()!!

        assertEquals(20L, day1Summary.totalChants)
        assertEquals(5L, day2Summary.totalChants)
        assertEquals(day2, state.activeDateKey)
        assertEquals(5L, state.sessionChantCount)
    }

    @Test
    fun replaceBackupDataTransaction_restoresSummariesAndClearsOldState() = runBlocking {
        chantDao.applyChantDeltaTransaction("2026-04-15", 10L, 108L, 108, 1000L)

        val restored = listOf(
            DailyChantSummaryEntity("2026-04-10", 216L, 2, 108L, true, 5000L),
            DailyChantSummaryEntity("2026-04-11", 108L, 1, 108L, true, 6000L)
        )
        chantDao.replaceBackupDataTransaction(summaries = restored, sessions = emptyList())

        val summaries = chantDao.observeAllDailySummaries().first()
        assertEquals(2, summaries.size)
        assertEquals(324L, chantDao.observeLifetimeTotalChants().first())
    }
}
