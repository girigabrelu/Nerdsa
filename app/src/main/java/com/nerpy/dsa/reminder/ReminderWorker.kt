package com.nerpy.dsa.reminder

import android.Manifest
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.os.Build
import androidx.core.app.NotificationCompat
import androidx.core.app.NotificationManagerCompat
import androidx.core.content.ContextCompat
import androidx.work.CoroutineWorker
import androidx.work.ExistingWorkPolicy
import androidx.work.WorkerParameters
import com.nerpy.dsa.MainActivity
import com.nerpy.dsa.NerpyApp
import com.nerpy.dsa.data.AppDatabase
import com.nerpy.dsa.data.GreetingHelper
import com.nerpy.dsa.data.PreferencesStore

class ReminderWorker(
    appContext: Context,
    params: WorkerParameters
) : CoroutineWorker(appContext, params) {

    override suspend fun doWork(): Result {
        val store = PreferencesStore(applicationContext)
        val prefs = store.getSnapshot()
        if (!prefs.reminderEnabled) return Result.success()

        val todayIso = PreferencesStore.todayIso()
        val daysDesc = runCatching {
            AppDatabase.getInstance(applicationContext).appDao().getActiveDatesDescOnce()
        }.getOrDefault(emptyList())
        val practicedToday = PreferencesStore.hasPracticedToday(daysDesc)

        val shouldNotify = GreetingHelper.shouldSendDailyReminder(
            reminderEnabled = prefs.reminderEnabled,
            notificationsEnabled = prefs.notificationsEnabled,
            practicedToday = practicedToday,
            lastNotificationDateIso = prefs.lastNotificationDateIso,
            todayIso = todayIso
        )

        val canNotify = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            ContextCompat.checkSelfPermission(
                applicationContext,
                Manifest.permission.POST_NOTIFICATIONS
            ) == PackageManager.PERMISSION_GRANTED
        } else {
            true
        }

        if (shouldNotify && canNotify) {
            val streak = PreferencesStore.computeStreak(daysDesc)
            val (title, body) = GreetingHelper.buildReminderMessage(
                rawName = prefs.userName,
                streak = streak
            )

            val launchIntent = Intent(applicationContext, MainActivity::class.java).apply {
                flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TOP
            }
            val pendingIntent = PendingIntent.getActivity(
                applicationContext,
                1001,
                launchIntent,
                PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
            )

            val notification = NotificationCompat.Builder(applicationContext, NerpyApp.CHANNEL_REMINDERS)
                .setSmallIcon(com.nerpy.dsa.R.drawable.ic_stat_nerpy)
                .setColor(0xFF4F7CAC.toInt())
                .setContentTitle(title)
                .setContentText(body)
                .setStyle(NotificationCompat.BigTextStyle().bigText(body))
                .setPriority(NotificationCompat.PRIORITY_DEFAULT)
                .setAutoCancel(true)
                .setOnlyAlertOnce(true)
                .setContentIntent(pendingIntent)
                .build()

            runCatching {
                NotificationManagerCompat.from(applicationContext).notify(NOTIFICATION_ID, notification)
                store.setLastNotificationDateIso(todayIso)
            }
        }

        // Always schedule tomorrow at the user's preferred time via AlarmManager
        ReminderScheduler.scheduleDaily(
            context = applicationContext,
            hour = prefs.reminderHour,
            minute = prefs.reminderMinute,
            skipToday = true
        )
        return Result.success()
    }

    companion object {
        private const val NOTIFICATION_ID = 4201
    }
}
