package com.migrely.app.locale

import java.time.DayOfWeek
import java.time.temporal.WeekFields
import java.util.Locale
import org.junit.Assert.assertEquals
import org.junit.Test
import org.junit.runner.RunWith
import org.junit.runners.Parameterized

/**
 * The PDF's locale (BRD D309 (2), design D1): the app's formatting locale when the PDF is in the app's language,
 * otherwise the PDF's language with the phone's region, the week starting on the phone's first day.
 */
@RunWith(Parameterized::class)
class ReportLocaleResolverTest(
    private val app: String,
    private val phone: String,
    private val language: String,
    private val expected: String,
    private val firstDay: DayOfWeek
) {
    companion object {
        @JvmStatic
        @Parameterized.Parameters(name = "app {0}, phone {1}, PDF {2} -> {3}, weeks from {4}")
        fun parameters() = listOf(
            // EC-REP-14: a Spanish app on a US phone with an English PDF, and the other way round.
            arrayOf<Any?>("es-US", "es-US", "en", "en-US", DayOfWeek.SUNDAY),
            arrayOf<Any?>("en-US", "en-US", "es", "es-US", DayOfWeek.SUNDAY),
            // The PDF in the app's language: the app's locale as it is, its region kept (D304).
            arrayOf<Any?>("de-AT", "de-AT", "de", "de-AT", DayOfWeek.MONDAY),
            arrayOf<Any?>("es-MX", "es-MX", "es", "es-MX", DayOfWeek.SUNDAY),
            // A phone language outside the five: the app is English with the phone's region.
            arrayOf<Any?>("en-RU", "ru-RU", "fr", "fr-RU", DayOfWeek.MONDAY),
            arrayOf<Any?>("en-RU", "ru-RU", "en", "en-RU", DayOfWeek.MONDAY),
            // The app's region set on Android's App language page is not the phone's: the phone's wins.
            arrayOf<Any?>("es-ES", "en-US", "en", "en-US", DayOfWeek.SUNDAY),
            // A first day chosen in Android's regional preferences stays.
            arrayOf<Any?>(
                "en-US-u-fw-mon",
                "en-US-u-fw-mon",
                "de",
                "de-US-u-fw-mon",
                DayOfWeek.MONDAY
            ),
            arrayOf<Any?>(
                "en-RU-u-fw-sun",
                "ru-RU-u-fw-sun",
                "pt",
                "pt-RU-u-fw-sun",
                DayOfWeek.SUNDAY
            )
        )
    }

    @Test
    fun `When resolving the PDF's locale then the language with the right region and first day`() {
        val locale = ReportLocaleResolver().resolve(
            appLocale = Locale.forLanguageTag(app),
            phoneLocale = Locale.forLanguageTag(phone),
            language = language
        )

        assertEquals(expected, locale.toLanguageTag())
        assertEquals(firstDay, WeekFields.of(locale).firstDayOfWeek)
    }
}
