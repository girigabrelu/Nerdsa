package com.nerpy.dsa.reminder

import android.app.AlarmManager
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import android.os.Build
import androidx.work.WorkManager
import java.time.LocalTime
import java.time.ZoneId
import java.time.ZonedDateTime

object ReminderScheduler {
    private const val LEGACY_WORK_NAME = "nerpy_daily_reminder"
    private const val ALARM_REQUEST_CODE = 4201
    const val ACTION_DAILY_REMINDER = "com.nerpy.dsa.ACTION_DAILY_REMINDER"

    /**
     * Pure helper returning the next trigger epoch millis in device local time.
     * Handles midnight rollover, DST transitions, and skipping the rest of today
     * when the user has already completed their daily practice.
     */
    fun computeNextTriggerMillis(
        now: ZonedDateTime,
        hour: Int,
        minute: Int,
        skipToday: Boolean = false
    ): Long {
        val targetTime = LocalTime.of(hour.coerceIn(0, 23), minute.coerceIn(0, 59), 0, 0)
        var targetDate = now.toLocalDate()
        var candidate = ZonedDateTime.of(targetDate, targetTime, now.zone)

        if (skipToday || !candidate.isAfter(now.plusSeconds(10))) {
            targetDate = targetDate.plusDays(1)
            candidate = ZonedDateTime.of(targetDate, targetTime, now.zone)
        }
        return candidate.toInstant().toEpochMilli()
    }

    fun scheduleDaily(
        context: Context,
        hour: Int,
        minute: Int,
        skipToday: Boolean = false
    ) {
        val appContext = context.applicationContext
        cancelLegacyWorkManager(appContext)

        val triggerAtMs = computeNextTriggerMillis(
            now = ZonedDateTime.now(ZoneId.systemDefault()),
            hour = hour,
            minute = minute,
            skipToday = skipToday
        )
        scheduleAlarmAt(appContext, triggerAtMs)
    }

    fun cancelTodayAndScheduleTomorrow(
        context: Context,
        hour: Int,
        minute: Int
    ) {
        val appContext = context.applicationContext
        cancel(appContext)
        scheduleDaily(appContext, hour, minute, skipToday = true)
    }

    fun cancel(context: Context) {
        val appContext = context.applicationContext
        cancelLegacyWorkManager(appContext)
        val am = appContext.getSystemService(Context.ALARM_SERVICE) as? AlarmManager ?: return
        am.cancel(buildPendingIntent(appContext))
    }

    private fun scheduleAlarmAt(context: Context, triggerAtMs: Long) {
        val am = context.getSystemService(Context.ALARM_SERVICE) as? AlarmManager ?: return
        val pi = buildPendingIntent(context)
        // Cancel any previous alarm with the same PendingIntent before setting the new one
        am.cancel(pi)

        val canUseExact = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
            am.canScheduleExactAlarms()
        } else {
            true
        }

        if (canUseExact) {
            am.setExactAndAllowWhileIdle(AlarmManager.RTC_WAKEUP, triggerAtMs, pi)
        } else {
            // Works reliably in Doze without requesting restricted SCHEDULE_EXACT_ALARM permission
            am.setAndAllowWhileIdle(AlarmManager.RTC_WAKEUP, triggerAtMs, pi)
        }
    }

    private fun buildPendingIntent(context: Context): PendingIntent {
        val intent = Intent(context, ReminderReceiver::class.java).apply {
            action = ACTION_DAILY_REMINDER
        }
        return PendingIntent.getBroadcast(
            context,
            ALARM_REQUEST_CODE,
            intent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )
    }

    private fun cancelLegacyWorkManager(context: Context) {
        runCatching {
            WorkManager.getInstance(context).cancelUniqueWork(LEGACY_WORK_NAME)
        }
    }
}
