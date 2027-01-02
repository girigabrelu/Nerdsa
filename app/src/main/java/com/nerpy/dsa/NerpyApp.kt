package com.nerpy.dsa

import android.app.Application
import android.app.NotificationChannel
import android.app.NotificationManager
import android.content.Context
import android.os.Build
import com.nerpy.dsa.data.AppDatabase
import com.nerpy.dsa.data.InterviewChallengeRepository
import com.nerpy.dsa.data.PatternRepository
import com.nerpy.dsa.data.PreferencesStore
import com.nerpy.dsa.reminder.ReminderScheduler
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.launch

class NerpyApp : Application() {
    lateinit var database: AppDatabase
        private set
    lateinit var repository: PatternRepository
        private set
    lateinit var interviewRepository: InterviewChallengeRepository
        private set
    lateinit var preferences: PreferencesStore
        private set

    private val appScope = CoroutineScope(SupervisorJob() + Dispatchers.IO)

    override fun onCreate() {
        super.onCreate()
        // Only initialize DB/notifications in main app process, not in :python_runner
        if (!packageName.equals(getProcessName())) return

        database = AppDatabase.getInstance(this)
        repository = PatternRepository(this)
        interviewRepository = InterviewChallengeRepository(this)
        preferences = PreferencesStore(this)
        ensureNotificationChannel(this)

        appScope.launch {
            val prefs = preferences.getSnapshot()
            if (prefs.reminderEnabled && prefs.notificationsEnabled) {
                val daysDesc = runCatching {
                    database.appDao().getActiveDatesDescOnce()
                }.getOrDefault(emptyList())
                val practicedToday = PreferencesStore.hasPracticedToday(daysDesc)
                ReminderScheduler.scheduleDaily(
                    context = this@NerpyApp,
                    hour = prefs.reminderHour,
                    minute = prefs.reminderMinute,
                    skipToday = practicedToday
                )
            } else {
                ReminderScheduler.cancel(this@NerpyApp)
            }
        }
    }

    companion object {
        const val CHANNEL_REMINDERS = "nerpy_daily_reminders"

        fun ensureNotificationChannel(context: Context) {
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
                val channel = NotificationChannel(
                    CHANNEL_REMINDERS,
                    "Daily Practice Reminders",
                    NotificationManager.IMPORTANCE_DEFAULT
                ).apply {
                    description = "Personalized daily nudge to keep your Nerdsa DSA streak alive"
                }
                val nm = context.getSystemService(NotificationManager::class.java)
                nm?.createNotificationChannel(channel)
            }
        }
    }
}
