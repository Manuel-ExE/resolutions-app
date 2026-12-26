package com.joel.resolutions.data

import java.time.Instant
import java.time.LocalDate
import java.time.ZoneId
import java.time.temporal.ChronoUnit
import kotlin.math.roundToInt

data class GoalProgress(
    val completedDays: Int,
    val expectedDays: Int,
    val completionPercent: Int,
    val currentStreak: Int,
    val bestStreak: Int
)

data class DailyProgress(
    val completed: Int,
    val total: Int,
    val percent: Int
)

data class WeeklyReview(
    val completedCheckIns: Int,
    val expectedCheckIns: Int,
    val missedCheckIns: Int,
    val pendingCheckIns: Int,
    val activeGoals: Int,
    val completionPercent: Int
)

data class StreakSummary(
    val bestCurrentStreak: Int,
    val bestEverStreak: Int,
    val goalsWithStreak: Int
)

data class Achievement(
    val title: String,
    val description: String,
    val unlocked: Boolean
)

/**
 * Deterministic progress calculations shared by the dashboard, goals and weekly review.
 * A resolution is expected once per calendar day from its creation date through its deadline.
 */
object ProgressEngine {
    fun dayKey(date: LocalDate): String = date.toString()

    fun isActiveOn(resolution: Resolution, date: LocalDate = LocalDate.now(), zone: ZoneId = ZoneId.systemDefault()): Boolean {
        if (resolution.archived || resolution.completedAt != null) return false
        val created = Instant.ofEpochMilli(resolution.createdAt).atZone(zone).toLocalDate()
        val deadline = Instant.ofEpochMilli(resolution.targetDate).atZone(zone).toLocalDate()
        return !date.isBefore(created) && !date.isAfter(deadline)
    }

    fun progress(
        resolution: Resolution,
        checkIns: List<CheckIn>,
        today: LocalDate = LocalDate.now(),
        zone: ZoneId = ZoneId.systemDefault()
    ): GoalProgress {
        val created = Instant.ofEpochMilli(resolution.createdAt).atZone(zone).toLocalDate()
        val deadline = Instant.ofEpochMilli(resolution.targetDate).atZone(zone).toLocalDate()
        val completedOn = resolution.completedAt?.let { Instant.ofEpochMilli(it).atZone(zone).toLocalDate() }
        val lastExpected = minOf(today, deadline, completedOn ?: deadline)
        val expected = if (lastExpected.isBefore(created)) 0 else
            (ChronoUnit.DAYS.between(created, lastExpected) + 1).toInt()
        val completedDates = checkIns.asSequence()
            .filter { it.resolutionId == resolution.id && it.completed }
            .mapNotNull { runCatching { LocalDate.parse(it.day) }.getOrNull() }
            .filter { !it.isBefore(created) && !it.isAfter(lastExpected) }
            .toSet()
        val streak = currentStreak(completedDates, minOf(today, deadline, completedOn ?: today))
        val best = bestStreak(completedDates)
        val percent = if (expected == 0) 0 else (completedDates.size * 100.0 / expected).roundToInt()
        return GoalProgress(completedDates.size, expected, percent.coerceIn(0, 100), streak, best)
    }

    fun dailyProgress(
        resolutions: List<Resolution>,
        checkIns: List<CheckIn>,
        date: LocalDate = LocalDate.now(),
        zone: ZoneId = ZoneId.systemDefault()
    ): DailyProgress {
        val active = resolutions.filter { isActiveOn(it, date, zone) }
        val completedIds = checkIns.asSequence()
            .filter { it.day == dayKey(date) && it.completed }
            .map { it.resolutionId }
            .toSet()
        val completed = active.count { it.id in completedIds }
        val percent = if (active.isEmpty()) 0 else (completed * 100.0 / active.size).roundToInt()
        return DailyProgress(completed, active.size, percent)
    }

    fun weeklyReview(
        resolutions: List<Resolution>,
        checkIns: List<CheckIn>,
        today: LocalDate = LocalDate.now(),
        zone: ZoneId = ZoneId.systemDefault()
    ): WeeklyReview {
        val firstDay = today.minusDays(6)
        var expected = 0
        var completed = 0
        var missed = 0
        var pending = 0
        val countable = resolutions.filter { !it.archived }
        countable.forEach { resolution ->
            val created = Instant.ofEpochMilli(resolution.createdAt).atZone(zone).toLocalDate()
            val deadline = Instant.ofEpochMilli(resolution.targetDate).atZone(zone).toLocalDate()
            var day = maxOf(firstDay, created)
            val completedOn = resolution.completedAt?.let { Instant.ofEpochMilli(it).atZone(zone).toLocalDate() }
            val last = minOf(today, deadline, completedOn ?: deadline)
            while (!day.isAfter(last)) {
                expected++
                val isCompleted = checkIns.any { it.resolutionId == resolution.id && it.day == dayKey(day) && it.completed }
                if (isCompleted) completed++
                else if (day == today) pending++
                else missed++
                day = day.plusDays(1)
            }
        }
        val activeGoals = countable.count { isActiveOn(it, today, zone) }
        val percent = if (expected == 0) 0 else (completed * 100.0 / expected).roundToInt()
        return WeeklyReview(completed, expected, missed, pending, activeGoals, percent)
    }

    fun streakSummary(
        resolutions: List<Resolution>,
        checkIns: List<CheckIn>,
        today: LocalDate = LocalDate.now(),
        zone: ZoneId = ZoneId.systemDefault()
    ): StreakSummary {
        val active = resolutions.filter { !it.archived }
        var bestCurrent = 0
        var bestEver = 0
        var withStreak = 0
        active.forEach { goal ->
            val p = progress(goal, checkIns, today, zone)
            if (p.currentStreak > bestCurrent) bestCurrent = p.currentStreak
            if (p.bestStreak > bestEver) bestEver = p.bestStreak
            if (p.currentStreak > 0) withStreak++
        }
        return StreakSummary(bestCurrent, bestEver, withStreak)
    }

    fun dueSoon(
        resolutions: List<Resolution>,
        withinDays: Long = 7,
        today: LocalDate = LocalDate.now(),
        zone: ZoneId = ZoneId.systemDefault()
    ): List<Resolution> {
        val limit = today.plusDays(withinDays)
        return resolutions
            .filter { !it.archived && it.completedAt == null }
            .filter {
                val deadline = Instant.ofEpochMilli(it.targetDate).atZone(zone).toLocalDate()
                !deadline.isBefore(today) && !deadline.isAfter(limit)
            }
            .sortedBy { it.targetDate }
    }

    fun achievements(
        resolutions: List<Resolution>,
        checkIns: List<CheckIn>,
        today: LocalDate = LocalDate.now(),
        zone: ZoneId = ZoneId.systemDefault()
    ): List<Achievement> {
        val streaks = streakSummary(resolutions, checkIns, today, zone)
        val completed = resolutions.count { it.completedAt != null }
        val totalCheckIns = checkIns.count { it.completed }
        val active = resolutions.count { !it.archived }
        return listOf(
            Achievement("First step", "Complete your first check-in", totalCheckIns >= 1),
            Achievement("Seven-day rhythm", "Keep a seven-day streak", streaks.bestEverStreak >= 7),
            Achievement("Consistency", "Complete 30 check-ins", totalCheckIns >= 30),
            Achievement("Goal finisher", "Complete your first resolution", completed >= 1),
            Achievement("Focused", "Keep three resolutions active", active >= 3),
            Achievement("Month of progress", "Reach 80% completion this week", weeklyReview(resolutions, checkIns, today, zone).completionPercent >= 80)
        )
    }

    private fun currentStreak(completed: Set<LocalDate>, today: LocalDate): Int {
        var cursor = if (today in completed) today else today.minusDays(1)
        var count = 0
        while (cursor in completed) {
            count++
            cursor = cursor.minusDays(1)
        }
        return count
    }

    private fun bestStreak(completed: Set<LocalDate>): Int {
        if (completed.isEmpty()) return 0
        val sorted = completed.sorted()
        var best = 1
        var run = 1
        for (i in 1 until sorted.size) {
            if (ChronoUnit.DAYS.between(sorted[i - 1], sorted[i]) == 1L) {
                run++
                if (run > best) best = run
            } else {
                run = 1
            }
        }
        return best
    }
}
