package com.skysoftsolutions.localaiapp.core.common

import java.time.Instant
import java.time.LocalDate
import java.time.ZoneId
import java.time.format.DateTimeFormatter
import java.util.Locale

object DateUtils {
    private val isoDateFormatter: DateTimeFormatter = DateTimeFormatter.ISO_LOCAL_DATE

    fun today(zoneId: ZoneId = ZoneId.systemDefault()): LocalDate = LocalDate.now(zoneId)

    fun todayKey(zoneId: ZoneId = ZoneId.systemDefault()): String =
        today(zoneId).format(isoDateFormatter)

    fun yesterdayKey(zoneId: ZoneId = ZoneId.systemDefault()): String =
        today(zoneId).minusDays(1).format(isoDateFormatter)

    fun toDateKey(date: LocalDate): String = date.format(isoDateFormatter)

    fun parseDateKey(dateKey: String): LocalDate? = runCatching {
        LocalDate.parse(dateKey, isoDateFormatter)
    }.getOrNull()

    fun dateKeyFromEpochMillis(
        epochMillis: Long,
        zoneId: ZoneId = ZoneId.systemDefault()
    ): String = Instant.ofEpochMilli(epochMillis).atZone(zoneId).toLocalDate().format(isoDateFormatter)

    fun formatDisplayDate(dateKey: String, locale: Locale = Locale.getDefault()): String {
        val date = parseDateKey(dateKey) ?: return dateKey
        val pattern = if (locale.language == "hi") "d MMM, yyyy" else "dd MMM yyyy"
        return date.format(DateTimeFormatter.ofPattern(pattern, locale))
    }

    fun formatShortDay(date: LocalDate, locale: Locale = Locale.getDefault()): String {
        return date.format(DateTimeFormatter.ofPattern("EEE", locale))
    }

    /**
     * Calculates current active streak. A streak stays alive if the user chanted today
     * OR chanted yesterday (giving the user all of today to continue it).
     */
    fun calculateCurrentStreak(
        activeDateKeys: Collection<String>,
        today: LocalDate = LocalDate.now()
    ): Int {
        val dates = activeDateKeys.mapNotNull(::parseDateKey).toHashSet()
        if (dates.isEmpty()) return 0

        var cursor = when {
            dates.contains(today) -> today
            dates.contains(today.minusDays(1)) -> today.minusDays(1)
            else -> return 0
        }

        var streak = 0
        while (dates.contains(cursor)) {
            streak++
            cursor = cursor.minusDays(1)
        }
        return streak
    }

    fun calculateLongestStreak(activeDateKeys: Collection<String>): Int {
        val sortedDates = activeDateKeys.mapNotNull(::parseDateKey).distinct().sorted()
        if (sortedDates.isEmpty()) return 0

        var best = 1
        var current = 1
        for (i in 1 until sortedDates.size) {
            if (sortedDates[i] == sortedDates[i - 1].plusDays(1)) {
                current++
                if (current > best) best = current
            } else {
                current = 1
            }
        }
        return best
    }
}
