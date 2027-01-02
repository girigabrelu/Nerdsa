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
    val lastProblemId: String? = null,
    val userBio: String = "",
    val joinedDateIso: String = "",
    val avatarType: String = ProfileStatsCalculator.AVATAR_TYPE_BUILTIN,
    val avatarId: String = ProfileStatsCalculator.DEFAULT_AVATAR_ID,
    val customAvatarPath: String? = null,
    val googleBackupConnected: Boolean = false,
    val lastBackupAtMs: Long = 0L,
    val googleBackupFileId: String? = null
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
            lastProblemId = prefs[KEY_LAST_PROBLEM_ID],
            userBio = prefs[KEY_USER_BIO].orEmpty(),
            joinedDateIso = prefs[KEY_JOINED_DATE_ISO].orEmpty(),
            avatarType = prefs[KEY_AVATAR_TYPE] ?: ProfileStatsCalculator.AVATAR_TYPE_BUILTIN,
            avatarId = prefs[KEY_AVATAR_ID] ?: ProfileStatsCalculator.DEFAULT_AVATAR_ID,
            customAvatarPath = prefs[KEY_CUSTOM_AVATAR_PATH],
            googleBackupConnected = prefs[KEY_GOOGLE_BACKUP_CONNECTED] ?: false,
            lastBackupAtMs = prefs[KEY_LAST_BACKUP_AT_MS]?.toLongOrNull() ?: 0L,
            googleBackupFileId = prefs[KEY_GOOGLE_BACKUP_FILE_ID]
        )
    }

    suspend fun getSnapshot(): UserPreferences = userPreferencesFlow.first()

    suspend fun setUserName(name: String, markOnboardingComplete: Boolean = false) {
        val cleaned = name.trim()
        dataStore.edit { prefs ->
            prefs[KEY_USER_NAME] = cleaned
            if (prefs[KEY_JOINED_DATE_ISO].isNullOrBlank()) {
                prefs[KEY_JOINED_DATE_ISO] = todayIso()
            }
            if (markOnboardingComplete) {
                prefs[KEY_ONBOARDING_COMPLETED] = true
            }
        }
    }

    suspend fun setOnboardingCompleted(completed: Boolean) {
        dataStore.edit { prefs ->
            prefs[KEY_ONBOARDING_COMPLETED] = completed
        }
    }

    suspend fun ensureJoinedDateInitialized() {
        dataStore.edit { prefs ->
            if (prefs[KEY_JOINED_DATE_ISO].isNullOrBlank()) {
                prefs[KEY_JOINED_DATE_ISO] = todayIso()
            }
        }
    }

    suspend fun setUserBio(bio: String) {
        val cleaned = ProfileStatsCalculator.sanitizeBio(bio)
        dataStore.edit { prefs ->
            prefs[KEY_USER_BIO] = cleaned
        }
    }

    suspend fun setBuiltinAvatar(avatarId: String) {
        dataStore.edit { prefs ->
            prefs[KEY_AVATAR_TYPE] = ProfileStatsCalculator.AVATAR_TYPE_BUILTIN
            prefs[KEY_AVATAR_ID] = avatarId.ifBlank { ProfileStatsCalculator.DEFAULT_AVATAR_ID }
        }
    }

    suspend fun setCustomAvatar(path: String) {
        dataStore.edit { prefs ->
            prefs[KEY_AVATAR_TYPE] = ProfileStatsCalculator.AVATAR_TYPE_CUSTOM
            prefs[KEY_CUSTOM_AVATAR_PATH] = path
        }
    }

    suspend fun removeCustomAvatar() {
        dataStore.edit { prefs ->
            prefs[KEY_AVATAR_TYPE] = ProfileStatsCalculator.AVATAR_TYPE_BUILTIN
            prefs.remove(KEY_CUSTOM_AVATAR_PATH)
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

    suspend fun setGoogleBackupConnected(connected: Boolean) {
        dataStore.edit { prefs ->
            prefs[KEY_GOOGLE_BACKUP_CONNECTED] = connected
        }
    }

    suspend fun setGoogleBackupState(fileId: String?, lastBackupAtMs: Long) {
        dataStore.edit { prefs ->
            if (fileId.isNullOrBlank()) {
                prefs.remove(KEY_GOOGLE_BACKUP_FILE_ID)
            } else {
                prefs[KEY_GOOGLE_BACKUP_FILE_ID] = fileId
            }
            prefs[KEY_LAST_BACKUP_AT_MS] = lastBackupAtMs.toString()
        }
    }

    suspend fun clearGoogleBackupConnection() {
        dataStore.edit { prefs ->
            prefs[KEY_GOOGLE_BACKUP_CONNECTED] = false
            prefs.remove(KEY_GOOGLE_BACKUP_FILE_ID)
            prefs.remove(KEY_LAST_BACKUP_AT_MS)
        }
    }

    suspend fun applyRestoredSettings(settings: com.nerpy.dsa.backup.BackupSettings) {
        dataStore.edit { prefs ->
            if (settings.userName.isNotBlank()) {
                prefs[KEY_USER_NAME] = settings.userName
            }
            prefs[KEY_ONBOARDING_COMPLETED] = true
            prefs[KEY_USER_BIO] = ProfileStatsCalculator.sanitizeBio(settings.userBio)
            if (settings.joinedDateIso.isNotBlank()) {
                prefs[KEY_JOINED_DATE_ISO] = settings.joinedDateIso
            }
            // Custom device photos are not uploaded; gracefully keep built-in avatar ID
            prefs[KEY_AVATAR_TYPE] = ProfileStatsCalculator.AVATAR_TYPE_BUILTIN
            prefs[KEY_AVATAR_ID] = settings.avatarId.ifBlank { ProfileStatsCalculator.DEFAULT_AVATAR_ID }
            prefs.remove(KEY_CUSTOM_AVATAR_PATH)
            prefs[KEY_REMINDER_ENABLED] = settings.reminderEnabled
            prefs[KEY_REMINDER_HOUR] = settings.reminderHour.coerceIn(0, 23)
            prefs[KEY_REMINDER_MINUTE] = settings.reminderMinute.coerceIn(0, 59)
            prefs[KEY_NOTIFICATIONS_ENABLED] = settings.notificationsEnabled
            if (settings.lastProblemId == null) {
                prefs.remove(KEY_LAST_PROBLEM_ID)
            } else {
                prefs[KEY_LAST_PROBLEM_ID] = settings.lastProblemId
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
        private val KEY_USER_BIO = stringPreferencesKey("user_bio")
        private val KEY_JOINED_DATE_ISO = stringPreferencesKey("joined_date_iso")
        private val KEY_AVATAR_TYPE = stringPreferencesKey("avatar_type")
        private val KEY_AVATAR_ID = stringPreferencesKey("avatar_id")
        private val KEY_CUSTOM_AVATAR_PATH = stringPreferencesKey("custom_avatar_path")
        private val KEY_GOOGLE_BACKUP_CONNECTED = booleanPreferencesKey("google_backup_connected")
        private val KEY_LAST_BACKUP_AT_MS = stringPreferencesKey("last_backup_at_ms")
        private val KEY_GOOGLE_BACKUP_FILE_ID = stringPreferencesKey("google_backup_file_id")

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
