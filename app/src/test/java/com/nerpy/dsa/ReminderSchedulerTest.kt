package com.nerpy.dsa

import com.nerpy.dsa.reminder.ReminderScheduler
import org.junit.Assert.assertEquals
import org.junit.Test
import java.time.Instant
import java.time.ZoneId
import java.time.ZonedDateTime

class ReminderSchedulerTest {

    @Test
    fun schedulesSameDayWhenTargetIsInFuture() {
        val zone = ZoneId.of("Asia/Kolkata")
        val now = ZonedDateTime.of(2027, 1, 1, 10, 0, 0, 0, zone)
        val triggerMs = ReminderScheduler.computeNextTriggerMillis(now, hour = 20, minute = 30)
        val actual = Instant.ofEpochMilli(triggerMs).atZone(zone)
        assertEquals(2027, actual.year)
        assertEquals(1, actual.monthValue)
        assertEquals(1, actual.dayOfMonth)
        assertEquals(20, actual.hour)
        assertEquals(30, actual.minute)
    }

    @Test
    fun schedulesNextDayWhenTargetAlreadyPassedOrSkipped() {
        val zone = ZoneId.of("Asia/Kolkata")
        val now = ZonedDateTime.of(2027, 1, 1, 21, 0, 0, 0, zone)
        val triggerMs = ReminderScheduler.computeNextTriggerMillis(now, hour = 20, minute = 0)
        val actual = Instant.ofEpochMilli(triggerMs).atZone(zone)
        assertEquals(2, actual.dayOfMonth)
        assertEquals(20, actual.hour)
        assertEquals(0, actual.minute)

        // Morning + skipToday = true -> must schedule tomorrow
        val morning = ZonedDateTime.of(2027, 1, 1, 9, 0, 0, 0, zone)
        val skippedMs = ReminderScheduler.computeNextTriggerMillis(morning, hour = 20, minute = 0, skipToday = true)
        val skipped = Instant.ofEpochMilli(skippedMs).atZone(zone)
        assertEquals(2, skipped.dayOfMonth)
        assertEquals(20, skipped.hour)
    }

    @Test
    fun handlesMidnightMonthAndYearBoundaries() {
        val zone = ZoneId.of("UTC")
        val dec31 = ZonedDateTime.of(2026, 12, 31, 23, 59, 55, 0, zone)
        val next = Instant.ofEpochMilli(ReminderScheduler.computeNextTriggerMillis(dec31, hour = 0, minute = 0)).atZone(zone)
        assertEquals(2027, next.year)
        assertEquals(1, next.monthValue)
        assertEquals(1, next.dayOfMonth)
        assertEquals(0, next.hour)
        assertEquals(0, next.minute)

        val jan31 = ZonedDateTime.of(2027, 1, 31, 20, 0, 0, 0, zone)
        val feb1 = Instant.ofEpochMilli(ReminderScheduler.computeNextTriggerMillis(jan31, hour = 20, minute = 0)).atZone(zone)
        assertEquals(2, feb1.monthValue)
        assertEquals(1, feb1.dayOfMonth)
    }

    @Test
    fun respectsTimeZoneChange() {
        val ny = ZoneId.of("America/New_York")
        val ist = ZoneId.of("Asia/Kolkata")
        val nowNy = ZonedDateTime.of(2027, 1, 1, 10, 0, 0, 0, ny)
        val nowIst = nowNy.withZoneSameInstant(ist) // 20:30 IST

        val triggerNy = Instant.ofEpochMilli(ReminderScheduler.computeNextTriggerMillis(nowNy, 19, 0)).atZone(ny)
        val triggerIst = Instant.ofEpochMilli(ReminderScheduler.computeNextTriggerMillis(nowIst, 19, 0)).atZone(ist)

        assertEquals(1, triggerNy.dayOfMonth)
        assertEquals(19, triggerNy.hour)
        assertEquals(2, triggerIst.dayOfMonth) // 19:00 already passed in IST
        assertEquals(19, triggerIst.hour)
    }
}
