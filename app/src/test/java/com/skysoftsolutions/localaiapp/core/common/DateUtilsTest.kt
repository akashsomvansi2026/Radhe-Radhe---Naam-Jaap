package com.skysoftsolutions.localaiapp.core.common

import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test
import java.time.LocalDate
import java.time.ZoneId
import java.time.ZonedDateTime

class DateUtilsTest {

    @Test
    fun calculateCurrentStreak_activeToday_countsConsecutiveDays() {
        val today = LocalDate.of(2026, 4, 15)
        val keys = listOf(
            "2026-04-15",
            "2026-04-14",
            "2026-04-13",
            "2026-04-11"
        )
        assertEquals(3, DateUtils.calculateCurrentStreak(keys, today))
    }

    @Test
    fun calculateCurrentStreak_onlyYesterdayActive_keepsStreakAlive() {
        val today = LocalDate.of(2026, 4, 15)
        val keys = listOf(
            "2026-04-14",
            "2026-04-13",
            "2026-04-12"
        )
        assertEquals(3, DateUtils.calculateCurrentStreak(keys, today))
    }

    @Test
    fun calculateCurrentStreak_missedYesterdayAndToday_returnsZero() {
        val today = LocalDate.of(2026, 4, 15)
        val keys = listOf("2026-04-13", "2026-04-12")
        assertEquals(0, DateUtils.calculateCurrentStreak(keys, today))
    }

    @Test
    fun calculateLongestStreak_findsMaxRunAcrossUnsortedDuplicates() {
        val keys = listOf(
            "2026-04-02",
            "2026-04-01",
            "2026-04-02",
            "2026-04-10",
            "2026-04-11",
            "2026-04-12",
            "2026-04-13",
            "2026-04-16"
        )
        assertEquals(4, DateUtils.calculateLongestStreak(keys))
    }

    @Test
    fun calculateLongestStreak_empty_returnsZero() {
        assertEquals(0, DateUtils.calculateLongestStreak(emptyList()))
    }

    @Test
    fun dateKeyFromEpochMillis_respectsTimezoneMidnight() {
        val ist = ZoneId.of("Asia/Kolkata")
        val beforeMidnight = ZonedDateTime.of(2026, 4, 15, 23, 59, 50, 0, ist)
        val afterMidnight = ZonedDateTime.of(2026, 4, 16, 0, 0, 10, 0, ist)

        assertEquals(
            "2026-04-15",
            DateUtils.dateKeyFromEpochMillis(beforeMidnight.toInstant().toEpochMilli(), ist)
        )
        assertEquals(
            "2026-04-16",
            DateUtils.dateKeyFromEpochMillis(afterMidnight.toInstant().toEpochMilli(), ist)
        )
    }

    @Test
    fun parseDateKey_invalidReturnsNull() {
        assertNull(DateUtils.parseDateKey("invalid-date"))
    }
}
