package com.joel.resolutions.data

import android.content.Context

data class UserProfile(
    val name: String = "",
    val country: String = "",
    val preferredHour: Int = 9,
    val preferredMinute: Int = 0,
    val purpose: String = "",
    val remindersEnabledByDefault: Boolean = false,
    /**
     * IANA zone id, or [AppTimeZone.FOLLOW_DEVICE] to always track the phone's zone
     * (updates automatically when the user travels or changes system settings).
     */
    val timeZoneId: String = AppTimeZone.FOLLOW_DEVICE,
    val languageCode: String = "en",
    val onboardingComplete: Boolean = false,
    val darkTheme: Boolean = false,
    val lowEndTransitions: Boolean = false,
    val hapticIntensity: Int = 2,
    val streakReminderEnabled: Boolean = false,
    val streakReminderHour: Int = 20,
    val streakReminderMinute: Int = 0,
    val hasSeenTour: Boolean = false
)

object UserPreferences {
    private const val PREFS = "resolutions_user_prefs"
    private const val KEY_NAME = "name"
    private const val KEY_COUNTRY = "country"
    private const val KEY_HOUR = "preferred_hour"
    private const val KEY_MINUTE = "preferred_minute"
    private const val KEY_PURPOSE = "purpose"
    private const val KEY_REMINDERS_DEFAULT = "reminders_enabled_by_default"
    private const val KEY_TZ = "time_zone_id"
    private const val KEY_LANG = "language_code"
    private const val KEY_DONE = "onboarding_complete"
    private const val KEY_DARK_THEME = "dark_theme"
    private const val KEY_LOW_END_TRANSITIONS = "low_end_transitions"
    private const val KEY_HAPTIC_INTENSITY = "haptic_intensity"
    private const val KEY_STREAK_REMINDER_ENABLED = "streak_reminder_enabled"
    private const val KEY_STREAK_REMINDER_HOUR = "streak_reminder_hour"
    private const val KEY_STREAK_REMINDER_MINUTE = "streak_reminder_minute"
    private const val KEY_TOUR_SEEN = "has_seen_tour"

    fun load(context: Context): UserProfile {
        val p = context.getSharedPreferences(PREFS, Context.MODE_PRIVATE)
        return UserProfile(
            name = p.getString(KEY_NAME, "") ?: "",
            country = p.getString(KEY_COUNTRY, "") ?: "",
            preferredHour = p.getInt(KEY_HOUR, 9),
            preferredMinute = p.getInt(KEY_MINUTE, 0),
            purpose = p.getString(KEY_PURPOSE, "") ?: "",
            remindersEnabledByDefault = p.getBoolean(KEY_REMINDERS_DEFAULT, false),
            timeZoneId = p.getString(KEY_TZ, AppTimeZone.FOLLOW_DEVICE) ?: AppTimeZone.FOLLOW_DEVICE,
            languageCode = p.getString(KEY_LANG, "en") ?: "en",
            onboardingComplete = p.getBoolean(KEY_DONE, false),
            darkTheme = p.getBoolean(KEY_DARK_THEME, false),
            lowEndTransitions = p.getBoolean(KEY_LOW_END_TRANSITIONS, false),
            hapticIntensity = p.getInt(KEY_HAPTIC_INTENSITY, 2).coerceIn(0, 2),
            streakReminderEnabled = p.getBoolean(KEY_STREAK_REMINDER_ENABLED, false),
            streakReminderHour = p.getInt(KEY_STREAK_REMINDER_HOUR, 20).coerceIn(0, 23),
            streakReminderMinute = p.getInt(KEY_STREAK_REMINDER_MINUTE, 0).coerceIn(0, 59),
            hasSeenTour = p.getBoolean(KEY_TOUR_SEEN, false)
        )
    }

    fun save(context: Context, profile: UserProfile) {
        context.getSharedPreferences(PREFS, Context.MODE_PRIVATE).edit()
            .putString(KEY_NAME, profile.name.trim())
            .putString(KEY_COUNTRY, profile.country.trim())
            .putInt(KEY_HOUR, profile.preferredHour.coerceIn(0, 23))
            .putInt(KEY_MINUTE, profile.preferredMinute.coerceIn(0, 59))
            .putString(KEY_PURPOSE, profile.purpose.trim())
            .putBoolean(KEY_REMINDERS_DEFAULT, profile.remindersEnabledByDefault)
            .putString(KEY_TZ, profile.timeZoneId.ifBlank { AppTimeZone.FOLLOW_DEVICE })
            .putString(KEY_LANG, profile.languageCode.ifBlank { "en" })
            .putBoolean(KEY_DONE, profile.onboardingComplete)
            .putBoolean(KEY_DARK_THEME, profile.darkTheme)
            .putBoolean(KEY_LOW_END_TRANSITIONS, profile.lowEndTransitions)
            .putInt(KEY_HAPTIC_INTENSITY, profile.hapticIntensity.coerceIn(0, 2))
            .putBoolean(KEY_STREAK_REMINDER_ENABLED, profile.streakReminderEnabled)
            .putInt(KEY_STREAK_REMINDER_HOUR, profile.streakReminderHour.coerceIn(0, 23))
            .putInt(KEY_STREAK_REMINDER_MINUTE, profile.streakReminderMinute.coerceIn(0, 59))
            .putBoolean(KEY_TOUR_SEEN, profile.hasSeenTour)
            .apply()
    }
}
