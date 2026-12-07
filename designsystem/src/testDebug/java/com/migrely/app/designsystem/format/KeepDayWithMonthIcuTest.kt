package com.migrely.app.designsystem.format

import android.app.Application
import android.icu.text.DateTimePatternGenerator
import java.time.LocalDate
import java.time.LocalDateTime
import java.time.LocalTime
import java.time.format.DateTimeFormatter
import java.time.format.FormatStyle
import java.util.Locale
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

/** Every skeleton the app's formatters ask Android for (MigrelyDateFormat and the features' formatters). */
private val SKELETONS = listOf(
    "EEEMMMd", "EEEMMMdy", "EEEEMMMMdy", "MMMd", "MMMdy", "EEEEdMMMM",
    "EEEdMMM", "EEEdMMMM", "dMMM", "MMMMy", "EEE"
)
private val FIRST_DAY: LocalDate = LocalDate.of(2026, 1, 1)
private const val DAYS_IN_A_YEAR = 365L

/**
 * [keepDayWithMonth] on the dates Android's own data writes (BRD D312 (6), design D4), on the oldest and the newest
 * Android the tests run: English (en-PK and en-BZ write "dd-MMM-y"), German, Spanish, Portuguese and French dates are
 * returned byte for byte, and Uzbek's "d-MMMM" is the case it exists for. Patterns come from ICU's own generator, which `DateFormat.getBestDateTimePattern`
 * asks on a phone: Robolectric replaces that call on API 26 with one that returns an unknown locale's skeleton as it is.
 * The localized styles (Your data, the report's period, Premium's dates) come from java.time, the JDK's data here.
 */
@RunWith(RobolectricTestRunner::class)
@Config(sdk = [26, 35], application = Application::class)
class KeepDayWithMonthIcuTest {
    private fun datesOf(tag: String): List<String> {
        val locale = Locale.forLanguageTag(tag)
        val days = (0 until DAYS_IN_A_YEAR).map { FIRST_DAY.plusDays(it) }
        val skeletons = SKELETONS.map {
            DateTimeFormatter.ofPattern(bestPattern(locale, it), locale)
        }
        val styles = listOf(FormatStyle.MEDIUM, FormatStyle.LONG).map {
            DateTimeFormatter.ofLocalizedDate(it).withLocale(locale)
        }
        val dateTime = DateTimeFormatter.ofLocalizedDateTime(FormatStyle.MEDIUM, FormatStyle.SHORT)
            .withLocale(locale)
        return days.flatMap { day ->
            (skeletons + styles).map { it.format(day) } +
                dateTime.format(LocalDateTime.of(day, LocalTime.NOON))
        }
    }

    private fun bestPattern(locale: Locale, skeleton: String): String =
        DateTimePatternGenerator.getInstance(locale).getBestPattern(skeleton)

    @Test
    fun `Given the shipped languages then every date is byte for byte as before`() {
        val tags = listOf(
            "en-US", "en-GB", "en-RU", "en", "en-PK", "en-BZ", "en-IN", "de-DE", "de-AT", "de-CH",
            "es-ES", "es-MX", "pt-BR", "pt-PT", "fr-FR", "fr-CA"
        )
        val changed = tags.flatMap { tag ->
            val locale = Locale.forLanguageTag(tag)
            datesOf(tag).filter { keepDayWithMonth(it, locale) != it }.map { "$tag: $it" }
        }

        assertEquals(emptyList<String>(), changed.distinct().take(MAX_SHOWN))
    }

    @Test
    fun `Given Uzbek then a day and its month are joined`() {
        val locale = Locale.forLanguageTag("uz-UZ")
        val day = DateTimeFormatter.ofPattern(bestPattern(locale, "dMMMM"), locale)
            .format(LocalDate.of(2026, 12, 7))

        assertTrue(day, DAY_HYPHEN_LETTER.containsMatchIn(day))
        assertTrue(day, "-\u2060" in keepDayWithMonth(day, locale))
    }

    private companion object {
        val DAY_HYPHEN_LETTER = Regex("""\d-\p{L}""")
        const val MAX_SHOWN = 20
    }
}
