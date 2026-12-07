package com.migrely.app.report.data.mapper

import java.time.DayOfWeek
import java.time.LocalDate
import java.time.YearMonth
import java.time.ZoneId
import java.time.ZonedDateTime
import java.util.Locale
import org.junit.Assert.assertEquals
import org.junit.Test

private val AFTERNOON: ZonedDateTime =
    ZonedDateTime.of(2026, 10, 20, 14, 30, 0, 0, ZoneId.of("America/New_York"))
private val SPANISH_US: Locale = Locale.forLanguageTag("es-US")

class ReportDateTimeFormatterTest {
    private var is24Hour = false
    private val asked = mutableListOf<Pair<Locale, String>>()
    private var patterns = mapOf(
        "hm" to "h:mm a",
        "Hm" to "HH:mm",
        "yMMMd" to "d MMM y",
        "yMMMM" to "MMMM 'de' y"
    )
    private val classUnderTest = ReportDateTimeFormatter(
        is24HourFormat = { is24Hour },
        bestDateTimePattern = { locale, skeleton ->
            asked += locale to skeleton
            patterns.getValue(skeleton)
        }
    )

    @Test
    fun `Given the report's locale then its first day of the week`() {
        assertEquals(DayOfWeek.SUNDAY, classUnderTest.firstDayOfWeek(Locale.US))
        assertEquals(DayOfWeek.MONDAY, classUnderTest.firstDayOfWeek(Locale.UK))
        assertEquals(
            DayOfWeek.MONDAY,
            classUnderTest.firstDayOfWeek(Locale.forLanguageTag("en-US-u-fw-mon"))
        )
    }

    @Test
    fun `Given a 12-hour phone then the locale's 12-hour time, kept on one line`() {
        assertEquals("2:30 PM", classUnderTest.formatTime(AFTERNOON, Locale.US))
        assertEquals(listOf(Locale.US to "hm"), asked)
    }

    @Test
    fun `Given a 24-hour phone then the locale's 24-hour time, read at every call`() {
        classUnderTest.formatTime(AFTERNOON, Locale.US)
        is24Hour = true

        assertEquals("14:30", classUnderTest.formatTime(AFTERNOON, Locale.UK))
        assertEquals(Locale.UK to "Hm", asked.last())
    }

    /** The report's language, not English: a Spanish PDF says "p. m.", whole on one line (EC-REP-14). */
    @Test
    fun `Given a Spanish report on a 12-hour phone then p_ m_ with no break inside`() {
        val time = classUnderTest.formatTime(AFTERNOON, SPANISH_US)

        assertEquals(SPANISH_US to "hm", asked.last())
        assertEquals(false, time.contains(' '))
        assertEquals("2:30 p. m.", time)
    }

    @Test
    fun `Given a pattern with a narrow no-break space then it is kept`() {
        patterns = patterns + ("hm" to "h:mm a")

        assertEquals("2:30 PM", classUnderTest.formatTime(AFTERNOON, Locale.US))
    }

    @Test
    fun `When formatting a date then the locale's medium pattern in its language`() {
        assertEquals(
            "3 dic 2026",
            classUnderTest.formatDate(LocalDate.of(2026, 12, 3), Locale.forLanguageTag("es-ES"))
        )
        assertEquals(Locale.forLanguageTag("es-ES") to "yMMMd", asked.last())
    }

    @Test
    fun `When titling a month then a capital first letter, in any language`() {
        assertEquals(
            "Diciembre de 2026",
            classUnderTest.formatMonth(YearMonth.of(2026, 12), Locale.forLanguageTag("es-ES"))
        )
        assertEquals(Locale.forLanguageTag("es-ES") to "yMMMM", asked.last())
    }

    /** The app's letters reach every date of the PDF, and its weekday initials too (BRD D312 (4)). */
    @Test
    fun `Given the app's letters then every formatted text and initial goes through them`() {
        val lettered = ReportDateTimeFormatter(
            is24HourFormat = { is24Hour },
            letters = { text, locale -> "${locale.language}:$text" },
            weekdayInitial = { day, _ -> day.name.take(2) },
            bestDateTimePattern = { _, skeleton -> patterns.getValue(skeleton) }
        )

        assertEquals("En:October de 2026", lettered.formatMonth(YearMonth.of(2026, 10), Locale.US))
        assertEquals("en:20 Oct 2026", lettered.formatDate(LocalDate.of(2026, 10, 20), Locale.US))
        assertEquals("en:2:30\u00A0PM", lettered.formatTime(AFTERNOON, Locale.US))
        assertEquals("WE", lettered.formatWeekdayInitial(DayOfWeek.WEDNESDAY, Locale.US))
    }

    @Test
    fun `Given no letters then Android's own initial`() {
        assertEquals("W", classUnderTest.formatWeekdayInitial(DayOfWeek.WEDNESDAY, Locale.US))
    }
}
