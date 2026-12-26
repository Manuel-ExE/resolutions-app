package com.joel.resolutions.data

import androidx.room.ColumnInfo
import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "resolutions")
data class Resolution(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val title: String,
    val note: String = "",
    val category: String = "Personal",
    val targetDate: Long,
    @ColumnInfo(defaultValue = "'BEFORE_DEADLINE'") val deadlineType: String = ResolutionDeadlineType.BEFORE_DEADLINE.storageKey,
    val birthdayMonth: Int? = null,
    val birthdayDay: Int? = null,
    @ColumnInfo(defaultValue = "0") val reminderEnabled: Boolean = false,
    @ColumnInfo(defaultValue = "9") val reminderHour: Int = 9,
    @ColumnInfo(defaultValue = "0") val reminderMinute: Int = 0,
    val createdAt: Long = System.currentTimeMillis(),
    val deviceCalendarEventId: Long? = null,
    val deviceCalendarId: Long? = null,
    /** Soft-hide from active lists without deleting history. */
    @ColumnInfo(defaultValue = "0") val archived: Boolean = false,
    /** When the user marked this resolution finished. */
    val completedAt: Long? = null,
    /** Keep pinned goals near the top of lists. */
    @ColumnInfo(defaultValue = "0") val pinned: Boolean = false,
    /** 1 = low, 2 = normal, 3 = high */
    @ColumnInfo(defaultValue = "2") val priority: Int = 2,
    /** NONE, DAILY, WEEKLY, MONTHLY, or INTERVAL; kept as text for stable local backups. */
    @ColumnInfo(defaultValue = "'NONE'") val repeatType: String = RepeatType.NONE.storageKey,
    @ColumnInfo(defaultValue = "1") val repeatInterval: Int = 1,
    /** Comma-separated ISO day-of-week values, e.g. MONDAY,WEDNESDAY,FRIDAY. */
    @ColumnInfo(defaultValue = "''") val repeatDays: String = ""
)

@Entity(tableName = "check_ins", primaryKeys = ["resolutionId", "day"])
data class CheckIn(
    val resolutionId: Long,
    val day: String,
    val completed: Boolean = true,
    /** Optional short note for the day (mood / reflection). */
    @ColumnInfo(defaultValue = "''") val note: String = ""
)

enum class RepeatType(val storageKey: String) {
    NONE("NONE"), DAILY("DAILY"), WEEKLY("WEEKLY"), MONTHLY("MONTHLY"), INTERVAL("INTERVAL");

    companion object {
        fun fromStorageKey(value: String?): RepeatType = entries.firstOrNull { it.storageKey == value } ?: NONE
    }
}
