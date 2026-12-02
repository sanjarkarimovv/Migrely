package com.migrely.app.report.data.mapper

import java.time.DayOfWeek
import java.time.ZoneId
import java.time.ZonedDateTime
import java.time.format.DateTimeFormatter
import java.util.Locale
import org.junit.Assert.assertEquals
import org.junit.Test

private val AFTERNOON: ZonedDateTime =
    ZonedDateTime.of(2026, 10, 20, 14, 30, 0, 0, ZoneId.of("America/New_York"))

class ReportDateTimeFormatterTest {
    private var locale: Locale = Locale.US
    private var is24Hour = false
    private val asked = mutableListOf<Pair<Locale, String>>()
    private var patterns = mapOf("hm" to "h:mm a", "Hm" to "HH:mm")
    private val classUnderTest = ReportDateTimeFormatter(
        locale = { locale },
        is24HourFormat = { is24Hour },
        bestDateTimePattern = { locale, skeleton ->
            asked += locale to skeleton
            patterns.getValue(skeleton)
        }
    )

    @Test
    fun `Given a phone in the US then weeks start on Sunday`() {
        assertEquals(DayOfWeek.SUNDAY, classUnderTest.firstDayOfWeek())
    }

    @Test
    fun `Given a phone in the UK then weeks start on Monday, read at every call`() {
        classUnderTest.firstDayOfWeek()
        locale = Locale.UK

        assertEquals(DayOfWeek.MONDAY, classUnderTest.firstDayOfWeek())
    }

    @Test
    fun `Given a 12-hour phone then the locale's 12-hour time, kept on one line`() {
        assertEquals("2:30\u00A0PM", classUnderTest.formatTime(AFTERNOON))
        assertEquals(listOf(Locale.US to "hm"), asked)
    }

    @Test
    fun `Given a 24-hour phone then the locale's 24-hour time, read at every call`() {
        classUnderTest.formatTime(AFTERNOON)
        locale = Locale.UK
        is24Hour = true

        assertEquals("14:30", classUnderTest.formatTime(AFTERNOON))
        assertEquals(Locale.UK to "Hm", asked.last())
    }

    /**
     * The PDF is English (EC-REP-10, EC-L10N-39), so its 12-hour marker is English on a phone in a translated language
     * too: es-US gave "2:30 p. m." once Spanish shipped (code review of PR #312).
     */
    @Test
    fun `Given a 12-hour phone in Spanish (United States) then the PDF says PM`() {
        locale = Locale.forLanguageTag("es-US")

        assertEquals("2:30\u00A0PM", classUnderTest.formatTime(AFTERNOON))
    }

    /**
     * Every translated language prints the time an English phone of the same region prints ("the same as in the
     * English app", doctor-report spec), so en-CA's "p.m." and en-DE's "pm" are English too. The region and the
     * phone's 12- or 24-hour setting stay; pt-PT and fr-CA guard the next two languages.
     */
    @Test
    fun `Given a 12-hour phone in a translated language then the PDF's time is English`() {
        val phones = listOf("es-US", "es-MX", "es-ES", "pt-PT", "pt-BR", "fr-CA", "fr-FR", "de-DE")
        phones.forEach { tag ->
            locale = Locale.forLanguageTag(tag)
            val english = Locale.forLanguageTag("en-${locale.country}")

            assertEquals(
                tag,
                DateTimeFormatter.ofPattern("h:mm a", english)
                    .format(AFTERNOON)
                    .replace(' ', '\u00A0'),
                classUnderTest.formatTime(AFTERNOON)
            )
            assertEquals(tag, english to "hm", asked.last())
        }
    }

    @Test
    fun `Given a translated language then the time keeps the phone's first day`() {
        locale = Locale.forLanguageTag("es-MX-u-fw-mon")

        classUnderTest.formatTime(AFTERNOON)

        assertEquals(Locale.forLanguageTag("en-MX-u-fw-mon"), asked.last().first)
        assertEquals(DayOfWeek.MONDAY, classUnderTest.firstDayOfWeek())
    }

    @Test
    fun `Given a 24-hour phone in a translated language then the 24-hour time`() {
        locale = Locale.forLanguageTag("fr-CA")
        is24Hour = true

        assertEquals("14:30", classUnderTest.formatTime(AFTERNOON))
        assertEquals(Locale.forLanguageTag("en-CA") to "Hm", asked.last())
    }

    @Test
    fun `Given a pattern with a narrow no-break space then it is kept`() {
        patterns = mapOf("hm" to "h:mm\u202Fa")

        assertEquals("2:30\u202FPM", classUnderTest.formatTime(AFTERNOON))
    }
}
