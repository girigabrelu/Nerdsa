package com.nerpy.dsa.reminder

import android.Manifest
import android.app.PendingIntent
import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.os.Build
import androidx.core.app.NotificationCompat
import androidx.core.app.NotificationManagerCompat
import androidx.core.content.ContextCompat
import com.nerpy.dsa.MainActivity
import com.nerpy.dsa.NerpyApp
import com.nerpy.dsa.R
import com.nerpy.dsa.data.AppDatabase
import com.nerpy.dsa.data.GreetingHelper
import com.nerpy.dsa.data.PreferencesStore
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.launch

class ReminderReceiver : BroadcastReceiver() {
    override fun onReceive(context: Context, intent: Intent) {
        if (intent.action != ReminderScheduler.ACTION_DAILY_REMINDER) return
        val appContext = context.applicationContext
        val pendingResult = goAsync()

        CoroutineScope(SupervisorJob() + Dispatchers.IO).launch {
            try {
                NerpyApp.ensureNotificationChannel(appContext)

                val store = PreferencesStore(appContext)
                val prefs = store.getSnapshot()
                if (!prefs.reminderEnabled) return@launch

                val todayIso = PreferencesStore.todayIso()
                val daysDesc = runCatching {
                    AppDatabase.getInstance(appContext).appDao().getActiveDatesDescOnce()
                }.getOrDefault(emptyList())
                val practicedToday = PreferencesStore.hasPracticedToday(daysDesc)

                val shouldNotify = GreetingHelper.shouldSendDailyReminder(
                    reminderEnabled = prefs.reminderEnabled,
                    notificationsEnabled = prefs.notificationsEnabled,
                    practicedToday = practicedToday,
                    lastNotificationDateIso = prefs.lastNotificationDateIso,
                    todayIso = todayIso
                )

                val permissionGranted = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
                    ContextCompat.checkSelfPermission(
                        appContext,
                        Manifest.permission.POST_NOTIFICATIONS
                    ) == PackageManager.PERMISSION_GRANTED
                } else {
                    true
                }
                val osEnabled = NotificationManagerCompat.from(appContext).areNotificationsEnabled()

                if (shouldNotify && permissionGranted && osEnabled) {
                    val streak = PreferencesStore.computeStreak(daysDesc)
                    val (title, body) = GreetingHelper.buildReminderMessage(
                        rawName = prefs.userName,
                        streak = streak
                    )

                    val launchIntent = Intent(appContext, MainActivity::class.java).apply {
                        flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TOP
                    }
                    val contentIntent = PendingIntent.getActivity(
                        appContext,
                        1001,
                        launchIntent,
                        PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
                    )

                    val notification = NotificationCompat.Builder(appContext, NerpyApp.CHANNEL_REMINDERS)
                        .setSmallIcon(R.drawable.ic_stat_nerpy)
                        .setColor(0xFF4F7CAC.toInt())
                        .setContentTitle(title)
                        .setContentText(body)
                        .setStyle(NotificationCompat.BigTextStyle().bigText(body))
                        .setPriority(NotificationCompat.PRIORITY_DEFAULT)
                        .setAutoCancel(true)
                        .setOnlyAlertOnce(true)
                        .setContentIntent(contentIntent)
                        .build()

                    runCatching {
                        NotificationManagerCompat.from(appContext).notify(NOTIFICATION_ID, notification)
                        store.setLastNotificationDateIso(todayIso)
                    }
                }

                // Schedule tomorrow's reminder at the user's preferred local time
                ReminderScheduler.scheduleDaily(
                    context = appContext,
                    hour = prefs.reminderHour,
                    minute = prefs.reminderMinute,
                    skipToday = true
                )
            } finally {
                pendingResult.finish()
            }
        }
    }

    companion object {
        private const val NOTIFICATION_ID = 4201
    }
}
