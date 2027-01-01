package com.nerpy.dsa.data

import java.time.LocalDate
import java.time.LocalTime

object GreetingHelper {
    private val SUPPORTING_MESSAGES = listOf(
        "Ready to sharpen your problem-solving skills?",
        "Let's make some progress today.",
        "Every problem solved makes you better.",
        "Small, steady steps build strong intuition."
    )

    fun isValidUserName(raw: String): Boolean {
        val trimmed = raw.trim()
        return trimmed.length in 2..32 && trimmed.any { it.isLetter() }
    }

    fun formatGreeting(
        rawName: String,
        time: LocalTime = LocalTime.now()
    ): String {
        val salutation = when (time.hour) {
            in 5..11 -> "Good morning"
            in 12..16 -> "Good afternoon"
            else -> "Good evening"
        }
        val cleanName = rawName.trim()
        return if (cleanName.isNotEmpty()) "$salutation, $cleanName!" else "$salutation!"
    }

    fun supportingMessage(date: LocalDate = LocalDate.now()): String {
        val idx = (date.dayOfYear % SUPPORTING_MESSAGES.size).coerceAtLeast(0)
        return SUPPORTING_MESSAGES[idx]
    }

    fun buildReminderMessage(
        rawName: String,
        streak: Int,
        dayOfYear: Int = LocalDate.now().dayOfYear
    ): Pair<String, String> {
        val name = rawName.trim()
        val hasName = name.isNotEmpty()
        val title = if (hasName) "Hey $name! \uD83D\uDC4B" else "Hey there! \uD83D\uDC4B"

        val messages = buildList {
            add("Your DSA practice is waiting. Solve today's problem and keep your streak alive!")
            if (streak > 0) {
                add("Don't let your $streak-day streak break. Take a few minutes to solve one problem today!")
            } else {
                add("Take a few minutes to solve your first problem and start a new streak today!")
            }
            add("Your daily challenge is ready. Let's keep the momentum going!")
        }
        val body = messages[(dayOfYear % messages.size).coerceAtLeast(0)]
        return title to body
    }

    fun shouldSendDailyReminder(
        reminderEnabled: Boolean,
        notificationsEnabled: Boolean,
        practicedToday: Boolean,
        lastNotificationDateIso: String,
        todayIso: String
    ): Boolean {
        if (!reminderEnabled || !notificationsEnabled) return false
        if (practicedToday) return false
        if (lastNotificationDateIso == todayIso) return false
        return true
    }
}
