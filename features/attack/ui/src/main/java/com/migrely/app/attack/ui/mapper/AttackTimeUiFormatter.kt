package com.migrely.app.attack.ui.mapper

import com.migrely.app.designsystem.format.capitalizeStart
import com.migrely.app.designsystem.format.dateForScreen
import java.time.DateTimeException
import java.time.Instant
import java.time.LocalDate
import java.time.ZoneId
import java.time.ZoneOffset
import java.time.format.DateTimeFormatter
import java.time.format.TextStyle
import java.time.temporal.TemporalAccessor
import java.util.Locale

/**
 * Formats the details screen's times in the zone where the attack started, with that zone's city when it differs from
 * the device zone (BRD EC-TIM-02), in the device's locale and 12- or 24-hour setting (BRD EC-TIM-05). Inputs are
 * functions so the current settings are read at every call.
 */
class AttackTimeUiFormatter(
    private val locale: () -> Locale,
    private val is24HourFormat: () -> Boolean,
    private val deviceZone: () -> ZoneId,
    private val bestDateTimePattern: (Locale, String) -> String
) {
    /** "14:05", or "14:05 (Tashkent)" away from the attack's zone. */
    fun formatClock(epochMillis: Long, zoneId: String): String {
        val zone = zoneOf(zoneId)
        return withCity(
            pattern(clockSkeleton()).format(Instant.ofEpochMilli(epochMillis).atZone(zone)),
            zone
        )
    }

    /** "Fri 23 Oct, 14:05", with the city away from the attack's zone. */
    fun formatDateTime(epochMillis: Long, zoneId: String): String {
        val zone = zoneOf(zoneId)
        val time = Instant.ofEpochMilli(epochMillis).atZone(zone)
        return withCity(
            "${dateText("EEEdMMM", time)}, ${pattern(clockSkeleton()).format(time)}",
            zone
        )
    }

    /** The clock time when [epochMillis] falls on the same day as [referenceEpochMillis], otherwise the date too. */
    fun formatWithinAttack(epochMillis: Long, referenceEpochMillis: Long, zoneId: String): String {
        val zone = zoneOf(zoneId)
        val sameDay = Instant.ofEpochMilli(epochMillis).atZone(zone).toLocalDate() ==
            Instant.ofEpochMilli(referenceEpochMillis).atZone(zone).toLocalDate()
        return if (sameDay) {
            formatClock(epochMillis, zoneId)
        } else {
            formatDateTime(
                epochMillis,
                zoneId
            )
        }
    }

    /** "Wed 2 December", the date of an all-day migraine (BRD D308). */
    fun formatDate(date: LocalDate): String = dateText("EEEdMMMM", date)

    /** "Friday, 23 October" for the day the attack started, under the title, capitalised (D3). */
    fun formatDay(epochMillis: Long, zoneId: String): String = capitalizeStart(
        dateText("EEEEdMMMM", Instant.ofEpochMilli(epochMillis).atZone(zoneOf(zoneId))),
        locale()
    )

    private fun clockSkeleton() = if (is24HourFormat()) "Hm" else "hm"

    private fun pattern(skeleton: String) =
        DateTimeFormatter.ofPattern(bestDateTimePattern(locale(), skeleton), locale())

    /** A day by [skeleton], its number kept with its month (BRD D312 (6)). */
    private fun dateText(skeleton: String, day: TemporalAccessor): String =
        dateForScreen(pattern(skeleton).format(day), locale())

    private fun withCity(text: String, zone: ZoneId): String =
        if (zone.normalized() == deviceZone().normalized()) text else "$text (${zone.city()})"

    private fun ZoneId.city(): String = when (this) {
        is ZoneOffset -> getDisplayName(TextStyle.SHORT, locale())
        else -> id.substringAfterLast('/').replace('_', ' ')
    }

    // A zone id the device no longer knows falls back to the device zone.
    private fun zoneOf(id: String): ZoneId = try {
        ZoneId.of(id)
    } catch (_: DateTimeException) {
        deviceZone()
    }
}
