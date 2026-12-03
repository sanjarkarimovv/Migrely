package com.migrely.app.locale

import com.migrely.app.report.data.mapper.ReportDateTimeFormatter
import java.time.DayOfWeek
import java.time.ZoneId
import java.time.ZonedDateTime
import java.time.format.DateTimeFormatter
import java.util.Locale
import org.junit.Assert.assertEquals
import org.junit.Test
import org.junit.runner.RunWith
import org.junit.runners.Parameterized

private val AFTERNOON: ZonedDateTime =
    ZonedDateTime.of(2026, 10, 20, 14, 30, 0, 0, ZoneId.of("UTC"))

/**
 * The resolved formatting locale reaches the English PDF as ReportModule wires it (EC-REP-10, EC-L10N-39): on a
 * 12-hour phone the time is what an English phone of the same region prints, with the phone's first day kept. A
 * test-only language set adds Portuguese and French, so their PRs cannot bring "p. m." back. German's 12-hour "PM"
 * becomes en-DE's "pm", which is what the app in English prints on the same phone.
 */
@RunWith(Parameterized::class)
class ReportTimeLocaleTest(
    private val phone: String,
    private val time: String,
    private val firstDay: DayOfWeek
) {
    companion object {
        private val LANGUAGES = setOf("en", "de", "es", "pt", "fr")

        private fun english(region: String): String =
            DateTimeFormatter.ofPattern("h:mm a", Locale.forLanguageTag("en-$region"))
                .format(AFTERNOON)
                .replace(' ', '\u00A0')

        @JvmStatic
        @Parameterized.Parameters(name = "[{0}] prints {1} in the PDF, weeks from {2}")
        fun parameters() = listOf(
            arrayOf<Any?>("es-US", "2:30\u00A0PM", DayOfWeek.SUNDAY),
            arrayOf<Any?>("es-MX", "2:30\u00A0PM", DayOfWeek.SUNDAY),
            arrayOf<Any?>("pt-PT", "2:30\u00A0PM", DayOfWeek.SUNDAY),
            arrayOf<Any?>("it-IT,pt-BR", "2:30\u00A0PM", DayOfWeek.MONDAY),
            arrayOf<Any?>("fr-CA", english("CA"), DayOfWeek.SUNDAY),
            arrayOf<Any?>("fr-FR", english("FR"), DayOfWeek.MONDAY),
            arrayOf<Any?>("de-DE", english("DE"), DayOfWeek.MONDAY),
            arrayOf<Any?>("en-US", "2:30\u00A0PM", DayOfWeek.SUNDAY)
        )
    }

    private val resolved = FormattingLocaleResolver(LANGUAGES)
    private var locale: Locale = Locale.ROOT
    private val classUnderTest = ReportDateTimeFormatter(
        locale = { locale },
        is24HourFormat = { false },
        bestDateTimePattern = { _, _ -> "h:mm a" }
    )

    @Test
    fun `Given a 12-hour phone then the PDF's time is English with the region and first day`() {
        locale = resolved.resolve(phone.split(",").map(Locale::forLanguageTag))

        assertEquals(time, classUnderTest.formatTime(AFTERNOON))
        assertEquals(firstDay, classUnderTest.firstDayOfWeek())
    }
}
