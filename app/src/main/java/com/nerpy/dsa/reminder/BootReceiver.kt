package com.nerpy.dsa.reminder

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import com.nerpy.dsa.NerpyApp
import com.nerpy.dsa.data.AppDatabase
import com.nerpy.dsa.data.PreferencesStore
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.launch

class BootReceiver : BroadcastReceiver() {
    override fun onReceive(context: Context, intent: Intent) {
        val action = intent.action ?: return
        if (action == Intent.ACTION_BOOT_COMPLETED ||
            action == Intent.ACTION_MY_PACKAGE_REPLACED ||
            action == Intent.ACTION_TIME_CHANGED ||
            action == Intent.ACTION_TIMEZONE_CHANGED
        ) {
            val appContext = context.applicationContext
            val pendingResult = goAsync()
            CoroutineScope(SupervisorJob() + Dispatchers.IO).launch {
                try {
                    NerpyApp.ensureNotificationChannel(appContext)
                    val prefs = PreferencesStore(appContext).getSnapshot()
                    if (prefs.reminderEnabled && prefs.notificationsEnabled) {
                        val daysDesc = runCatching {
                            AppDatabase.getInstance(appContext).appDao().getActiveDatesDescOnce()
                        }.getOrDefault(emptyList())
                        val practicedToday = PreferencesStore.hasPracticedToday(daysDesc)
                        ReminderScheduler.scheduleDaily(
                            context = appContext,
                            hour = prefs.reminderHour,
                            minute = prefs.reminderMinute,
                            skipToday = practicedToday
                        )
                    } else {
                        ReminderScheduler.cancel(appContext)
                    }
                } finally {
                    pendingResult.finish()
                }
            }
        }
    }
}
