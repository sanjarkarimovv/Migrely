package com.migrely.app.report.data.mapper

import java.time.DayOfWeek
import java.time.LocalDate
import java.time.YearMonth
import java.time.ZonedDateTime
import java.time.format.DateTimeFormatter
import java.time.temporal.TemporalAccessor
import java.time.temporal.WeekFields
import java.util.Locale

private const val NO_BREAK_SPACE = '\u00A0'
private const val DATE_SKELETON = "yMMMd"
private const val MONTH_SKELETON = "yMMMM"

/**
 * Dates, times and weeks in the report's locale (BRD D309 (2), EC-TIM-05): each a pattern Android gives for the locale,
 * so "3 Dec 2026" in en-GB, "Dec 3, 2026" in en-US and "3 dic 2026" in Spanish, and a time in the phone's 12- or
 * 24-hour form. The phone's setting is read when a report is made; [bestDateTimePattern] is Android's
 * `DateFormat.getBestDateTimePattern`, a function so tests can fix it.
 */
class ReportDateTimeFormatter(
    private val is24HourFormat: () -> Boolean,
    private val bestDateTimePattern: (Locale, String) -> String
) {
    /** The locale's first day of the week, where the app's month calendar starts its weeks. */
    fun firstDayOfWeek(locale: Locale): DayOfWeek = WeekFields.of(locale).firstDayOfWeek

    /**
     * "9:00 AM" on a 12-hour phone in en-US, "9:00 a. m." in Spanish and "09:00" on a 24-hour one, in the report's
     * language (EC-REP-14). Its spaces do not break, so a narrow cell never leaves "AM" or "a. m." alone on a line.
     */
    fun formatTime(time: ZonedDateTime, locale: Locale): String {
        val skeleton = if (is24HourFormat()) "Hm" else "hm"
        return format(time, locale, skeleton).replace(' ', NO_BREAK_SPACE)
    }

    fun formatDate(date: LocalDate, locale: Locale): String = format(date, locale, DATE_SKELETON)

    /** A calendar month's title, with a capital first letter in every language ("Diciembre de 2026"). */
    fun formatMonth(month: YearMonth, locale: Locale): String =
        format(month, locale, MONTH_SKELETON).replaceFirstChar { it.titlecase(locale) }

    private fun format(value: TemporalAccessor, locale: Locale, skeleton: String): String =
        DateTimeFormatter.ofPattern(bestDateTimePattern(locale, skeleton), locale).format(value)
}
