package com.nerpy.dsa.data

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.intPreferencesKey
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.map
import java.time.LocalDate
import java.time.format.DateTimeFormatter

private val Context.nerpyDataStore: DataStore<Preferences> by preferencesDataStore(name = "nerpy_preferences")

data class UserPreferences(
    val userName: String = "",
    val onboardingCompleted: Boolean = false,
    val reminderEnabled: Boolean = false,
    val reminderHour: Int = 20,
    val reminderMinute: Int = 0,
    val notificationsEnabled: Boolean = true,
    val lastNotificationDateIso: String = "",
    val lastProblemId: String? = null
)

class PreferencesStore(context: Context) {
    private val dataStore = context.applicationContext.nerpyDataStore

    val userPreferencesFlow: Flow<UserPreferences> = dataStore.data.map { prefs ->
        UserPreferences(
            userName = prefs[KEY_USER_NAME].orEmpty(),
            onboardingCompleted = prefs[KEY_ONBOARDING_COMPLETED] ?: false,
            reminderEnabled = prefs[KEY_REMINDER_ENABLED] ?: false,
            reminderHour = prefs[KEY_REMINDER_HOUR] ?: 20,
            reminderMinute = prefs[KEY_REMINDER_MINUTE] ?: 0,
            notificationsEnabled = prefs[KEY_NOTIFICATIONS_ENABLED] ?: true,
            lastNotificationDateIso = prefs[KEY_LAST_NOTIFICATION_DATE].orEmpty(),
            lastProblemId = prefs[KEY_LAST_PROBLEM_ID]
        )
    }

    suspend fun getSnapshot(): UserPreferences = userPreferencesFlow.first()

    suspend fun setUserName(name: String, markOnboardingComplete: Boolean = false) {
        val cleaned = name.trim()
        dataStore.edit { prefs ->
            prefs[KEY_USER_NAME] = cleaned
            if (markOnboardingComplete) {
                prefs[KEY_ONBOARDING_COMPLETED] = true
            }
        }
    }

    suspend fun setReminderEnabled(enabled: Boolean) {
        dataStore.edit { prefs ->
            prefs[KEY_REMINDER_ENABLED] = enabled
        }
    }

    suspend fun setReminderTime(hour: Int, minute: Int) {
        dataStore.edit { prefs ->
            prefs[KEY_REMINDER_HOUR] = hour.coerceIn(0, 23)
            prefs[KEY_REMINDER_MINUTE] = minute.coerceIn(0, 59)
        }
    }

    suspend fun setNotificationsEnabled(enabled: Boolean) {
        dataStore.edit { prefs ->
            prefs[KEY_NOTIFICATIONS_ENABLED] = enabled
        }
    }

    suspend fun setLastNotificationDateIso(dateIso: String) {
        dataStore.edit { prefs ->
            prefs[KEY_LAST_NOTIFICATION_DATE] = dateIso
        }
    }

    suspend fun setLastProblemId(problemId: String?) {
        dataStore.edit { prefs ->
            if (problemId == null) {
                prefs.remove(KEY_LAST_PROBLEM_ID)
            } else {
                prefs[KEY_LAST_PROBLEM_ID] = problemId
            }
        }
    }

    companion object {
        private val KEY_USER_NAME = stringPreferencesKey("user_name")
        private val KEY_ONBOARDING_COMPLETED = booleanPreferencesKey("onboarding_completed")
        private val KEY_REMINDER_ENABLED = booleanPreferencesKey("reminder_enabled")
        private val KEY_REMINDER_HOUR = intPreferencesKey("reminder_hour")
        private val KEY_REMINDER_MINUTE = intPreferencesKey("reminder_minute")
        private val KEY_NOTIFICATIONS_ENABLED = booleanPreferencesKey("notifications_enabled")
        private val KEY_LAST_NOTIFICATION_DATE = stringPreferencesKey("last_notification_date_iso")
        private val KEY_LAST_PROBLEM_ID = stringPreferencesKey("last_problem_id")

        fun todayIso(today: LocalDate = LocalDate.now()): String =
            today.format(DateTimeFormatter.ISO_LOCAL_DATE)

        private fun parseValidDatesDesc(daysDesc: List<String>, today: LocalDate): List<LocalDate> {
            if (daysDesc.isEmpty()) return emptyList()
            return daysDesc
                .mapNotNull { runCatching { LocalDate.parse(it) }.getOrNull() }
                .filter { !it.isAfter(today) }
                .distinct()
                .sortedDescending()
        }

        fun computeStreak(daysDesc: List<String>, today: LocalDate = LocalDate.now()): Int {
            val dates = parseValidDatesDesc(daysDesc, today)
            if (dates.isEmpty()) return 0

            val yesterday = today.minusDays(1)
            val first = dates.first()
            if (first != today && first != yesterday) return 0

            var streak = 1
            for (i in 1 until dates.size) {
                if (dates[i] == dates[i - 1].minusDays(1)) {
                    streak++
                } else {
                    break
                }
            }
            return streak
        }

        fun computeBestStreak(daysDesc: List<String>, today: LocalDate = LocalDate.now()): Int {
            val dates = parseValidDatesDesc(daysDesc, today)
            if (dates.isEmpty()) return 0
            var best = 1
            var run = 1
            for (i in 1 until dates.size) {
                if (dates[i] == dates[i - 1].minusDays(1)) {
                    run++
                    if (run > best) best = run
                } else {
                    run = 1
                }
            }
            return best
        }

        fun hasPracticedToday(daysDesc: List<String>, today: LocalDate = LocalDate.now()): Boolean {
            val todayStr = todayIso(today)
            return daysDesc.any { it == todayStr }
        }
    }
}
