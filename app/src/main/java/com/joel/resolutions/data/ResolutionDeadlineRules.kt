package com.joel.resolutions.data

import java.time.LocalDate
import java.time.LocalTime
import java.time.ZoneId

/**
 * The five original "What will you do before...?" deadline types.
 *
 * Keep the stable keys in storage; labels are presentation-only.
 */
enum class ResolutionDeadlineType(val storageKey: String, val label: String) {
    BEFORE_YEAR_ENDS("BEFORE_YEAR_ENDS", "Before the year ends"),
    BEFORE_MONTH_ENDS("BEFORE_MONTH_ENDS", "Before the month ends"),
    BEFORE_BIRTHDAY("BEFORE_BIRTHDAY", "Before my birthday"),
    BEFORE_SPECIFIC_DAY("BEFORE_SPECIFIC_DAY", "Before a specific day"),
    BEFORE_DEADLINE("BEFORE_DEADLINE", "Before a deadline");

    val localizationKey: String
        get() = when (this) {
            BEFORE_YEAR_ENDS -> "before_year_ends"
            BEFORE_MONTH_ENDS -> "before_month_ends"
            BEFORE_BIRTHDAY -> "before_birthday"
            BEFORE_SPECIFIC_DAY -> "before_specific_day"
            BEFORE_DEADLINE -> "before_deadline"
        }

    companion object {
        fun fromStorageKey(value: String?): ResolutionDeadlineType =
            entries.firstOrNull { it.storageKey == value } ?: BEFORE_DEADLINE
    }
}

/**
 * Resolves a deadline to a calendar date.
 *
 * [selectedDate] is required for a specific day or custom deadline.
 * [birthdayMonth] and [birthdayDay] are required for a birthday.
 * A birthday already passed this year resolves to the next year's occurrence.
 * A birthday on 29 February is observed on 28 February in non-leap years.
 */
object ResolutionDeadlineRules {
    fun resolve(
        type: ResolutionDeadlineType,
        today: LocalDate = LocalDate.now(),
        selectedDate: LocalDate? = null,
        birthdayMonth: Int? = null,
        birthdayDay: Int? = null
    ): LocalDate = when (type) {
        ResolutionDeadlineType.BEFORE_YEAR_ENDS ->
            today.withMonth(12).withDayOfMonth(31)

        ResolutionDeadlineType.BEFORE_MONTH_ENDS ->
            today.withDayOfMonth(today.lengthOfMonth())

        ResolutionDeadlineType.BEFORE_BIRTHDAY -> {
            val month = requireNotNull(birthdayMonth) { "Birthday month is required" }
            val day = requireNotNull(birthdayDay) { "Birthday day is required" }
            require(month in 1..12) { "Birthday month must be between 1 and 12" }
            require(day in 1..31) { "Birthday day must be between 1 and 31" }
            // Validate the month/day pair while allowing 29 February.
            LocalDate.of(2000, month, day)

            fun birthdayIn(year: Int): LocalDate {
                val firstOfMonth = LocalDate.of(year, month, 1)
                return firstOfMonth.withDayOfMonth(day.coerceAtMost(firstOfMonth.lengthOfMonth()))
            }

            val thisYear = birthdayIn(today.year)
            if (thisYear.isBefore(today)) birthdayIn(today.year + 1) else thisYear
        }

        ResolutionDeadlineType.BEFORE_SPECIFIC_DAY,
        ResolutionDeadlineType.BEFORE_DEADLINE ->
            requireNotNull(selectedDate) { "A target date is required for this deadline type" }
    }

    /** Stores the selected calendar date as the end of that local day. */
    fun toEndOfDayEpochMillis(date: LocalDate, zoneId: ZoneId = ZoneId.systemDefault()): Long =
        date.atTime(LocalTime.MAX).atZone(zoneId).toInstant().toEpochMilli()
}
