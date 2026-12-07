package com.skysoftsolutions.localaiapp.core.database.entity

import androidx.room.Entity
import androidx.room.Index
import androidx.room.PrimaryKey

@Entity(
    tableName = "chant_sessions",
    indices = [
        Index(value = ["dateKey"]),
        Index(value = ["startedAtMillis"])
    ]
)
data class ChantSessionEntity(
    @PrimaryKey(autoGenerate = true)
    val id: Long = 0L,
    val dateKey: String,
    val startedAtMillis: Long,
    val endedAtMillis: Long,
    val chantCount: Long,
    val malasCompleted: Int,
    val sessionTarget: Int,
    val notes: String = ""
)

@Entity(
    tableName = "daily_chant_summaries",
    indices = [
        Index(value = ["goalCompleted"])
    ]
)
data class DailyChantSummaryEntity(
    @PrimaryKey
    val dateKey: String,
    val totalChants: Long,
    val completedMalas: Int,
    val dailyGoal: Long,
    val goalCompleted: Boolean,
    val updatedAtMillis: Long
)

@Entity(
    tableName = "sankalps",
    indices = [
        Index(value = ["effectiveFromDateKey"]),
        Index(value = ["isActive"])
    ]
)
data class SankalpEntity(
    @PrimaryKey(autoGenerate = true)
    val id: Long = 0L,
    val dailyTarget: Long,
    val effectiveFromDateKey: String,
    val createdAtMillis: Long,
    val isActive: Boolean = true
)

@Entity(
    tableName = "reminders",
    indices = [
        Index(value = ["isEnabled"])
    ]
)
data class ReminderEntity(
    @PrimaryKey(autoGenerate = true)
    val id: Long = 0L,
    val label: String,
    val hour: Int,
    val minute: Int,
    val isEnabled: Boolean = true,
    val soundEnabled: Boolean = true,
    val type: String = "CUSTOM",
    val createdAtMillis: Long = System.currentTimeMillis()
)

@Entity(
    tableName = "favorites",
    indices = [
        Index(value = ["category"])
    ]
)
data class FavoriteEntity(
    @PrimaryKey
    val id: String,
    val title: String,
    val category: String,
    val createdAtMillis: Long = System.currentTimeMillis()
)

/**
 * Single-row persisted counter state to guarantee zero lost counts across
 * app restart, process death, and rapid tapping.
 */
@Entity(tableName = "active_jaap_state")
data class ActiveJaapStateEntity(
    @PrimaryKey
    val id: Int = 1,
    val activeDateKey: String,
    val currentMalaBeads: Int = 0,
    val sessionChantCount: Long = 0L,
    val sessionMalasCompleted: Int = 0,
    val sessionTarget: Int = 108,
    val activeSessionId: Long = 0L,
    val updatedAtMillis: Long = System.currentTimeMillis()
)
