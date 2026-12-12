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
    private val intervals = mutableListOf<Triple<LocalDate, LocalDate, Locale>>()

    /** What ICU gives for 12 to 30 September 2026 in Uzbek: U+2009 around the dash, a hyphen before the month. */
    private var interval = "12\u2009–\u200930-sentabr, 2026"
    private val classUnderTest = ReportDateTimeFormatter(
        is24HourFormat = { is24Hour },
        bestDateTimePattern = { locale, skeleton ->
            asked += locale to skeleton
            patterns.getValue(skeleton)
        },
        dateInterval = { from, to, locale ->
            intervals += Triple(from, to, locale)
            interval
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
            bestDateTimePattern = { _, skeleton -> patterns.getValue(skeleton) },
            dateInterval = { _, _, _ -> "" }
        )

        assertEquals("En:October de 2026", lettered.formatMonth(YearMonth.of(2026, 10), Locale.US))
        assertEquals("en:20 Oct 2026", lettered.formatDate(LocalDate.of(2026, 10, 20), Locale.US))
        assertEquals("en:2:30\u00A0PM", lettered.formatTime(AFTERNOON, Locale.US))
        assertEquals("WE", lettered.formatWeekdayInitial(DayOfWeek.WEDNESDAY, Locale.US))
    }

    /** A month in part names its days on one line that never breaks (BRD D315 (3), EC-REP-38, ux M2). */
    @Test
    fun `When naming a month in part then the interval of its dates, made no-break`() {
        val uzbek = Locale.forLanguageTag("uz")

        val part = classUnderTest.formatMonthPart(
            LocalDate.of(2026, 9, 12),
            LocalDate.of(2026, 9, 30),
            uzbek
        )

        assertEquals(
            listOf(Triple(LocalDate.of(2026, 9, 12), LocalDate.of(2026, 9, 30), uzbek)),
            intervals
        )
        assertEquals("12\u00A0–\u00A030\u2011sentabr,\u00A02026", part)
    }

    @Test
    fun `Given any spacing ICU gives then no space, thin space or hyphen is left to break at`() {
        interval = "September 12 – 30, 2026 a-b\u2009c"

        val part = classUnderTest.formatMonthPart(
            LocalDate.of(2026, 9, 12),
            LocalDate.of(2026, 9, 30),
            Locale.US
        )

        assertEquals(false, part.any { it == ' ' || it == '\u2009' || it == '-' })
        assertEquals("September\u00A012\u00A0–\u00A030,\u00A02026\u00A0a\u2011b\u00A0c", part)
    }

    /** The language's own letters come first, so a space or hyphen they write is made no-break too (D312 (4)). */
    @Test
    fun `Given the app's letters then the interval goes through them before the no-break step`() {
        val lettered = ReportDateTimeFormatter(
            is24HourFormat = { is24Hour },
            letters = { text, locale -> "${locale.language} $text-x" },
            bestDateTimePattern = { _, skeleton -> patterns.getValue(skeleton) },
            dateInterval = { _, _, _ -> "1 December 2026" }
        )

        assertEquals(
            "en\u00A01\u00A0December\u00A02026\u2011x",
            lettered.formatMonthPart(
                LocalDate.of(2026, 12, 1),
                LocalDate.of(2026, 12, 1),
                Locale.UK
            )
        )
    }

    @Test
    fun `Given no letters then Android's own initial`() {
        assertEquals("W", classUnderTest.formatWeekdayInitial(DayOfWeek.WEDNESDAY, Locale.US))
    }
}
