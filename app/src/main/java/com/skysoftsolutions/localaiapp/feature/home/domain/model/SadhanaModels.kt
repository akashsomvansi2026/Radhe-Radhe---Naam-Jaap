package com.skysoftsolutions.localaiapp.feature.home.domain.model

data class HomeDashboardStats(
    val todayChants: Long = 0L,
    val todayMalas: Int = 0,
    val dailyGoal: Long = 108L,
    val currentStreak: Int = 0,
    val longestStreak: Int = 0,
    val lifetimeChants: Long = 0L,
    val lifetimeMalas: Int = 0,
    val hasEnabledReminders: Boolean = false
)

data class JaapLiveState(
    val activeDateKey: String = "",
    val currentMalaBeads: Int = 0,
    val sessionChantCount: Long = 0L,
    val sessionMalasCompleted: Int = 0,
    val sessionTarget: Int = 108,
    val todayTotalChants: Long = 0L,
    val todayCompletedMalas: Int = 0,
    val dailyGoal: Long = 108L
)
