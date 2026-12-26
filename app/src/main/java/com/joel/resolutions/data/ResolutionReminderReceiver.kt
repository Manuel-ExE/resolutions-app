package com.joel.resolutions.data

import android.Manifest
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.app.AlarmManager
import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.os.Build
import androidx.core.app.NotificationCompat
import androidx.core.content.ContextCompat
import com.joel.resolutions.MainActivity
import com.joel.resolutions.R
import com.joel.resolutions.ResolutionProgressWidget
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch
import java.time.LocalDate
import java.time.ZoneId

class ResolutionReminderReceiver : BroadcastReceiver() {
    override fun onReceive(context: Context, intent: Intent) {
        if (intent.action == ACTION_COMPLETE) {
            val id = intent.getLongExtra(EXTRA_RESOLUTION_ID, -1L)
            if (id >= 0) {
                val pending = goAsync()
                CoroutineScope(Dispatchers.IO).launch {
                    try {
                        val dao = ResolutionsDatabase.get(context).resolutionDao()
                        val zone = AppTimeZone.resolve(UserPreferences.load(context))
                        dao.saveCheckIn(CheckIn(id, ProgressEngine.dayKey(LocalDate.now(zone)), true))
                        ResolutionProgressWidget.refresh(context)
                        (context.getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager).cancel(id.toInt())
                    } finally { pending.finish() }
                }
            }
            return
        }
        if (intent.action == ACTION_SNOOZE) {
            val snooze = intent.setClass(context, ResolutionReminderReceiver::class.java).apply { action = null }
            val pending = PendingIntent.getBroadcast(context, (intent.getLongExtra(EXTRA_RESOLUTION_ID, -1L) + 1000000L).toInt(), snooze, PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE)
            (context.getSystemService(Context.ALARM_SERVICE) as AlarmManager).setAndAllowWhileIdle(AlarmManager.RTC_WAKEUP, System.currentTimeMillis() + 15 * 60 * 1000L, pending)
            (context.getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager).cancel(intent.getLongExtra(EXTRA_RESOLUTION_ID, -1L).toInt())
            return
        }
        val id = intent.getLongExtra(EXTRA_RESOLUTION_ID, -1L)
        val title = intent.getStringExtra(EXTRA_TITLE) ?: "Your resolution"
        val targetDate = intent.getLongExtra(EXTRA_TARGET_DATE, Long.MAX_VALUE)
        val reminderHour = intent.getIntExtra(EXTRA_REMINDER_HOUR, 9)
        val reminderMinute = intent.getIntExtra(EXTRA_REMINDER_MINUTE, 0)
        val reminderEnabled = intent.getBooleanExtra(EXTRA_REMINDER_ENABLED, true)
        val repeatType = intent.getStringExtra(EXTRA_REPEAT_TYPE) ?: RepeatType.NONE.storageKey
        val repeatInterval = intent.getIntExtra(EXTRA_REPEAT_INTERVAL, 1)
        val repeatDays = intent.getStringExtra(EXTRA_REPEAT_DAYS) ?: ""
        if (id < 0) return

        if (!reminderEnabled || System.currentTimeMillis() > targetDate) {
            ReminderScheduler.cancel(context, id)
            (context.getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager).cancel(id.toInt())
            return
        }

        val manager = context.getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            val channel = NotificationChannel(
                CHANNEL_ID,
                context.getString(R.string.notification_channel_name),
                NotificationManager.IMPORTANCE_DEFAULT
            ).apply {
                description = context.getString(R.string.notification_channel_desc)
                enableVibration(true)
                vibrationPattern = longArrayOf(0L, 180L, 80L, 180L)
                setShowBadge(true)
            }
            manager.createNotificationChannel(channel)
        }
        if (Build.VERSION.SDK_INT >= 33 &&
            ContextCompat.checkSelfPermission(context, Manifest.permission.POST_NOTIFICATIONS) != PackageManager.PERMISSION_GRANTED
        ) {
            // Still reschedule so we do not lose the chain after DST / day change.
        } else {
            val completeIntent = PendingIntent.getBroadcast(context, (id + 10_000).toInt(), Intent(context, javaClass).apply {
                action = ACTION_COMPLETE
                putExtra(EXTRA_RESOLUTION_ID, id)
            }, PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE)
            val snoozeIntent = PendingIntent.getBroadcast(context, (id + 20_000).toInt(), Intent(context, javaClass).apply {
                action = ACTION_SNOOZE
                putExtra(EXTRA_RESOLUTION_ID, id)
                putExtra(EXTRA_TITLE, title)
                putExtra(EXTRA_TARGET_DATE, targetDate)
                putExtra(EXTRA_REMINDER_HOUR, reminderHour)
                putExtra(EXTRA_REMINDER_MINUTE, reminderMinute)
                putExtra(EXTRA_REMINDER_ENABLED, reminderEnabled)
                putExtra(EXTRA_REPEAT_TYPE, repeatType)
                putExtra(EXTRA_REPEAT_INTERVAL, repeatInterval)
                putExtra(EXTRA_REPEAT_DAYS, repeatDays)
            }, PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE)
            val openAppIntent = PendingIntent.getActivity(
                context,
                (id + 30_000).toInt(),
                Intent(context, MainActivity::class.java).apply {
                    flags = Intent.FLAG_ACTIVITY_CLEAR_TOP or Intent.FLAG_ACTIVITY_SINGLE_TOP
                    putExtra(EXTRA_RESOLUTION_ID, id)
                },
                PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
            )
            val zone = AppTimeZone.resolve(UserPreferences.load(context))
            val language = AppLanguage.fromCode(UserPreferences.load(context).languageCode)
            val quote = QuoteLibrary.forDate(LocalDate.now(zone), id, language)
            val notification = NotificationCompat.Builder(context, CHANNEL_ID)
                .setSmallIcon(android.R.drawable.ic_dialog_info)
                .setContentTitle(context.getString(R.string.notification_title, title))
                .setContentText(quote)
                .setStyle(NotificationCompat.BigTextStyle().bigText(quote))
                .setContentIntent(openAppIntent)
                .setAutoCancel(true)
                .setPriority(NotificationCompat.PRIORITY_DEFAULT)
                .setCategory(NotificationCompat.CATEGORY_REMINDER)
                .setVisibility(NotificationCompat.VISIBILITY_PRIVATE)
                .setWhen(System.currentTimeMillis())
                .setShowWhen(true)
                .setTimeoutAfter(60 * 60 * 1000L)
                .setGroup(GROUP_KEY)
                .addAction(android.R.drawable.ic_menu_save, context.getString(R.string.notification_complete), completeIntent)
                .addAction(android.R.drawable.ic_menu_recent_history, context.getString(R.string.notification_snooze), snoozeIntent)
                .build()
            manager.notify(id.toInt(), notification)
        }

        // One-shot alarms must be chained so the next local wall-clock day is scheduled
        // (this is what keeps reminders correct across DST transitions). Reload the row
        // from the database so edits and repeat anchors stay correct; the intent extras
        // can be stale and reset the MONTHLY/INTERVAL anchor to today.
        val result = goAsync()
        CoroutineScope(Dispatchers.IO).launch {
            try {
                val current = ResolutionsDatabase.get(context).resolutionDao()
                    .getAllResolutions().firstOrNull { it.id == id } ?: return@launch
                ReminderScheduler.schedule(context, current)
            } finally {
                result.finish()
            }
        }
    }

    companion object {
        const val EXTRA_RESOLUTION_ID = "resolution_id"
        const val EXTRA_TITLE = "resolution_title"
        const val EXTRA_TARGET_DATE = "resolution_target_date"
        const val EXTRA_REMINDER_HOUR = "reminder_hour"
        const val EXTRA_REMINDER_MINUTE = "reminder_minute"
        const val EXTRA_REMINDER_ENABLED = "reminder_enabled"
        const val EXTRA_REPEAT_TYPE = "repeat_type"
        const val EXTRA_REPEAT_INTERVAL = "repeat_interval"
        const val EXTRA_REPEAT_DAYS = "repeat_days"
        const val ACTION_COMPLETE = "com.joel.resolutions.COMPLETE"
        const val ACTION_SNOOZE = "com.joel.resolutions.SNOOZE"
        private const val CHANNEL_ID = "resolution_daily_reminders"
        private const val GROUP_KEY = "com.joel.resolutions.REMINDERS"
    }
}

class ReminderRescheduleReceiver : BroadcastReceiver() {
    override fun onReceive(context: Context, intent: Intent) {
        // BOOT_COMPLETED, TIME_SET, TIMEZONE_CHANGED — all require wall-clock recalculation.
        val pending = goAsync()
        CoroutineScope(Dispatchers.IO).launch {
            try {
                val goals = ResolutionsDatabase.get(context).resolutionDao().observeResolutions().first()
                goals.forEach { ReminderScheduler.schedule(context, it) }
                StreakReminderScheduler.schedule(context)
            } finally {
                pending.finish()
            }
        }
    }
}
