package com.skysoftsolutions.localaiapp.core.database.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Transaction
import androidx.room.Update
import com.skysoftsolutions.localaiapp.core.database.entity.ActiveJaapStateEntity
import com.skysoftsolutions.localaiapp.core.database.entity.ChantSessionEntity
import com.skysoftsolutions.localaiapp.core.database.entity.DailyChantSummaryEntity
import com.skysoftsolutions.localaiapp.core.database.entity.FavoriteEntity
import com.skysoftsolutions.localaiapp.core.database.entity.ReminderEntity
import com.skysoftsolutions.localaiapp.core.database.entity.SankalpEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface ChantDao {
    @Query("SELECT * FROM active_jaap_state WHERE id = 1")
    fun observeActiveState(): Flow<ActiveJaapStateEntity?>

    @Query("SELECT * FROM active_jaap_state WHERE id = 1")
    suspend fun getActiveState(): ActiveJaapStateEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertActiveState(state: ActiveJaapStateEntity)

    @Query("SELECT * FROM daily_chant_summaries WHERE dateKey = :dateKey")
    fun observeDailySummary(dateKey: String): Flow<DailyChantSummaryEntity?>

    @Query("SELECT * FROM daily_chant_summaries WHERE dateKey = :dateKey")
    suspend fun getDailySummary(dateKey: String): DailyChantSummaryEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertDailySummary(summary: DailyChantSummaryEntity)

    @Query("SELECT * FROM daily_chant_summaries ORDER BY dateKey DESC")
    fun observeAllDailySummaries(): Flow<List<DailyChantSummaryEntity>>

    @Query("SELECT * FROM daily_chant_summaries ORDER BY dateKey DESC")
    suspend fun getAllDailySummariesOnce(): List<DailyChantSummaryEntity>

    @Query("SELECT COALESCE(SUM(totalChants), 0) FROM daily_chant_summaries")
    fun observeLifetimeTotalChants(): Flow<Long>

    @Query("SELECT COALESCE(SUM(completedMalas), 0) FROM daily_chant_summaries")
    fun observeLifetimeTotalMalas(): Flow<Int>

    @Query("SELECT dateKey FROM daily_chant_summaries WHERE totalChants > 0 ORDER BY dateKey DESC")
    fun observeActiveDateKeys(): Flow<List<String>>

    @Query("SELECT * FROM chant_sessions ORDER BY startedAtMillis DESC LIMIT :limit")
    fun observeRecentSessions(limit: Int = 100): Flow<List<ChantSessionEntity>>

    @Query("SELECT * FROM chant_sessions WHERE dateKey = :dateKey ORDER BY startedAtMillis DESC")
    fun observeSessionsForDate(dateKey: String): Flow<List<ChantSessionEntity>>

    @Query("SELECT * FROM chant_sessions ORDER BY startedAtMillis DESC")
    suspend fun getAllSessionsOnce(): List<ChantSessionEntity>

    @Query("SELECT * FROM chant_sessions WHERE id = :id")
    suspend fun getSessionById(id: Long): ChantSessionEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertSession(session: ChantSessionEntity): Long

    @Update
    suspend fun updateSession(session: ChantSessionEntity)

    @Query("DELETE FROM chant_sessions")
    suspend fun clearAllSessions()

    @Query("DELETE FROM daily_chant_summaries")
    suspend fun clearAllDailySummaries()

    @Query("DELETE FROM active_jaap_state")
    suspend fun clearActiveState()

    @Transaction
    suspend fun applyChantDeltaTransaction(
        todayKey: String,
        delta: Long,
        dailyGoal: Long,
        defaultSessionTarget: Int,
        nowMillis: Long
    ): ChantMutationResult {
        val prevState = getActiveState()
        val isNewDay = prevState == null || prevState.activeDateKey != todayKey
        val sessionTarget = prevState?.sessionTarget ?: defaultSessionTarget

        // Prevent negative session/mala counts
        val currentBeadsBase = if (isNewDay) 0 else prevState!!.currentMalaBeads
        val sessionCountBase = if (isNewDay) 0L else prevState!!.sessionChantCount
        val sessionMalasBase = if (isNewDay) 0 else prevState!!.sessionMalasCompleted

        val existingSummary = getDailySummary(todayKey)
        val prevDailyTotal = existingSummary?.totalChants ?: 0L

        if (delta < 0 && prevDailyTotal <= 0L && sessionCountBase <= 0L) {
            // Nothing to decrement
            return ChantMutationResult(
                newMalaBeads = 0,
                completedMalaIncremented = false,
                completedDailyGoalNow = false
            )
        }

        val newDailyTotal = (prevDailyTotal + delta).coerceAtLeast(0L)
        val newDailyMalas = (newDailyTotal / 108L).toInt()
        val wasGoalCompleted = existingSummary?.goalCompleted ?: false
        val isGoalNowCompleted = newDailyTotal >= dailyGoal.coerceAtLeast(1L)

        upsertDailySummary(
            DailyChantSummaryEntity(
                dateKey = todayKey,
                totalChants = newDailyTotal,
                completedMalas = newDailyMalas,
                dailyGoal = dailyGoal.coerceAtLeast(1L),
                goalCompleted = isGoalNowCompleted,
                updatedAtMillis = nowMillis
            )
        )

        var newBeads = currentBeadsBase + delta.toInt()
        var newSessionMalas = sessionMalasBase
        var malaCompletedNow = false

        if (delta > 0) {
            while (newBeads >= 108) {
                newBeads -= 108
                newSessionMalas += 1
                malaCompletedNow = true
            }
        } else if (delta < 0) {
            if (newBeads < 0) {
                if (newSessionMalas > 0) {
                    newSessionMalas -= 1
                    newBeads = (108 + newBeads).coerceIn(0, 107)
                } else {
                    newBeads = 0
                }
            }
        }

        val newSessionCount = (sessionCountBase + delta).coerceAtLeast(0L)

        // Upsert current active session cleanly without duplicates
        val activeSessionId = if (!isNewDay && prevState != null && prevState.activeSessionId > 0L) {
            val existingSession = getSessionById(prevState.activeSessionId)
            if (existingSession != null && existingSession.dateKey == todayKey) {
                updateSession(
                    existingSession.copy(
                        endedAtMillis = nowMillis,
                        chantCount = newSessionCount,
                        malasCompleted = newSessionMalas,
                        sessionTarget = sessionTarget
                    )
                )
                existingSession.id
            } else {
                insertSession(
                    ChantSessionEntity(
                        dateKey = todayKey,
                        startedAtMillis = nowMillis,
                        endedAtMillis = nowMillis,
                        chantCount = newSessionCount,
                        malasCompleted = newSessionMalas,
                        sessionTarget = sessionTarget
                    )
                )
            }
        } else if (newSessionCount > 0L) {
            insertSession(
                ChantSessionEntity(
                    dateKey = todayKey,
                    startedAtMillis = nowMillis,
                    endedAtMillis = nowMillis,
                    chantCount = newSessionCount,
                    malasCompleted = newSessionMalas,
                    sessionTarget = sessionTarget
                )
            )
        } else {
            0L
        }

        upsertActiveState(
            ActiveJaapStateEntity(
                id = 1,
                activeDateKey = todayKey,
                currentMalaBeads = newBeads.coerceIn(0, 107),
                sessionChantCount = newSessionCount,
                sessionMalasCompleted = newSessionMalas,
                sessionTarget = sessionTarget,
                activeSessionId = activeSessionId,
                updatedAtMillis = nowMillis
            )
        )

        return ChantMutationResult(
            newMalaBeads = newBeads.coerceIn(0, 107),
            completedMalaIncremented = malaCompletedNow,
            completedDailyGoalNow = !wasGoalCompleted && isGoalNowCompleted
        )
    }

    @Transaction
    suspend fun resetCurrentSessionTransaction(todayKey: String, nowMillis: Long) {
        val current = getActiveState()
        upsertActiveState(
            ActiveJaapStateEntity(
                id = 1,
                activeDateKey = todayKey,
                currentMalaBeads = 0,
                sessionChantCount = 0L,
                sessionMalasCompleted = 0,
                sessionTarget = current?.sessionTarget ?: 108,
                activeSessionId = 0L,
                updatedAtMillis = nowMillis
            )
        )
    }

    @Transaction
    suspend fun startNewSessionTransaction(todayKey: String, nowMillis: Long) {
        val current = getActiveState()
        upsertActiveState(
            ActiveJaapStateEntity(
                id = 1,
                activeDateKey = todayKey,
                currentMalaBeads = current?.currentMalaBeads ?: 0,
                sessionChantCount = 0L,
                sessionMalasCompleted = 0,
                sessionTarget = current?.sessionTarget ?: 108,
                activeSessionId = 0L,
                updatedAtMillis = nowMillis
            )
        )
    }

    @Transaction
    suspend fun updateSessionTargetTransaction(todayKey: String, target: Int, nowMillis: Long) {
        val current = getActiveState()
        val isNewDay = current == null || current.activeDateKey != todayKey
        upsertActiveState(
            ActiveJaapStateEntity(
                id = 1,
                activeDateKey = todayKey,
                currentMalaBeads = if (isNewDay) 0 else current!!.currentMalaBeads,
                sessionChantCount = if (isNewDay) 0L else current!!.sessionChantCount,
                sessionMalasCompleted = if (isNewDay) 0 else current!!.sessionMalasCompleted,
                sessionTarget = target,
                activeSessionId = if (isNewDay) 0L else current!!.activeSessionId,
                updatedAtMillis = nowMillis
            )
        )
    }

    @Transaction
    suspend fun replaceBackupDataTransaction(
        summaries: List<DailyChantSummaryEntity>,
        sessions: List<ChantSessionEntity>
    ) {
        clearAllSessions()
        clearAllDailySummaries()
        clearActiveState()
        summaries.forEach { upsertDailySummary(it) }
        sessions.forEach { insertSession(it.copy(id = 0L)) }
    }
}

data class ChantMutationResult(
    val newMalaBeads: Int,
    val completedMalaIncremented: Boolean,
    val completedDailyGoalNow: Boolean
)

@Dao
interface SankalpDao {
    @Query("SELECT * FROM sankalps WHERE isActive = 1 ORDER BY createdAtMillis DESC LIMIT 1")
    fun observeActiveSankalp(): Flow<SankalpEntity?>

    @Query("SELECT * FROM sankalps WHERE isActive = 1 ORDER BY createdAtMillis DESC LIMIT 1")
    suspend fun getActiveSankalp(): SankalpEntity?

    @Query("SELECT * FROM sankalps ORDER BY createdAtMillis DESC")
    fun observeAllSankalps(): Flow<List<SankalpEntity>>

    @Query("SELECT * FROM sankalps ORDER BY createdAtMillis DESC")
    suspend fun getAllSankalpsOnce(): List<SankalpEntity>

    @Query("UPDATE sankalps SET isActive = 0 WHERE isActive = 1")
    suspend fun deactivateAll()

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertSankalp(sankalp: SankalpEntity): Long

    @Query("DELETE FROM sankalps")
    suspend fun clearAll()

    @Transaction
    suspend fun setActiveGoalTransaction(
        dailyTarget: Long,
        todayKey: String,
        nowMillis: Long,
        chantDao: ChantDao
    ) {
        val safeTarget = dailyTarget.coerceAtLeast(1L)
        deactivateAll()
        insertSankalp(
            SankalpEntity(
                dailyTarget = safeTarget,
                effectiveFromDateKey = todayKey,
                createdAtMillis = nowMillis,
                isActive = true
            )
        )
        // Update today's summary goal WITHOUT erasing today's chant count!
        val existingToday = chantDao.getDailySummary(todayKey)
        if (existingToday != null) {
            chantDao.upsertDailySummary(
                existingToday.copy(
                    dailyGoal = safeTarget,
                    goalCompleted = existingToday.totalChants >= safeTarget,
                    updatedAtMillis = nowMillis
                )
            )
        }
    }
}

@Dao
interface ReminderDao {
    @Query("SELECT * FROM reminders ORDER BY hour ASC, minute ASC")
    fun observeReminders(): Flow<List<ReminderEntity>>

    @Query("SELECT * FROM reminders ORDER BY hour ASC, minute ASC")
    suspend fun getAllRemindersOnce(): List<ReminderEntity>

    @Query("SELECT * FROM reminders WHERE id = :id")
    suspend fun getReminderById(id: Long): ReminderEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertReminder(reminder: ReminderEntity): Long

    @Update
    suspend fun updateReminder(reminder: ReminderEntity)

    @Query("DELETE FROM reminders WHERE id = :id")
    suspend fun deleteReminder(id: Long)

    @Query("DELETE FROM reminders")
    suspend fun clearAll()
}

@Dao
interface FavoriteDao {
    @Query("SELECT * FROM favorites ORDER BY createdAtMillis DESC")
    fun observeFavorites(): Flow<List<FavoriteEntity>>

    @Query("SELECT * FROM favorites ORDER BY createdAtMillis DESC")
    suspend fun getAllFavoritesOnce(): List<FavoriteEntity>

    @Query("SELECT EXISTS(SELECT 1 FROM favorites WHERE id = :id)")
    fun observeIsFavorite(id: String): Flow<Boolean>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertFavorite(favorite: FavoriteEntity)

    @Query("DELETE FROM favorites WHERE id = :id")
    suspend fun deleteFavorite(id: String)

    @Query("DELETE FROM favorites")
    suspend fun clearAll()
}
