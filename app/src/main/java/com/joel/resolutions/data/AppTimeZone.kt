package com.joel.resolutions.data

import java.time.Instant
import java.time.LocalDate
import java.time.LocalDateTime
import java.time.LocalTime
import java.time.ZoneId
import java.time.ZonedDateTime
import java.time.format.DateTimeFormatter
import java.util.Locale
import java.util.TimeZone

/**
 * Central clock for the app. Supports:
 * - **Follow device** (dynamic): always uses the phone's current zone (travels with the user).
 * - **Fixed zone**: uses a saved ZoneId (often inferred from country at onboarding).
 */
object AppTimeZone {
    const val FOLLOW_DEVICE = "FOLLOW_DEVICE"

    /** Primary IANA zones for common country display names. */
    private val countryPrimaryZone: Map<String, String> = mapOf(
        "Nigeria" to "Africa/Lagos",
        "Ghana" to "Africa/Accra",
        "Kenya" to "Africa/Nairobi",
        "South Africa" to "Africa/Johannesburg",
        "Egypt" to "Africa/Cairo",
        "Morocco" to "Africa/Casablanca",
        "Ethiopia" to "Africa/Addis_Ababa",
        "United States" to "America/New_York",
        "Canada" to "America/Toronto",
        "United Kingdom" to "Europe/London",
        "Ireland" to "Europe/Dublin",
        "France" to "Europe/Paris",
        "Germany" to "Europe/Berlin",
        "Spain" to "Europe/Madrid",
        "Italy" to "Europe/Rome",
        "Netherlands" to "Europe/Amsterdam",
        "Portugal" to "Europe/Lisbon",
        "India" to "Asia/Kolkata",
        "Pakistan" to "Asia/Karachi",
        "Bangladesh" to "Asia/Dhaka",
        "China" to "Asia/Shanghai",
        "Japan" to "Asia/Tokyo",
        "South Korea" to "Asia/Seoul",
        "Singapore" to "Asia/Singapore",
        "Indonesia" to "Asia/Jakarta",
        "Philippines" to "Asia/Manila",
        "Australia" to "Australia/Sydney",
        "New Zealand" to "Pacific/Auckland",
        "Brazil" to "America/Sao_Paulo",
        "Mexico" to "America/Mexico_City",
        "Argentina" to "America/Argentina/Buenos_Aires",
        "United Arab Emirates" to "Asia/Dubai",
        "Saudi Arabia" to "Asia/Riyadh",
        "Turkey" to "Europe/Istanbul",
        "Russia" to "Europe/Moscow"
    )

    fun deviceZone(): ZoneId = ZoneId.systemDefault()

    fun zoneIdForCountry(country: String): ZoneId {
        val mapped = countryPrimaryZone[country.trim()]
        if (mapped != null) return runCatching { ZoneId.of(mapped) }.getOrDefault(deviceZone())
        // Fallback: first available zone that contains a matching country token, else device.
        val token = country.trim().lowercase(Locale.ENGLISH).replace(' ', '_')
        val match = ZoneId.getAvailableZoneIds()
            .firstOrNull { id ->
                val lower = id.lowercase(Locale.ENGLISH)
                token.isNotBlank() && (lower.endsWith("/$token") || lower.contains(token))
            }
        return match?.let { runCatching { ZoneId.of(it) }.getOrNull() } ?: deviceZone()
    }

    fun resolve(profile: UserProfile): ZoneId {
        val stored = profile.timeZoneId.trim()
        if (stored.isEmpty() || stored == FOLLOW_DEVICE) return deviceZone()
        return runCatching { ZoneId.of(stored) }.getOrDefault(deviceZone())
    }

    fun today(profile: UserProfile): LocalDate = LocalDate.now(resolve(profile))

    fun now(profile: UserProfile): ZonedDateTime = ZonedDateTime.now(resolve(profile))

    fun hourOfDay(profile: UserProfile): Int = now(profile).hour

    fun formatZoneLabel(zone: ZoneId): String {
        val short = DateTimeFormatter.ofPattern("z", Locale.getDefault()).format(ZonedDateTime.now(zone))
        val offset = ZonedDateTime.now(zone).offset.id // e.g. +01:00
        return "${zone.id} ($short, UTC$offset)"
    }

    fun localDateOfEpoch(millis: Long, zone: ZoneId): LocalDate =
        Instant.ofEpochMilli(millis).atZone(zone).toLocalDate()

    fun endOfDayEpoch(date: LocalDate, zone: ZoneId): Long =
        date.atTime(LocalTime.MAX).atZone(zone).toInstant().toEpochMilli()

    /** Available zones for a picker, device first, then popular, then the rest A–Z. */
    fun selectableZoneIds(): List<String> {
        val device = deviceZone().id
        val popular = listOf(
            device,
            "Africa/Lagos", "Africa/Nairobi", "Africa/Johannesburg", "Africa/Cairo",
            "Europe/London", "Europe/Paris", "Europe/Berlin",
            "America/New_York", "America/Chicago", "America/Denver", "America/Los_Angeles", "America/Toronto",
            "Asia/Dubai", "Asia/Kolkata", "Asia/Shanghai", "Asia/Tokyo", "Asia/Singapore",
            "Australia/Sydney", "Pacific/Auckland"
        ).distinct()
        val rest = ZoneId.getAvailableZoneIds().sorted().filterNot { it in popular }
        return popular + rest
    }

    fun javaTimeZone(zone: ZoneId): TimeZone = TimeZone.getTimeZone(zone.id)

    /** True if the zone is currently observing daylight saving. */
    fun isDaylightSavingsActive(zone: ZoneId = deviceZone(), at: Instant = Instant.now()): Boolean =
        zone.rules.isDaylightSavings(at)

    /** Human-readable offset including DST, e.g. "GMT+01:00". */
    fun currentOffsetLabel(zone: ZoneId = deviceZone()): String {
        val offset = ZonedDateTime.now(zone).offset
        return "UTC$offset"
    }
}
