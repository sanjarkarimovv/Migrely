package com.migrely.app.locale

import java.time.DayOfWeek
import java.time.LocalDate
import java.time.format.DateTimeFormatter
import java.time.format.TextStyle
import java.time.temporal.WeekFields
import java.util.Locale
import org.junit.Assert.assertEquals
import org.junit.Test
import org.junit.runner.RunWith
import org.junit.runners.Parameterized

/**
 * The first supported language of the phone's list decides; a supported language keeps its own locale, anything
 * else gets English with the phone's region (BRD D117, D195, D304, design D1's table). These rows run on the shipped
 * [APP_LANGUAGES]. Portuguese shipped in BRD D304: pt-BR and pt-PT keep their locale (Brazilian text, Portugal's
 * dates), and the German-after-an-unsupported-language row uses Japanese, Sunday-first as pt-BR was. French shipped
 * in BRD D304 too: fr-FR and fr-CA keep their locale (the text of France, each region's dates and first day), and an
 * English language ahead of French still gives English.
 */
@RunWith(Parameterized::class)
class FormattingLocaleResolverTest(
    private val phone: String,
    private val formatting: String,
    private val firstDay: DayOfWeek
) {
    companion object {
        @JvmStatic
        @Parameterized.Parameters(name = "[{0}] formats as {1}, weeks from {2}")
        fun parameters() = listOf(
            arrayOf<Any?>("en-US", "en-US", DayOfWeek.SUNDAY),
            arrayOf<Any?>("en-GB", "en-GB", DayOfWeek.MONDAY),
            arrayOf<Any?>("en", "en", DayOfWeek.SUNDAY),
            arrayOf<Any?>("ru-RU", "en-RU", DayOfWeek.MONDAY),
            // Uzbek (BRD D312): Latin only; a Cyrillic phone gets English text with its own dates.
            arrayOf<Any?>("uz-UZ", "uz-UZ", DayOfWeek.MONDAY),
            arrayOf<Any?>("uz-Latn-UZ", "uz-Latn-UZ", DayOfWeek.MONDAY),
            arrayOf<Any?>("uz-Cyrl-UZ", "en-UZ", DayOfWeek.MONDAY),
            arrayOf<Any?>("ja-JP", "en-JP", DayOfWeek.SUNDAY),
            // Portuguese (BRD D304): Brazilian text everywhere, each region's own dates and first day.
            arrayOf<Any?>("pt-BR", "pt-BR", DayOfWeek.SUNDAY),
            arrayOf<Any?>("pt-PT", "pt-PT", DayOfWeek.SUNDAY),
            arrayOf<Any?>("pt-BR,de-DE", "pt-BR", DayOfWeek.SUNDAY),
            // French (BRD D304): the text of France everywhere, each region's own dates and first day.
            arrayOf<Any?>("fr-FR", "fr-FR", DayOfWeek.MONDAY),
            arrayOf<Any?>("fr-CA", "fr-CA", DayOfWeek.SUNDAY),
            arrayOf<Any?>("fr-BE", "fr-BE", DayOfWeek.MONDAY),
            arrayOf<Any?>("fr-FR,de-DE", "fr-FR", DayOfWeek.MONDAY),
            arrayOf<Any?>("ja-JP,fr-FR", "fr-FR-u-fw-sun", DayOfWeek.SUNDAY),
            arrayOf<Any?>("ru-RU,en-US,fr-FR", "en-RU", DayOfWeek.MONDAY),
            arrayOf<Any?>("ar-EG", "en-EG", DayOfWeek.SATURDAY),
            // A first day chosen in Android's regional preferences stays.
            arrayOf<Any?>("ru-RU-u-fw-sun", "en-RU-u-fw-sun", DayOfWeek.SUNDAY),
            arrayOf<Any?>("en-US-u-fw-mon", "en-US-u-fw-mon", DayOfWeek.MONDAY),
            // German (D195): the German locale itself.
            arrayOf<Any?>("de-DE", "de-DE", DayOfWeek.MONDAY),
            arrayOf<Any?>("de-AT", "de-AT", DayOfWeek.MONDAY),
            arrayOf<Any?>("de-CH", "de-CH", DayOfWeek.MONDAY),
            // German after an unsupported language: German, with the first language's first day.
            arrayOf<Any?>("ru-RU,de-DE", "de-DE", DayOfWeek.MONDAY),
            arrayOf<Any?>("ja-JP,de-DE", "de-DE-u-fw-sun", DayOfWeek.SUNDAY),
            // English ahead of German: today's rule on the first language, unchanged.
            arrayOf<Any?>("ru-RU,en-US,de-DE", "en-RU", DayOfWeek.MONDAY),
            // Russian, then English: English (en-RU), so no PDF-language line on the paywall or the report screen.
            arrayOf<Any?>("ru-RU,en-US", "en-RU", DayOfWeek.MONDAY),
            arrayOf<Any?>("en-DE", "en-DE", DayOfWeek.MONDAY),
            // Android 13's app language comes first in the configuration's list.
            arrayOf<Any?>("en-US,de-DE", "en-US", DayOfWeek.SUNDAY),
            arrayOf<Any?>("de-DE,en-US", "de-DE", DayOfWeek.MONDAY),
            // A regional Sunday in German.
            arrayOf<Any?>("de-DE-u-fw-sun", "de-DE-u-fw-sun", DayOfWeek.SUNDAY),
            arrayOf<Any?>("ru-RU-u-fw-sun,de-AT", "de-AT-u-fw-sun", DayOfWeek.SUNDAY),
            // A language picked in Settings comes first, by Android 13's LocaleManager or, below it, by PhoneLanguages
            // (D310). A pick with no region formats with the phone's country, and the week starts where the phone's
            // does, as Match the phone and the PDF (D309) do. A region from Android's App language page is kept.
            arrayOf<Any?>("en,ru-RU", "en-RU", DayOfWeek.MONDAY),
            arrayOf<Any?>("de,ru-RU", "de-RU", DayOfWeek.MONDAY),
            arrayOf<Any?>("en,de-DE", "en-DE", DayOfWeek.MONDAY),
            arrayOf<Any?>("fr,en-US", "fr-US", DayOfWeek.SUNDAY),
            arrayOf<Any?>("fr,ru-RU", "fr-RU", DayOfWeek.MONDAY),
            arrayOf<Any?>("pt,en-US", "pt-US", DayOfWeek.SUNDAY),
            arrayOf<Any?>("en,ru-RU-u-fw-sun", "en-RU-u-fw-sun", DayOfWeek.SUNDAY),
            arrayOf<Any?>("en-GB,ru-RU", "en-GB", DayOfWeek.MONDAY),
            arrayOf<Any?>("es-ES,en-US", "es-ES", DayOfWeek.MONDAY)
        )
    }

    private val classUnderTest = FormattingLocaleResolver()

    @Test
    fun `When resolving then the first supported language with the phone's region`() {
        val resolved = classUnderTest.resolve(phone.split(",").map(Locale::forLanguageTag))

        assertEquals(formatting, resolved.toLanguageTag())
        assertEquals(firstDay, WeekFields.of(resolved).firstDayOfWeek)
    }
}

/**
 * The same rule with Spanish, Portuguese and French supported (BRD D304, change add-es-pt-fr-localization design D2's
 * table): any supported language other than English keeps its own locale, its region and the phone's first day.
 * A test-only language set, so the rule is proven before any of the three ships.
 */
@RunWith(Parameterized::class)
class FormattingLocaleResolverMoreLanguagesTest(
    private val phone: String,
    private val formatting: String,
    private val firstDay: DayOfWeek
) {
    companion object {
        private val LANGUAGES = setOf("en", "de", "es", "pt", "fr")

        private fun firstDayOf(tag: String) =
            WeekFields.of(Locale.forLanguageTag(tag)).firstDayOfWeek

        @JvmStatic
        @Parameterized.Parameters(name = "[{0}] formats as {1}, weeks from {2}")
        fun parameters() = listOf(
            arrayOf<Any?>("es-MX", "es-MX", DayOfWeek.SUNDAY),
            arrayOf<Any?>("es-419", "es-419", firstDayOf("es-419")),
            arrayOf<Any?>("pt-BR", "pt-BR", DayOfWeek.SUNDAY),
            arrayOf<Any?>("pt-PT", "pt-PT", DayOfWeek.SUNDAY),
            arrayOf<Any?>("fr-CA", "fr-CA", DayOfWeek.SUNDAY),
            arrayOf<Any?>("fr-FR", "fr-FR", DayOfWeek.MONDAY),
            // An unsupported language first: the first supported one, with the first language's
            // first day.
            arrayOf<Any?>("ca-ES,es-ES", "es-ES", DayOfWeek.MONDAY),
            arrayOf<Any?>("ru-RU,es-ES", "es-ES", DayOfWeek.MONDAY),
            arrayOf<Any?>("it-IT,pt-BR", "pt-BR-u-fw-mon", DayOfWeek.MONDAY),
            arrayOf<Any?>("tr-TR,es-ES", "es-ES", DayOfWeek.MONDAY),
            // English ahead: today's rule on the first language, unchanged.
            arrayOf<Any?>("ru-RU,en-US,fr-FR", "en-RU", DayOfWeek.MONDAY),
            arrayOf<Any?>("ru-RU,en-US", "en-RU", DayOfWeek.MONDAY),
            // Android 13's per-app Español with no region on an English (United States) phone: the phone's country,
            // as a pick in Settings, which writes this same tag (D310, lead decision on review M1; was "es").
            arrayOf<Any?>("es,en-US", "es-US", DayOfWeek.SUNDAY),
            // A first day chosen in Android's regional preferences stays.
            arrayOf<Any?>("pt-BR-u-fw-mon", "pt-BR-u-fw-mon", DayOfWeek.MONDAY),
            // German and English as before.
            arrayOf<Any?>("de-DE", "de-DE", DayOfWeek.MONDAY),
            arrayOf<Any?>("ru-RU,de-DE", "de-DE", DayOfWeek.MONDAY),
            arrayOf<Any?>("fr-FR,de-DE", "fr-FR", DayOfWeek.MONDAY),
            arrayOf<Any?>("ru-RU,en-US,de-DE", "en-RU", DayOfWeek.MONDAY),
            arrayOf<Any?>("en-US", "en-US", DayOfWeek.SUNDAY),
            arrayOf<Any?>("uz-UZ", "en-UZ", DayOfWeek.MONDAY)
        )
    }

    private val classUnderTest = FormattingLocaleResolver(LANGUAGES)

    @Test
    fun `When resolving then the first supported language with the phone's region`() {
        val resolved = classUnderTest.resolve(phone.split(",").map(Locale::forLanguageTag))

        assertEquals(formatting, resolved.toLanguageTag())
        assertEquals(firstDay, WeekFields.of(resolved).firstDayOfWeek)
    }
}

class FormattingLocaleResolverNamesTest {
    private val classUnderTest = FormattingLocaleResolver()

    @Test
    fun `Given a Russian phone then English names and weeks from Monday`() {
        val resolved = classUnderTest.resolve(listOf(Locale.forLanguageTag("ru-RU")))

        assertEquals(
            "Sunday 25 October",
            DateTimeFormatter.ofPattern("EEEE d MMMM", resolved).format(LocalDate.of(2026, 10, 25))
        )
        assertEquals("M", DayOfWeek.MONDAY.getDisplayName(TextStyle.NARROW, resolved))
        assertEquals(DayOfWeek.MONDAY, WeekFields.of(Locale.forLanguageTag("en-RU")).firstDayOfWeek)
    }

    @Test
    fun `Given a German phone then German names`() {
        val resolved = classUnderTest.resolve(listOf(Locale.forLanguageTag("de-DE")))

        assertEquals(
            "Sonntag, 22. November",
            DateTimeFormatter.ofPattern("EEEE, d. MMMM", resolved)
                .format(LocalDate.of(2026, 11, 22))
        )
    }

    @Test
    fun `Given Spanish (Mexico) with Spanish supported then Spanish names and a decimal point`() {
        val resolved = FormattingLocaleResolver(setOf("en", "de", "es"))
            .resolve(listOf(Locale.forLanguageTag("es-MX")))

        assertEquals(
            "miércoles, 2 de diciembre",
            DateTimeFormatter.ofPattern("EEEE, d 'de' MMMM", resolved)
                .format(LocalDate.of(2026, 12, 2))
        )
        assertEquals("2.5", String.format(resolved, "%.1f", 2.5))
    }

    @Test
    fun `Given Spanish (Mexico) with the shipped languages then Spanish with Mexico's region`() {
        val resolved = classUnderTest.resolve(listOf(Locale.forLanguageTag("es-MX")))

        assertEquals("es-MX", resolved.toLanguageTag())
    }

    @Test
    fun `Given no country then plain English, weeks from the phone's day`() {
        val phone = Locale.forLanguageTag("ru")
        val resolved = classUnderTest.resolve(listOf(phone))

        assertEquals(Locale.ENGLISH.language, resolved.language)
        assertEquals("", resolved.country)
        assertEquals(WeekFields.of(phone).firstDayOfWeek, WeekFields.of(resolved).firstDayOfWeek)
    }

    @Test
    fun `Given German with no country then plain German, weeks from the phone's day`() {
        val phone = Locale.forLanguageTag("de")
        val resolved = classUnderTest.resolve(listOf(phone))

        assertEquals(phone, resolved)
        assertEquals(WeekFields.of(phone).firstDayOfWeek, WeekFields.of(resolved).firstDayOfWeek)
    }

    @Test
    fun `Given an empty list then the default locale's rule`() {
        val resolved = classUnderTest.resolve(emptyList())

        assertEquals(classUnderTest.resolve(listOf(Locale.getDefault())), resolved)
    }
}
