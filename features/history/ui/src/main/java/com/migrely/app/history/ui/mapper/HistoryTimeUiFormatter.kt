package com.migrely.app.history.ui.mapper

import com.migrely.app.designsystem.format.capitalizeStart
import com.migrely.app.designsystem.format.dateForScreen
import com.migrely.app.history.ui.model.HistoryTimeRangeUiModel
import java.time.DateTimeException
import java.time.Instant
import java.time.LocalDate
import java.time.YearMonth
import java.time.ZoneId
import java.time.format.DateTimeFormatter
import java.util.Locale

/**
 * Formats dates and times for History. A time is shown in the zone where it happened, with that zone's city when it
 * differs from the device zone (BRD EC-TIM-02). Inputs are functions so the current locale, 24-hour setting and device
 * zone are read at every call (BRD EC-TIM-05).
 */
class HistoryTimeUiFormatter(
    private val locale: () -> Locale,
    private val is24HourFormat: () -> Boolean,
    private val deviceZone: () -> ZoneId,
    private val bestDateTimePattern: (Locale, String) -> String
) {
    /** "October 2026" for the month header, with a capital (BRD D304 (5), design D3). */
    fun formatMonthTitle(year: Int, month: Int): String =
        capitalizeStart(format("MMMMy", YearMonth.of(year, month).atDay(1)), locale())

    /** "October" for the month card and the list titles. */
    fun formatMonthName(year: Int, month: Int): String =
        format("MMMM", YearMonth.of(year, month).atDay(1))

    /** "Tuesday, 14 October" for a chosen day and for what a screen reader says about a day. */
    fun formatDayTitle(epochDay: Long): String = format("EEEEdMMMM", LocalDate.ofEpochDay(epochDay))

    /**
     * A listed attack's start ("Tue 14 Oct, 09:10") and end ("10:00", or "Thu 03:00" when it ended on another day); the
     * end is null while the attack is in progress. A city, when shown, comes once, after the last time (BRD D36).
     * [spoken] gives the full weekday and month for screen readers.
     */
    fun formatRange(
        startEpochMillis: Long,
        endEpochMillis: Long?,
        zoneId: String,
        spoken: Boolean = false
    ) = HistoryTimeRangeUiModel(
        start = start(startEpochMillis, zoneId, spoken, withCity = endEpochMillis == null),
        end = endEpochMillis?.let { end(it, startEpochMillis, zoneId) }
    )

    /**
     * The date of an all-day migraine in its own zone (BRD D308): "Wed 2 Dec", or "Wednesday, 2 December" when
     * [spoken].
     */
    fun formatDate(epochMillis: Long, zoneId: String, spoken: Boolean = false): String = format(
        if (spoken) "EEEEdMMMM" else "EEEdMMM",
        Instant.ofEpochMilli(epochMillis).atZone(zoneOf(zoneId)).toLocalDate()
    )

    fun formatClockTime(epochMillis: Long, zoneId: String): String =
        clockTime(epochMillis, zoneId, withCity = true)

    private fun start(
        epochMillis: Long,
        zoneId: String,
        spoken: Boolean,
        withCity: Boolean
    ): String {
        val date = Instant.ofEpochMilli(epochMillis).atZone(zoneOf(zoneId)).toLocalDate()
        val day = format(if (spoken) "EEEEdMMMM" else "EEEdMMM", date)
        return "$day, ${clockTime(epochMillis, zoneId, withCity)}"
    }

    private fun end(endEpochMillis: Long, startEpochMillis: Long, zoneId: String): String {
        val zone = zoneOf(zoneId)
        val endDate = Instant.ofEpochMilli(endEpochMillis).atZone(zone).toLocalDate()
        val startDate = Instant.ofEpochMilli(startEpochMillis).atZone(zone).toLocalDate()
        val time = clockTime(endEpochMillis, zoneId, withCity = true)
        return if (endDate == startDate) time else "${format("EEE", endDate)} $time"
    }

    private fun clockTime(epochMillis: Long, zoneId: String, withCity: Boolean): String {
        val zone = zoneOf(zoneId)
        val skeleton = if (is24HourFormat()) "Hm" else "hm"
        val time = DateTimeFormatter.ofPattern(bestDateTimePattern(locale(), skeleton), locale())
            .format(Instant.ofEpochMilli(epochMillis).atZone(zone))
        return if (!withCity || zone.normalized() == deviceZone().normalized()) {
            time
        } else {
            "$time (${zone.id.substringAfterLast('/').replace('_', ' ')})"
        }
    }

    private fun format(skeleton: String, date: LocalDate): String = dateForScreen(
        DateTimeFormatter.ofPattern(bestDateTimePattern(locale(), skeleton), locale()).format(date),
        locale()
    )

    @Suppress("SwallowedException")
    private fun zoneOf(zoneId: String): ZoneId = try {
        ZoneId.of(zoneId)
    } catch (exception: DateTimeException) {
        deviceZone()
    }
}
