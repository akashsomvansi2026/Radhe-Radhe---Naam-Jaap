package com.skysoftsolutions.localaiapp.core.notification

import org.junit.Assert.assertEquals
import org.junit.Test
import java.time.Instant
import java.time.ZoneId
import java.time.ZonedDateTime

class ReminderSchedulerTest {

    @Test
    fun computeNextTriggerMillis_futureTimeToday_schedulesSameDay() {
        val zone = ZoneId.of("Asia/Kolkata")
        val now = ZonedDateTime.of(2026, 4, 15, 5, 30, 0, 0, zone)

        val triggerMillis = ReminderScheduler.computeNextTriggerMillis(
            hour = 6,
            minute = 0,
            now = now
        )
        val scheduled = Instant.ofEpochMilli(triggerMillis).atZone(zone)
        assertEquals(2026, scheduled.year)
        assertEquals(4, scheduled.monthValue)
        assertEquals(15, scheduled.dayOfMonth)
        assertEquals(6, scheduled.hour)
        assertEquals(0, scheduled.minute)
        assertEquals(0, scheduled.second)
    }

    @Test
    fun computeNextTriggerMillis_pastTimeToday_rollsOverToTomorrow() {
        val zone = ZoneId.of("Asia/Kolkata")
        val now = ZonedDateTime.of(2026, 4, 15, 19, 30, 0, 0, zone)

        val triggerMillis = ReminderScheduler.computeNextTriggerMillis(
            hour = 6,
            minute = 15,
            now = now
        )
        val scheduled = Instant.ofEpochMilli(triggerMillis).atZone(zone)
        assertEquals(16, scheduled.dayOfMonth)
        assertEquals(6, scheduled.hour)
        assertEquals(15, scheduled.minute)
    }

    @Test
    fun computeNextTriggerMillis_exactCurrentMinute_rollsOverToTomorrow() {
        val zone = ZoneId.of("Asia/Kolkata")
        val now = ZonedDateTime.of(2026, 4, 15, 6, 0, 0, 0, zone)

        val triggerMillis = ReminderScheduler.computeNextTriggerMillis(
            hour = 6,
            minute = 0,
            now = now
        )
        val scheduled = Instant.ofEpochMilli(triggerMillis).atZone(zone)
        assertEquals(16, scheduled.dayOfMonth)
    }
}
