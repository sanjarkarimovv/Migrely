package com.migrely.app.locale

import java.time.DayOfWeek
import java.time.LocalDate
import java.time.format.DateTimeFormatter
import java.time.temporal.WeekFields
import java.util.Locale
import org.junit.Assert.assertEquals
import org.junit.Test
import org.junit.runner.RunWith
import org.junit.runners.Parameterized

/** The shipped languages and Uzbek: a test-only set, so the script rule is proven before Uzbek ships (task 2.1). */
private val WITH_UZBEK = APP_LANGUAGES + "uz"

/**
 * Uzbek counts only in Latin script, given or likely, as Android matches `values-uz` (BRD D312 (2), change
 * add-uzbek-localization design D1's table): a Cyrillic or Arabic Uzbek phone skips Uzbek, so its words and its dates
 * are in the same language. Every row of the table, and a pick of Uzbek on a phone whose region alone would make it
 * Arabic or Cyrillic.
 */
@RunWith(Parameterized::class)
class FormattingLocaleResolverUzbekTest(
    private val phone: String,
    private val formatting: String,
    private val firstDay: DayOfWeek
) {
    companion object {
        @JvmStatic
        @Parameterized.Parameters(name = "[{0}] formats as {1}, weeks from {2}")
        fun parameters() = listOf(
            // Latin, or no script with Latin likely: Uzbek, its region kept.
            arrayOf<Any?>("uz-UZ", "uz-UZ", DayOfWeek.MONDAY),
            arrayOf<Any?>("uz-Latn-UZ", "uz-Latn-UZ", DayOfWeek.MONDAY),
            arrayOf<Any?>("uz", "uz", WeekFields.of(Locale.forLanguageTag("uz")).firstDayOfWeek),
            // No region: the next listed locale's (D310 (9)).
            arrayOf<Any?>("uz,en-US", "uz-US", DayOfWeek.SUNDAY),
            // Cyrillic or Arabic, given or likely: Uzbek is skipped as Android's resources skip it.
            arrayOf<Any?>("uz-Cyrl-UZ", "en-UZ", DayOfWeek.MONDAY),
            arrayOf<Any?>("uz-Cyrl-UZ,de-DE", "de-DE", DayOfWeek.MONDAY),
            arrayOf<Any?>("uz-AF", "en-AF", DayOfWeek.SATURDAY),
            arrayOf<Any?>("uz-Arab-AF", "en-AF", DayOfWeek.SATURDAY),
            arrayOf<Any?>("uz-CN", "en-CN", DayOfWeek.MONDAY),
            // An explicit Latin script wins over the region.
            arrayOf<Any?>("uz-Latn-AF", "uz-Latn-AF", DayOfWeek.SATURDAY),
            // Russian phones (EC-L10N-65).
            arrayOf<Any?>("ru-RU", "en-RU", DayOfWeek.MONDAY),
            arrayOf<Any?>("ru-RU,uz-UZ", "uz-UZ", DayOfWeek.MONDAY),
            arrayOf<Any?>("ru-RU,en-US,uz-UZ", "en-RU", DayOfWeek.MONDAY),
            // Uzbek picked in Settings ("uz") on a Russian phone: the phone's region and first day.
            arrayOf<Any?>("uz,ru-RU", "uz-RU", DayOfWeek.MONDAY),
            // Picked on a phone in Afghanistan or China: Uzbek, its Latin script made explicit, never Arabic or
            // Cyrillic dates under Latin words.
            arrayOf<Any?>("uz,fa-AF", "uz-Latn-AF", DayOfWeek.SATURDAY),
            arrayOf<Any?>("uz,zh-CN", "uz-Latn-CN", DayOfWeek.MONDAY),
            // The other languages as before.
            arrayOf<Any?>("de-DE", "de-DE", DayOfWeek.MONDAY),
            arrayOf<Any?>("fr,en-US", "fr-US", DayOfWeek.SUNDAY),
            arrayOf<Any?>("en-US", "en-US", DayOfWeek.SUNDAY)
        )
    }

    private val classUnderTest = FormattingLocaleResolver(WITH_UZBEK)

    @Test
    fun `When resolving then Uzbek only in Latin script`() {
        val resolved = classUnderTest.resolve(phone.split(",").map(Locale::forLanguageTag))

        assertEquals(formatting, resolved.toLanguageTag())
        assertEquals(firstDay, WeekFields.of(resolved).firstDayOfWeek)
    }
}

class FormattingLocaleResolverUzbekNamesTest {
    private val classUnderTest = FormattingLocaleResolver(WITH_UZBEK)

    private fun monthOf(phone: String): String = DateTimeFormatter.ofPattern(
        "MMMM",
        classUnderTest.resolve(phone.split(",").map(Locale::forLanguageTag))
    ).format(LocalDate.of(2026, 12, 7))

    @Test
    fun `Given a Cyrillic Uzbek phone then the month is English`() {
        assertEquals("December", monthOf("uz-Cyrl-UZ"))
    }

    @Test
    fun `Given the shipped languages then Uzbek is not spoken yet`() {
        assertEquals(
            "en-UZ",
            FormattingLocaleResolver().resolve(listOf(Locale.forLanguageTag("uz-UZ"))).toLanguageTag()
        )
    }
}
