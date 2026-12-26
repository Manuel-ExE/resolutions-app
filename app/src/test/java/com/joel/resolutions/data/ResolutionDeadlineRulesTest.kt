package com.joel.resolutions.data

import org.junit.Assert.assertEquals
import org.junit.Test
import java.time.LocalDate
import java.time.Instant
import java.time.LocalTime
import java.time.ZoneId

class ResolutionDeadlineRulesTest {
    @Test
    fun yearEndUsesDecember31OfCurrentYear() {
        assertEquals(
            LocalDate.of(2026, 12, 31),
            ResolutionDeadlineRules.resolve(
                ResolutionDeadlineType.BEFORE_YEAR_ENDS,
                today = LocalDate.of(2026, 6, 12)
            )
        )
    }

    @Test
    fun monthEndHandlesFebruaryInLeapYear() {
        assertEquals(
            LocalDate.of(2024, 2, 29),
            ResolutionDeadlineRules.resolve(
                ResolutionDeadlineType.BEFORE_MONTH_ENDS,
                today = LocalDate.of(2024, 2, 10)
            )
        )
    }

    @Test
    fun birthdayMovesToNextYearAfterItHasPassed() {
        assertEquals(
            LocalDate.of(2027, 3, 8),
            ResolutionDeadlineRules.resolve(
                ResolutionDeadlineType.BEFORE_BIRTHDAY,
                today = LocalDate.of(2026, 12, 11),
                birthdayMonth = 3,
                birthdayDay = 8
            )
        )
    }

    @Test
    fun specificDayUsesTheSelectedDate() {
        val date = LocalDate.of(2027, 5, 20)
        assertEquals(
            date,
            ResolutionDeadlineRules.resolve(
                ResolutionDeadlineType.BEFORE_SPECIFIC_DAY,
                selectedDate = date
            )
        )
    }

    @Test
    fun specificDeadlineIsStoredAtEndOfDayInSelectedZone() {
        val date = LocalDate.of(2027, 5, 20)
        val zone = ZoneId.of("America/Los_Angeles")
        val stored = ResolutionDeadlineRules.toEndOfDayEpochMillis(date, zone)
        val local = Instant.ofEpochMilli(stored).atZone(zone)

        assertEquals(date, local.toLocalDate())
        assertEquals(LocalTime.of(23, 59, 59, 999_000_000), local.toLocalTime())
    }

    @Test
    fun customDeadlineUsesTheSelectedDate() {
        val date = LocalDate.of(2027, 1, 15)
        assertEquals(
            date,
            ResolutionDeadlineRules.resolve(
                ResolutionDeadlineType.BEFORE_DEADLINE,
                selectedDate = date
            )
        )
    }

    @Test
    fun leapDayBirthdayFallsBackToFebruary28InNonLeapYear() {
        assertEquals(
            LocalDate.of(2027, 2, 28),
            ResolutionDeadlineRules.resolve(
                ResolutionDeadlineType.BEFORE_BIRTHDAY,
                today = LocalDate.of(2026, 12, 11),
                birthdayMonth = 2,
                birthdayDay = 29
            )
        )
    }
}
