package com.joel.resolutions.data

import android.content.ContentUris
import android.content.ContentValues
import android.content.Context
import android.provider.CalendarContract
import java.text.SimpleDateFormat
import java.time.Instant
import java.time.LocalDate
import java.time.ZoneId
import java.time.ZoneOffset
import java.util.Date
import java.util.Locale
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

object DeviceCalendarRepository {
    data class CalendarEvent(
        val id: Long,
        val calendarId: Long,
        val title: String,
        val begin: Long,
        val end: Long,
        val allDay: Boolean,
        val calendarName: String
    )

    private data class WritableCalendar(val id: Long, val name: String)

    private const val MAX_EVENTS = 250

    suspend fun loadEvents(context: Context, zone: ZoneId = ZoneId.systemDefault()): List<CalendarEvent> = withContext(Dispatchers.IO) {
        try {
            loadEventsBlocking(context, zone)
        } catch (t: Throwable) {
            // Never crash the UI from calendar provider quirks / OEM differences.
            emptyList()
        }
    }

    private fun loadEventsBlocking(context: Context, zone: ZoneId): List<CalendarEvent> {
        val resolver = context.contentResolver
        val calendars = mutableMapOf<Long, String>()
        val calendarProjection = arrayOf(
            CalendarContract.Calendars._ID,
            CalendarContract.Calendars.CALENDAR_DISPLAY_NAME,
            CalendarContract.Calendars.VISIBLE
        )
        try {
            resolver.query(
                CalendarContract.Calendars.CONTENT_URI,
                calendarProjection,
                "${CalendarContract.Calendars.VISIBLE}=1",
                null,
                null
            )?.use { cursor ->
                val idCol = cursor.getColumnIndex(CalendarContract.Calendars._ID)
                val nameCol = cursor.getColumnIndex(CalendarContract.Calendars.CALENDAR_DISPLAY_NAME)
                if (idCol < 0 || nameCol < 0) return emptyList()
                while (cursor.moveToNext()) {
                    calendars[cursor.getLong(idCol)] = cursor.getString(nameCol) ?: "Calendar"
                }
            }
        } catch (_: SecurityException) {
            return emptyList()
        } catch (_: Exception) {
            return emptyList()
        }
        if (calendars.isEmpty()) return emptyList()

        val start = LocalDate.now(zone).minusMonths(3).atStartOfDay(zone).toInstant().toEpochMilli()
        val end = LocalDate.now(zone).plusMonths(12).plusDays(1).atStartOfDay(zone).toInstant().toEpochMilli()

        // Projection uses stable string constants available on Instances (EventsColumns / CalendarColumns).
        val colEventId = CalendarContract.Instances.EVENT_ID
        val colCalendarId = CalendarContract.Events.CALENDAR_ID
        val colTitle = CalendarContract.Events.TITLE
        val colBegin = CalendarContract.Instances.BEGIN
        val colEnd = CalendarContract.Instances.END
        val colAllDay = CalendarContract.Instances.ALL_DAY
        val projection = arrayOf(colEventId, colCalendarId, colTitle, colBegin, colEnd, colAllDay)

        val builder = CalendarContract.Instances.CONTENT_URI.buildUpon()
        ContentUris.appendId(builder, start)
        ContentUris.appendId(builder, end)

        val result = mutableListOf<CalendarEvent>()
        try {
            resolver.query(builder.build(), projection, null, null, "$colBegin ASC")?.use { cursor ->
                val idCol = cursor.getColumnIndex(colEventId)
                val calCol = cursor.getColumnIndex(colCalendarId)
                val titleCol = cursor.getColumnIndex(colTitle)
                val beginCol = cursor.getColumnIndex(colBegin)
                val endCol = cursor.getColumnIndex(colEnd)
                val allDayCol = cursor.getColumnIndex(colAllDay)
                if (idCol < 0 || calCol < 0 || titleCol < 0 || beginCol < 0 || endCol < 0 || allDayCol < 0) {
                    return emptyList()
                }
                while (cursor.moveToNext() && result.size < MAX_EVENTS) {
                    val calId = cursor.getLong(calCol)
                    result += CalendarEvent(
                        id = cursor.getLong(idCol),
                        calendarId = calId,
                        title = cursor.getString(titleCol) ?: "",
                        begin = cursor.getLong(beginCol),
                        end = cursor.getLong(endCol),
                        allDay = cursor.getInt(allDayCol) == 1,
                        calendarName = calendars[calId] ?: "Calendar"
                    )
                }
            }
        } catch (_: SecurityException) {
            return emptyList()
        } catch (_: Exception) {
            return emptyList()
        }
        return result
    }

    suspend fun upsertDeadline(
        context: Context,
        resolution: Resolution,
        zone: ZoneId = ZoneId.systemDefault()
    ): Resolution = withContext(Dispatchers.IO) {
        upsertDeadlineBlocking(context, resolution, zone)
    }

    private fun upsertDeadlineBlocking(context: Context, resolution: Resolution, zone: ZoneId): Resolution {
        try {
            val resolver = context.contentResolver
            val eventId = resolution.deviceCalendarEventId
            val existingCalendarId = resolution.deviceCalendarId
            val calendarId = existingCalendarId ?: findWritableCalendar(context)?.id
                ?: error("No writable calendar is available on this device.")
            val date = Instant.ofEpochMilli(resolution.targetDate).atZone(zone).toLocalDate()
            val begin = date.atStartOfDay(ZoneOffset.UTC).toInstant().toEpochMilli()
            val finish = date.plusDays(1).atStartOfDay(ZoneOffset.UTC).toInstant().toEpochMilli()
            val values = ContentValues().apply {
                put(CalendarContract.Events.CALENDAR_ID, calendarId)
                put(CalendarContract.Events.TITLE, resolution.title)
                put(
                    CalendarContract.Events.DESCRIPTION,
                    resolution.note.ifBlank { "Resolution deadline created by Resolutions." }
                )
                put(CalendarContract.Events.DTSTART, begin)
                put(CalendarContract.Events.DTEND, finish)
                put(CalendarContract.Events.EVENT_TIMEZONE, "UTC")
                put(CalendarContract.Events.ALL_DAY, 1)
            }
            if (eventId != null) {
                val uri = ContentUris.withAppendedId(CalendarContract.Events.CONTENT_URI, eventId)
                val updated = resolver.update(uri, values, null, null)
                if (updated > 0) return resolution.copy(deviceCalendarId = calendarId)
            }
            values.put(CalendarContract.Events.CALENDAR_ID, calendarId)
            val uri = resolver.insert(CalendarContract.Events.CONTENT_URI, values)
                ?: error("Android Calendar did not create the event.")
            val newId = ContentUris.parseId(uri)
            return resolution.copy(deviceCalendarEventId = newId, deviceCalendarId = calendarId)
        } catch (se: SecurityException) {
            error("Calendar write permission is required to add or update deadlines.")
        }
    }

    private fun findWritableCalendar(context: Context): WritableCalendar? {
        val projection = arrayOf(
            CalendarContract.Calendars._ID,
            CalendarContract.Calendars.CALENDAR_DISPLAY_NAME,
            CalendarContract.Calendars.CALENDAR_ACCESS_LEVEL,
            CalendarContract.Calendars.VISIBLE
        )
        return try {
            context.contentResolver.query(
                CalendarContract.Calendars.CONTENT_URI,
                projection,
                "${CalendarContract.Calendars.VISIBLE}=1 AND ${CalendarContract.Calendars.CALENDAR_ACCESS_LEVEL}>=?",
                arrayOf(CalendarContract.Calendars.CAL_ACCESS_CONTRIBUTOR.toString()),
                null
            )?.use { cursor ->
                val idCol = cursor.getColumnIndex(CalendarContract.Calendars._ID)
                val nameCol = cursor.getColumnIndex(CalendarContract.Calendars.CALENDAR_DISPLAY_NAME)
                if (idCol < 0 || nameCol < 0) return null
                if (cursor.moveToFirst()) {
                    WritableCalendar(
                        cursor.getLong(idCol),
                        cursor.getString(nameCol) ?: "Calendar"
                    )
                } else null
            }
        } catch (_: SecurityException) {
            null
        } catch (_: Exception) {
            null
        }
    }

    suspend fun updateDeadline(
        context: Context,
        resolution: Resolution,
        zone: ZoneId = ZoneId.systemDefault()
    ): Resolution = withContext(Dispatchers.IO) { upsertDeadlineBlocking(context, resolution, zone) }

    suspend fun deleteEvent(context: Context, eventId: Long) = withContext(Dispatchers.IO) {
        try {
            context.contentResolver.delete(
                ContentUris.withAppendedId(CalendarContract.Events.CONTENT_URI, eventId),
                null,
                null
            )
        } catch (_: SecurityException) {
            // Permission missing — ignore.
        } catch (_: Exception) {
            // Provider error — ignore.
        }
    }

    fun formatEventTime(
        event: CalendarEvent,
        allDayLabel: String = "All day",
        zone: ZoneId = ZoneId.systemDefault()
    ): String {
        return try {
            if (event.begin <= 0L) return allDayLabel
            val looksAllDay = event.allDay || (event.end - event.begin) >= 20 * 60 * 60 * 1000L
            if (looksAllDay) {
                val date = SimpleDateFormat("EEE, d MMM", Locale.getDefault()).apply {
                    timeZone = java.util.TimeZone.getTimeZone("UTC")
                }.format(Date(event.begin))
                "$date · $allDayLabel"
            } else {
                val dateFormat = SimpleDateFormat("EEE, d MMM · HH:mm", Locale.getDefault()).apply {
                    timeZone = java.util.TimeZone.getTimeZone(zone)
                }
                val endFormat = SimpleDateFormat("HH:mm", Locale.getDefault()).apply {
                    timeZone = java.util.TimeZone.getTimeZone(zone)
                }
                "${dateFormat.format(Date(event.begin))} – ${endFormat.format(Date(event.end))}"
            }
        } catch (_: Exception) {
            allDayLabel
        }
    }
}
