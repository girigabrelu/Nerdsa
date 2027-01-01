package com.nerpy.dsa

import com.nerpy.dsa.data.GreetingHelper
import com.nerpy.dsa.data.PreferencesStore
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test
import java.time.LocalDate
import java.time.LocalTime

class GreetingAndReminderTest {

    @Test
    fun usernameValidation() {
        assertFalse(GreetingHelper.isValidUserName(""))
        assertFalse(GreetingHelper.isValidUserName("   "))
        assertFalse(GreetingHelper.isValidUserName("A"))
        assertFalse(GreetingHelper.isValidUserName("123"))
        assertTrue(GreetingHelper.isValidUserName("Alex"))
        assertTrue(GreetingHelper.isValidUserName("  Priya  "))
    }

    @Test
    fun greetingFollowsLocalTimeWithoutHardcoding() {
        assertEquals("Good morning, Alex!", GreetingHelper.formatGreeting("Alex", LocalTime.of(8, 30)))
        assertEquals("Good afternoon, Alex!", GreetingHelper.formatGreeting("Alex", LocalTime.of(14, 0)))
        assertEquals("Good evening, Alex!", GreetingHelper.formatGreeting("Alex", LocalTime.of(19, 15)))
        assertEquals("Good evening, Alex!", GreetingHelper.formatGreeting("Alex", LocalTime.of(2, 0)))
        assertEquals("Good morning!", GreetingHelper.formatGreeting("", LocalTime.of(9, 0)))
    }

    @Test
    fun reminderMessageUsesSavedName() {
        val (title, body) = GreetingHelper.buildReminderMessage("Maya", streak = 5, dayOfYear = 0)
        assertTrue(title.contains("Hey Maya!"))
        assertTrue(body.contains("DSA practice"))

        val (titleEmpty, _) = GreetingHelper.buildReminderMessage("", streak = 0, dayOfYear = 0)
        assertTrue(titleEmpty.contains("Hey there!"))

        val (_, streakBody) = GreetingHelper.buildReminderMessage("Maya", streak = 5, dayOfYear = 1)
        assertTrue(streakBody.contains("5-day"))
    }

    @Test
    fun reminderSkippedWhenPracticedOrAlreadyNotified() {
        assertTrue(
            GreetingHelper.shouldSendDailyReminder(
                reminderEnabled = true,
                notificationsEnabled = true,
                practicedToday = false,
                lastNotificationDateIso = "2026-12-31",
                todayIso = "2027-01-01"
            )
        )
        assertFalse(
            GreetingHelper.shouldSendDailyReminder(
                reminderEnabled = true,
                notificationsEnabled = true,
                practicedToday = true,
                lastNotificationDateIso = "2026-12-31",
                todayIso = "2027-01-01"
            )
        )
        assertFalse(
            GreetingHelper.shouldSendDailyReminder(
                reminderEnabled = true,
                notificationsEnabled = true,
                practicedToday = false,
                lastNotificationDateIso = "2027-01-01",
                todayIso = "2027-01-01"
            )
        )
    }

    @Test
    fun streakIgnoresFutureDatesAndHandlesUnsortedInput() {
        val today = LocalDate.of(2027, 1, 1)
        val days = listOf("2027-01-05", "2026-12-31", "2027-01-01", "2026-12-30")
        assertEquals(3, PreferencesStore.computeStreak(days, today))
        assertTrue(PreferencesStore.hasPracticedToday(days, today))
        assertFalse(PreferencesStore.hasPracticedToday(listOf("2026-12-31"), today))
    }
}
