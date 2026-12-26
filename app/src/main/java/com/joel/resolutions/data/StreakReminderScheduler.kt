package com.joel.resolutions.data

import android.Manifest
import android.app.AlarmManager
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.media.AudioAttributes
import android.net.Uri
import android.os.Build
import androidx.core.app.NotificationCompat
import androidx.core.content.ContextCompat
import com.joel.resolutions.MainActivity
import com.joel.resolutions.R
import kotlinx.coroutines.launch
import java.time.Instant
import java.time.LocalDate
import java.time.LocalTime

/** One-shot local-time scheduler for the daily streak check-in reminder. */
object StreakReminderScheduler {
    private const val REQUEST_CODE = 90817

    fun schedule(context: Context, profile: UserProfile = UserPreferences.load(context)) {
        val alarmManager = context.getSystemService(Context.ALARM_SERVICE) as AlarmManager
        val pending = pendingIntent(context)
        alarmManager.cancel(pending)
        if (!profile.streakReminderEnabled) {
            pending.cancel()
            return
        }
        val zone = AppTimeZone.resolve(profile)
        val now = Instant.now()
        val today = now.atZone(zone).toLocalDate()
        var trigger = today.atTime(LocalTime.of(profile.streakReminderHour, profile.streakReminderMinute)).atZone(zone).toInstant()
        if (!trigger.isAfter(now)) {
            trigger = today.plusDays(1).atTime(LocalTime.of(profile.streakReminderHour, profile.streakReminderMinute)).atZone(zone).toInstant()
        }
        try {
            when {
                Build.VERSION.SDK_INT >= 31 && alarmManager.canScheduleExactAlarms() ->
                    alarmManager.setExactAndAllowWhileIdle(AlarmManager.RTC_WAKEUP, trigger.toEpochMilli(), pending)
                Build.VERSION.SDK_INT >= 23 ->
                    alarmManager.setAndAllowWhileIdle(AlarmManager.RTC_WAKEUP, trigger.toEpochMilli(), pending)
                else -> alarmManager.set(AlarmManager.RTC_WAKEUP, trigger.toEpochMilli(), pending)
            }
        } catch (_: SecurityException) {
            alarmManager.set(AlarmManager.RTC_WAKEUP, trigger.toEpochMilli(), pending)
        }
    }

    fun cancel(context: Context) {
        val pending = pendingIntent(context)
        (context.getSystemService(Context.ALARM_SERVICE) as AlarmManager).cancel(pending)
        pending.cancel()
    }

    private fun pendingIntent(context: Context): PendingIntent = PendingIntent.getBroadcast(
        context,
        REQUEST_CODE,
        Intent(context, StreakReminderReceiver::class.java),
        PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
    )
}

class StreakReminderReceiver : BroadcastReceiver() {
    override fun onReceive(context: Context, intent: Intent?) {
        val pending = goAsync()
        kotlinx.coroutines.CoroutineScope(kotlinx.coroutines.Dispatchers.IO).launch {
            try {
                val profile = UserPreferences.load(context)
                if (!profile.streakReminderEnabled) return@launch
                val zone = AppTimeZone.resolve(profile)
                val today = LocalDate.now(zone)
                val dao = ResolutionsDatabase.get(context).resolutionDao()
                val goals = dao.getAllResolutions()
                val checks = dao.getAllCheckIns()
                val progress = ProgressEngine.dailyProgress(goals, checks, today, zone)
                val streak = ProgressEngine.streakSummary(goals, checks, today, zone).bestCurrentStreak
                val manager = context.getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager
                val vibrationPattern = longArrayOf(0L, 120L, 70L, 120L, 70L, 260L)
                val soundUri = Uri.parse("android.resource://${context.packageName}/${R.raw.streak_reminder}")
                if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
                    manager.createNotificationChannel(
                        NotificationChannel(CHANNEL_ID, context.getString(R.string.streak_notification_channel_name), NotificationManager.IMPORTANCE_DEFAULT).apply {
                            description = context.getString(R.string.streak_notification_channel_desc)
                            enableVibration(true)
                            this.vibrationPattern = vibrationPattern
                            setSound(soundUri, AudioAttributes.Builder()
                                .setUsage(AudioAttributes.USAGE_NOTIFICATION)
                                .setContentType(AudioAttributes.CONTENT_TYPE_SONIFICATION)
                                .build())
                            setShowBadge(true)
                        }
                    )
                }
                if (Build.VERSION.SDK_INT < 33 || ContextCompat.checkSelfPermission(context, Manifest.permission.POST_NOTIFICATIONS) == PackageManager.PERMISSION_GRANTED) {
                    val openIntent = PendingIntent.getActivity(
                        context,
                        REQUEST_CODE,
                        Intent(context, MainActivity::class.java).apply {
                            flags = Intent.FLAG_ACTIVITY_CLEAR_TOP or Intent.FLAG_ACTIVITY_SINGLE_TOP
                            action = MainActivity.ACTION_OPEN_INSIGHTS
                        },
                        PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
                    )
                    val body = when {
                        progress.total == 0 -> context.getString(R.string.streak_notification_empty)
                        progress.percent >= 100 -> context.getString(R.string.streak_notification_complete, streak)
                        else -> context.getString(R.string.streak_notification_pending, progress.completed, progress.total, streak)
                    }
                    manager.notify(NOTIFICATION_ID, NotificationCompat.Builder(context, CHANNEL_ID)
                        .setSmallIcon(R.drawable.ic_notification_streak)
                        .setColor(ContextCompat.getColor(context, R.color.brand_blue))
                        .setContentTitle(context.getString(R.string.streak_notification_title))
                        .setContentText(body)
                        .setStyle(NotificationCompat.BigTextStyle().bigText(body))
                        .setSubText(context.getString(R.string.streak_notification_subtitle))
                        .setContentIntent(openIntent)
                        .setAutoCancel(true)
                        .setPriority(NotificationCompat.PRIORITY_DEFAULT)
                        .setCategory(NotificationCompat.CATEGORY_REMINDER)
                        .setVisibility(NotificationCompat.VISIBILITY_PRIVATE)
                        .setVibrate(vibrationPattern)
                        .setSound(soundUri)
                        .setShowWhen(true)
                        .build())
                }
                StreakReminderScheduler.schedule(context, profile)
            } finally {
                pending.finish()
            }
        }
    }

    companion object {
        private const val REQUEST_CODE = 90817
        private const val NOTIFICATION_ID = 90817
        // Versioned so devices that already created the old channel receive the new sound settings.
        private const val CHANNEL_ID = "streak_daily_reminders_v2"
    }
}
