package com.skysoftsolutions.localaiapp.feature.home.data.repository

import com.skysoftsolutions.localaiapp.core.common.DateUtils
import com.skysoftsolutions.localaiapp.core.database.dao.ChantDao
import com.skysoftsolutions.localaiapp.core.database.dao.ChantMutationResult
import com.skysoftsolutions.localaiapp.core.database.dao.FavoriteDao
import com.skysoftsolutions.localaiapp.core.database.dao.ReminderDao
import com.skysoftsolutions.localaiapp.core.database.dao.SankalpDao
import com.skysoftsolutions.localaiapp.core.database.entity.ChantSessionEntity
import com.skysoftsolutions.localaiapp.core.database.entity.DailyChantSummaryEntity
import com.skysoftsolutions.localaiapp.core.database.entity.SankalpEntity
import com.skysoftsolutions.localaiapp.core.datastore.UserPreferencesDataStore
import com.skysoftsolutions.localaiapp.feature.home.domain.model.HomeDashboardStats
import com.skysoftsolutions.localaiapp.feature.home.domain.model.JaapLiveState
import com.skysoftsolutions.localaiapp.feature.home.domain.repository.SadhanaRepository
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.NonCancellable
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.currentCoroutineContext
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.isActive
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock
import kotlinx.coroutines.withContext
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class SadhanaRepositoryImpl @Inject constructor(
    private val chantDao: ChantDao,
    private val sankalpDao: SankalpDao,
    private val reminderDao: ReminderDao,
    private val favoriteDao: FavoriteDao,
    private val preferencesDataStore: UserPreferencesDataStore
) : SadhanaRepository {

    private val writeMutex = Mutex()
    private val persistenceScope = CoroutineScope(SupervisorJob() + Dispatchers.IO)

    /**
     * Emits the current ISO date key immediately and refreshes on midnight boundaries.
     */
    private fun observeCurrentDateKey(): Flow<String> = flow {
        while (currentCoroutineContext().isActive) {
            emit(DateUtils.todayKey())
            delay(15_000L)
        }
    }.distinctUntilChanged()

    @OptIn(ExperimentalCoroutinesApi::class)
    override fun observeHomeDashboardStats(): Flow<HomeDashboardStats> {
        return observeCurrentDateKey().flatMapLatest { todayKey ->
            combine(
                chantDao.observeDailySummary(todayKey),
                chantDao.observeLifetimeTotalChants(),
                chantDao.observeLifetimeTotalMalas(),
                chantDao.observeActiveDateKeys(),
                preferencesDataStore.preferencesFlow,
                reminderDao.observeReminders()
            ) { values ->
                val todaySummary = values[0] as DailyChantSummaryEntity?
                val lifetimeChants = values[1] as Long
                val lifetimeMalas = values[2] as Int
                @Suppress("UNCHECKED_CAST")
                val activeDates = values[3] as List<String>
                val prefs = values[4] as com.skysoftsolutions.localaiapp.core.datastore.UserPreferences
                @Suppress("UNCHECKED_CAST")
                val reminders = values[5] as List<com.skysoftsolutions.localaiapp.core.database.entity.ReminderEntity>

                HomeDashboardStats(
                    todayChants = todaySummary?.totalChants ?: 0L,
                    todayMalas = todaySummary?.completedMalas ?: 0,
                    dailyGoal = prefs.dailyGoal.coerceAtLeast(1L),
                    currentStreak = DateUtils.calculateCurrentStreak(activeDates),
                    longestStreak = DateUtils.calculateLongestStreak(activeDates),
                    lifetimeChants = lifetimeChants,
                    lifetimeMalas = lifetimeMalas,
                    hasEnabledReminders = prefs.reminderNotificationsEnabled && reminders.any { it.isEnabled }
                )
            }
        }
    }

    @OptIn(ExperimentalCoroutinesApi::class)
    override fun observeJaapLiveState(): Flow<JaapLiveState> {
        return observeCurrentDateKey().flatMapLatest { todayKey ->
            combine(
                chantDao.observeActiveState(),
                chantDao.observeDailySummary(todayKey),
                preferencesDataStore.preferencesFlow
            ) { activeState, todaySummary, prefs ->
                val isSameDay = activeState?.activeDateKey == todayKey
                JaapLiveState(
                    activeDateKey = todayKey,
                    currentMalaBeads = if (isSameDay) activeState!!.currentMalaBeads else 0,
                    sessionChantCount = if (isSameDay) activeState!!.sessionChantCount else 0L,
                    sessionMalasCompleted = if (isSameDay) activeState!!.sessionMalasCompleted else 0,
                    sessionTarget = activeState?.sessionTarget ?: 108,
                    todayTotalChants = todaySummary?.totalChants ?: 0L,
                    todayCompletedMalas = todaySummary?.completedMalas ?: 0,
                    dailyGoal = prefs.dailyGoal.coerceAtLeast(1L)
                )
            }
        }
    }

    override fun observeAllDailySummaries(): Flow<List<DailyChantSummaryEntity>> =
        chantDao.observeAllDailySummaries()

    override fun observeRecentSessions(limit: Int): Flow<List<ChantSessionEntity>> =
        chantDao.observeRecentSessions(limit)

    override fun observeActiveSankalp(): Flow<SankalpEntity?> =
        sankalpDao.observeActiveSankalp()

    override fun observeAllSankalps(): Flow<List<SankalpEntity>> =
        sankalpDao.observeAllSankalps()

    override suspend fun applyChantDelta(delta: Long): ChantMutationResult {
        return withContext(persistenceScope.coroutineContext + NonCancellable) {
            writeMutex.withLock {
                val goal = preferencesDataStore.preferencesFlow.first().dailyGoal
                chantDao.applyChantDeltaTransaction(
                    todayKey = DateUtils.todayKey(),
                    delta = delta,
                    dailyGoal = goal,
                    defaultSessionTarget = 108,
                    nowMillis = System.currentTimeMillis()
                )
            }
        }
    }

    override suspend fun resetCurrentSession() {
        withContext(persistenceScope.coroutineContext + NonCancellable) {
            writeMutex.withLock {
                chantDao.resetCurrentSessionTransaction(
                    todayKey = DateUtils.todayKey(),
                    nowMillis = System.currentTimeMillis()
                )
            }
        }
    }

    override suspend fun startNewSession() {
        withContext(persistenceScope.coroutineContext + NonCancellable) {
            writeMutex.withLock {
                chantDao.startNewSessionTransaction(
                    todayKey = DateUtils.todayKey(),
                    nowMillis = System.currentTimeMillis()
                )
            }
        }
    }

    override suspend fun updateSessionTarget(target: Int) {
        withContext(persistenceScope.coroutineContext + NonCancellable) {
            writeMutex.withLock {
                chantDao.updateSessionTargetTransaction(
                    todayKey = DateUtils.todayKey(),
                    target = target.coerceAtLeast(0),
                    nowMillis = System.currentTimeMillis()
                )
            }
        }
    }

    override suspend fun updateDailySankalp(dailyTarget: Long) {
        withContext(persistenceScope.coroutineContext + NonCancellable) {
            writeMutex.withLock {
                val safeGoal = dailyTarget.coerceAtLeast(1L)
                preferencesDataStore.setDailyGoal(safeGoal)
                sankalpDao.setActiveGoalTransaction(
                    dailyTarget = safeGoal,
                    todayKey = DateUtils.todayKey(),
                    nowMillis = System.currentTimeMillis(),
                    chantDao = chantDao
                )
            }
        }
    }

    override suspend fun resetAllSadhanaData() {
        withContext(persistenceScope.coroutineContext + NonCancellable) {
            writeMutex.withLock {
                chantDao.clearAllSessions()
                chantDao.clearAllDailySummaries()
                chantDao.clearActiveState()
                sankalpDao.clearAll()
                favoriteDao.clearAll()
                preferencesDataStore.resetDefaultsKeepOnboarding()
            }
        }
    }
}
