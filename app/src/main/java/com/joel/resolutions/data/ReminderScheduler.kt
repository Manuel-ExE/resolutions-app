package com.joel.resolutions.data

import android.app.AlarmManager
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import android.os.Build
import java.time.Instant
import java.time.LocalDate
import java.time.LocalDateTime
import java.time.LocalTime
import java.time.ZoneId
import java.time.ZonedDateTime

/**
 * Schedules daily resolution reminders using local wall-clock time in the user's zone.
 *
 * Uses one-shot alarms (not INTERVAL_DAY) so daylight-saving transitions do not shift
 * the reminder by an hour. After each fire — and on boot / time / zone changes —
 * the next valid local occurrence is scheduled again.
 */
object ReminderScheduler {

    fun schedule(context: Context, resolution: Resolution) {
        if (!resolution.reminderEnabled || resolution.archived || resolution.completedAt != null ||
            resolution.targetDate < System.currentTimeMillis()
        ) {
            cancel(context, resolution.id)
            return
        }
        val zone = zoneFor(context)
        val triggerAt = nextReminderInstant(
            resolution = resolution,
            hour = resolution.reminderHour.coerceIn(0, 23),
            minute = resolution.reminderMinute.coerceIn(0, 59),
            zone = zone,
            after = Instant.now()
        )
        // Do not schedule past the resolution deadline (end of deadline local day).
        val deadlineEnd = Instant.ofEpochMilli(resolution.targetDate)
        if (triggerAt.isAfter(deadlineEnd)) {
            cancel(context, resolution.id)
            return
        }

        val alarmManager = context.getSystemService(Context.ALARM_SERVICE) as AlarmManager
        val pending = pendingIntent(context, resolution)
        // Cancel any previous schedule (including old inexact repeating alarms).
        alarmManager.cancel(pending)

        val triggerMillis = triggerAt.toEpochMilli()
        try {
            when {
                Build.VERSION.SDK_INT >= 31 && alarmManager.canScheduleExactAlarms() -> {
                    alarmManager.setExactAndAllowWhileIdle(AlarmManager.RTC_WAKEUP, triggerMillis, pending)
                }
                Build.VERSION.SDK_INT >= 23 -> {
                    alarmManager.setAndAllowWhileIdle(AlarmManager.RTC_WAKEUP, triggerMillis, pending)
                }
                else -> {
                    alarmManager.set(AlarmManager.RTC_WAKEUP, triggerMillis, pending)
                }
            }
        } catch (_: SecurityException) {
            // Exact alarms denied — fall back to inexact window still anchored to wall-clock next fire.
            alarmManager.set(AlarmManager.RTC_WAKEUP, triggerMillis, pending)
        }
    }


    private fun nextReminderInstant(
        resolution: Resolution,
        hour: Int,
        minute: Int,
        zone: ZoneId,
        after: Instant
    ): Instant {
        val start = after.atZone(zone).toLocalDate()
        val created = Instant.ofEpochMilli(resolution.createdAt).atZone(zone).toLocalDate()
        val repeat = RepeatType.fromStorageKey(resolution.repeatType)
        for (offset in 0..370) {
            val day = start.plusDays(offset.toLong())
            val eligible = when (repeat) {
                RepeatType.WEEKLY -> {
                    val allowed = resolution.repeatDays.split(',').mapNotNull { runCatching { java.time.DayOfWeek.valueOf(it) }.getOrNull() }
                    (allowed.isEmpty() && day.dayOfWeek == created.dayOfWeek) || day.dayOfWeek in allowed
                }
                RepeatType.MONTHLY -> day.dayOfMonth == created.dayOfMonth
                RepeatType.INTERVAL -> java.time.temporal.ChronoUnit.DAYS.between(created, day) >= 0L &&
                    java.time.temporal.ChronoUnit.DAYS.between(created, day) % resolution.repeatInterval.coerceAtLeast(1) == 0L
                else -> true
            }
            if (eligible) {
                val instant = resolveLocalOnDay(day, LocalTime.of(hour, minute), zone, after)
                if (instant != null) return instant
            }
        }
        return nextWallClockInstant(hour, minute, zone, after)
    }

    fun cancel(context: Context, resolutionId: Long) {
        val intent = Intent(context, ResolutionReminderReceiver::class.java)
        val pending = PendingIntent.getBroadcast(
            context,
            resolutionId.toInt(),
            intent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )
        (context.getSystemService(Context.ALARM_SERVICE) as AlarmManager).cancel(pending)
        pending.cancel()
    }

    /**
     * Next Instant when local wall-clock time equals [hour]:[minute] in [zone], strictly after [after].
     *
     * Daylight saving:
     * - **Spring forward (gap):** if the local time does not exist that day, the next valid
     *   local time after the gap is used (java.time gap resolution).
     * - **Fall back (overlap):** the earlier offset occurrence is preferred when both exist,
     *   unless that instant is not after [after], in which case the later offset is tried,
     *   then the following day.
     */
    fun nextWallClockInstant(
        hour: Int,
        minute: Int,
        zone: ZoneId,
        after: Instant = Instant.now()
    ): Instant {
        val localTime = LocalTime.of(hour.coerceIn(0, 23), minute.coerceIn(0, 59))
        var day = after.atZone(zone).toLocalDate()
        // Try up to 3 calendar days to skip pathological gap cases.
        repeat(3) {
            val instant = resolveLocalOnDay(day, localTime, zone, after)
            if (instant != null) return instant
            day = day.plusDays(1)
        }
        // Absolute fallback: tomorrow at time with zone rules applied.
        val ldt = LocalDateTime.of(day, localTime)
        return ldt.atZone(zone).toInstant().let { if (it.isAfter(after)) it else it.plusSeconds(24 * 3600) }
    }

    private fun resolveLocalOnDay(
        day: LocalDate,
        localTime: LocalTime,
        zone: ZoneId,
        after: Instant
    ): Instant? {
        val ldt = LocalDateTime.of(day, localTime)
        val rules = zone.rules
        val validOffsets = rules.getValidOffsets(ldt)
        when {
            validOffsets.isEmpty() -> {
                // Gap (spring forward): jump to the transition's after offset instant.
                val transition = rules.nextTransition(day.atStartOfDay(zone).toInstant())
                    ?: return null
                val adjusted = transition.dateTimeAfter.atZone(zone).toInstant()
                // If the desired local time was in the gap, fire at the first valid time after the gap
                // only when that still maps to the same civil preference is hard — use transition end
                // if still after "after", else null to try next day.
                return adjusted.takeIf { it.isAfter(after) }
            }
            validOffsets.size == 1 -> {
                val zdt = ZonedDateTime.of(ldt, zone)
                val instant = zdt.toInstant()
                return instant.takeIf { it.isAfter(after) }
            }
            else -> {
                // Overlap (fall back): two valid offsets — prefer the earlier instant if still in the future.
                val instants = validOffsets
                    .map { ZonedDateTime.ofLocal(ldt, zone, it).toInstant() }
                    .sorted()
                return instants.firstOrNull { it.isAfter(after) }
            }
        }
    }

    private fun zoneFor(context: Context): ZoneId {
        val profile = UserPreferences.load(context)
        return AppTimeZone.resolve(profile)
    }

    private fun pendingIntent(context: Context, resolution: Resolution): PendingIntent {
        val intent = Intent(context, ResolutionReminderReceiver::class.java).apply {
            putExtra(ResolutionReminderReceiver.EXTRA_RESOLUTION_ID, resolution.id)
            putExtra(ResolutionReminderReceiver.EXTRA_TITLE, resolution.title)
            putExtra(ResolutionReminderReceiver.EXTRA_TARGET_DATE, resolution.targetDate)
            putExtra(ResolutionReminderReceiver.EXTRA_REMINDER_HOUR, resolution.reminderHour)
            putExtra(ResolutionReminderReceiver.EXTRA_REMINDER_MINUTE, resolution.reminderMinute)
            putExtra(ResolutionReminderReceiver.EXTRA_REMINDER_ENABLED, resolution.reminderEnabled)
            putExtra(ResolutionReminderReceiver.EXTRA_REPEAT_TYPE, resolution.repeatType)
            putExtra(ResolutionReminderReceiver.EXTRA_REPEAT_INTERVAL, resolution.repeatInterval)
            putExtra(ResolutionReminderReceiver.EXTRA_REPEAT_DAYS, resolution.repeatDays)
        }
        return PendingIntent.getBroadcast(
            context,
            resolution.id.toInt(),
            intent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )
    }
}
