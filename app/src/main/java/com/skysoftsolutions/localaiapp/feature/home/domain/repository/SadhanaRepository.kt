package com.skysoftsolutions.localaiapp.feature.home.domain.repository

import com.skysoftsolutions.localaiapp.core.database.dao.ChantMutationResult
import com.skysoftsolutions.localaiapp.core.database.entity.ChantSessionEntity
import com.skysoftsolutions.localaiapp.core.database.entity.DailyChantSummaryEntity
import com.skysoftsolutions.localaiapp.core.database.entity.SankalpEntity
import com.skysoftsolutions.localaiapp.feature.home.domain.model.HomeDashboardStats
import com.skysoftsolutions.localaiapp.feature.home.domain.model.JaapLiveState
import kotlinx.coroutines.flow.Flow

interface SadhanaRepository {
    fun observeHomeDashboardStats(): Flow<HomeDashboardStats>
    fun observeJaapLiveState(): Flow<JaapLiveState>
    fun observeAllDailySummaries(): Flow<List<DailyChantSummaryEntity>>
    fun observeRecentSessions(limit: Int = 100): Flow<List<ChantSessionEntity>>
    fun observeActiveSankalp(): Flow<SankalpEntity?>
    fun observeAllSankalps(): Flow<List<SankalpEntity>>

    suspend fun applyChantDelta(delta: Long): ChantMutationResult
    suspend fun resetCurrentSession()
    suspend fun startNewSession()
    suspend fun updateSessionTarget(target: Int)
    suspend fun updateDailySankalp(dailyTarget: Long)
    suspend fun resetAllSadhanaData()
}
