package com.joel.resolutions.data

import org.junit.Assert.assertEquals
import org.junit.Test
import java.time.LocalDate
import java.time.ZoneId
import java.time.Instant

class ProgressEngineTest {
    private val zone = ZoneId.of("UTC")
    private fun epoch(date: LocalDate) = date.atStartOfDay(zone).toInstant().toEpochMilli()

    @Test fun completionPercentUsesExpectedDaysSinceCreation() {
        val start = LocalDate.of(2026, 12, 1)
        val today = LocalDate.of(2026, 12, 5)
        val goal = Resolution(id = 1, title = "Read", targetDate = epoch(today), createdAt = epoch(start))
        val checks = listOf(
            CheckIn(1, "2026-12-01"), CheckIn(1, "2026-12-03"), CheckIn(1, "2026-12-05")
        )
        val result = ProgressEngine.progress(goal, checks, today, zone)
        assertEquals(3, result.completedDays)
        assertEquals(5, result.expectedDays)
        assertEquals(60, result.completionPercent)
    }

    @Test fun streakCountsConsecutiveDaysAndAllowsTodayToBePending() {
        val today = LocalDate.of(2026, 12, 5)
        val goal = Resolution(id = 2, title = "Walk", targetDate = epoch(today.plusDays(30)), createdAt = epoch(today.minusDays(5)))
        val checks = listOf(CheckIn(2, "2026-12-02"), CheckIn(2, "2026-12-03"), CheckIn(2, "2026-12-04"))
        assertEquals(3, ProgressEngine.progress(goal, checks, today, zone).currentStreak)
    }

    @Test fun dailyProgressCountsOnlyActiveGoals() {
        val today = LocalDate.of(2026, 12, 5)
        val goals = listOf(
            Resolution(id = 1, title = "A", targetDate = epoch(today.plusDays(1)), createdAt = epoch(today.minusDays(1))),
            Resolution(id = 2, title = "B", targetDate = epoch(today.minusDays(2)), createdAt = epoch(today.minusDays(5)))
        )
        val result = ProgressEngine.dailyProgress(goals, listOf(CheckIn(1, "2026-12-05")), today, zone)
        assertEquals(1, result.completed)
        assertEquals(1, result.total)
        assertEquals(100, result.percent)
    }

    @Test fun todayRemainsPendingUntilTheDayEnds() {
        val today = LocalDate.of(2026, 12, 7)
        val goal = Resolution(id = 8, title = "Practice", targetDate = epoch(today.plusDays(4)), createdAt = epoch(today))
        val result = ProgressEngine.weeklyReview(listOf(goal), emptyList(), today, zone)
        assertEquals(1, result.expectedCheckIns)
        assertEquals(0, result.completedCheckIns)
        assertEquals(0, result.missedCheckIns)
        assertEquals(1, result.pendingCheckIns)
    }

    @Test fun weeklyReviewCountsMissedDaysForActiveGoals() {
        val today = LocalDate.of(2026, 12, 7)
        val goal = Resolution(id = 4, title = "Study", targetDate = epoch(today), createdAt = epoch(today.minusDays(6)))
        val checks = listOf(CheckIn(4, "2026-12-01"), CheckIn(4, "2026-12-03"), CheckIn(4, "2026-12-07"))
        val result = ProgressEngine.weeklyReview(listOf(goal), checks, today, zone)
        assertEquals(3, result.completedCheckIns)
        assertEquals(7, result.expectedCheckIns)
        assertEquals(4, result.missedCheckIns)
        assertEquals(0, result.pendingCheckIns)
        assertEquals(43, result.completionPercent)
    }

    @Test fun completedGoalStopsAccruingExpectedDaysAfterCompletion() {
        val today = LocalDate.of(2026, 12, 7)
        val goal = Resolution(
            id = 10,
            title = "Write",
            targetDate = epoch(today.plusDays(20)),
            createdAt = epoch(today.minusDays(6)),
            completedAt = epoch(today.minusDays(3))
        )
        val checks = listOf(
            CheckIn(10, "2026-12-01"),
            CheckIn(10, "2026-12-04"),
            CheckIn(10, "2026-12-06")
        )

        val weekly = ProgressEngine.weeklyReview(listOf(goal), checks, today, zone)
        val progress = ProgressEngine.progress(goal, checks, today, zone)

        assertEquals(4, weekly.expectedCheckIns)
        assertEquals(2, weekly.completedCheckIns)
        assertEquals(2, weekly.missedCheckIns)
        assertEquals(0, weekly.pendingCheckIns)
        assertEquals(4, progress.expectedDays)
        assertEquals(2, progress.completedDays)
    }

    @Test fun progressUsesSelectedZoneForTimestampsNearUtcMidnight() {
        val selectedZone = ZoneId.of("America/Los_Angeles")
        val localToday = LocalDate.of(2026, 11, 30)
        val goal = Resolution(
            id = 11,
            title = "Read",
            targetDate = Instant.parse("2026-12-03T07:30:00Z").toEpochMilli(),
            createdAt = Instant.parse("2026-12-01T07:30:00Z").toEpochMilli()
        )
        val checkIns = listOf(CheckIn(11, "2026-11-30"))

        val result = ProgressEngine.progress(goal, checkIns, localToday, selectedZone)

        assertEquals(1, result.expectedDays)
        assertEquals(1, result.completedDays)
        assertEquals(100, result.completionPercent)
    }

    @Test fun weeklyReviewExcludesGoalsWhoseDeadlinePrecedesCreation() {
        val today = LocalDate.of(2026, 12, 7)
        val impossible = Resolution(
            id = 9,
            title = "Impossible",
            targetDate = epoch(today.minusDays(1)),
            createdAt = epoch(today)
        )
        val result = ProgressEngine.weeklyReview(listOf(impossible), emptyList(), today, zone)
        assertEquals(0, result.activeGoals)
        assertEquals(0, result.expectedCheckIns)
    }

    @Test fun bestStreakTracksLongestConsecutiveRun() {
        val today = LocalDate.of(2026, 12, 10)
        val goal = Resolution(id = 3, title = "Run", targetDate = epoch(today.plusDays(30)), createdAt = epoch(today.minusDays(20)))
        val checks = listOf(
            CheckIn(3, "2026-12-01"), CheckIn(3, "2026-12-02"), CheckIn(3, "2026-12-03"),
            CheckIn(3, "2026-12-05"), CheckIn(3, "2026-12-06")
        )
        val result = ProgressEngine.progress(goal, checks, today, zone)
        assertEquals(0, result.currentStreak)
        assertEquals(3, result.bestStreak)
    }

    @Test fun archivedGoalsAreExcludedFromDailyProgress() {
        val today = LocalDate.of(2026, 12, 5)
        val goals = listOf(
            Resolution(id = 1, title = "A", targetDate = epoch(today.plusDays(1)), createdAt = epoch(today.minusDays(1))),
            Resolution(id = 2, title = "B", targetDate = epoch(today.plusDays(1)), createdAt = epoch(today.minusDays(1)), archived = true)
        )
        val result = ProgressEngine.dailyProgress(goals, emptyList(), today, zone)
        assertEquals(1, result.total)
    }
}
