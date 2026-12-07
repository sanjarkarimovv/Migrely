package com.migrely.app.designsystem.format

import java.time.LocalDate
import java.time.format.DateTimeFormatter
import java.util.Locale
import org.junit.Assert.assertEquals
import org.junit.Test

private val DECEMBER_2: LocalDate = LocalDate.of(2026, 12, 2)

/**
 * A date that starts a line starts with a capital, by the rule of the app's language (BRD D304 (5), EC-L10N-34,
 * change add-es-pt-fr-localization design D3); English and German read as before.
 */
class CapitalizeStartTest {
    private fun format(pattern: String, tag: String, date: LocalDate = DECEMBER_2): String {
        val locale = Locale.forLanguageTag(tag)
        return capitalizeStart(DateTimeFormatter.ofPattern(pattern, locale).format(date), locale)
    }

    @Test
    fun `Given Spanish when a weekday starts the line then it starts upper case`() {
        assertEquals("Miércoles, 2 de diciembre", format("EEEE, d 'de' MMMM", "es-MX"))
    }

    @Test
    fun `Given Portuguese when a weekday starts the line then it starts upper case`() {
        assertEquals("Quarta-feira, 2 de dezembro", format("EEEE, d 'de' MMMM", "pt-BR"))
    }

    @Test
    fun `Given French when a month starts the line then its accent is kept on the capital`() {
        assertEquals("Décembre 2026", format("MMMM y", "fr-FR"))
    }

    /** Uzbek writes weekdays and months in lower case (BRD D312 (6), EC-L10N-70). */
    @Test
    fun `Given Uzbek when a weekday starts the line then it starts upper case`() {
        assertEquals(
            "Payshanba, 3-dekabr",
            format("EEEE, d-MMMM", "uz-UZ", DECEMBER_2.plusDays(1))
        )
    }

    @Test
    fun `Given Uzbek when a month starts a title then it starts upper case`() {
        assertEquals("Oktabr 2026", format("MMMM y", "uz-UZ", LocalDate.of(2026, 10, 1)))
    }

    @Test
    fun `Given Uzbek with its day joined to its month then only the first letter changes`() {
        val uzbek = Locale.forLanguageTag("uz-UZ")
        val joined = keepDayWithMonth("payshanba, 3-dekabr", uzbek)

        assertEquals("P" + joined.drop(1), capitalizeStart(joined, uzbek))
    }

    @Test
    fun `Given a lower-case accented letter first then it becomes its capital`() {
        assertEquals("École", capitalizeStart("école", Locale.FRANCE))
    }

    @Test
    fun `Given a digit first then the text is untouched`() {
        assertEquals("2 déc. 2026", capitalizeStart("2 déc. 2026", Locale.FRANCE))
    }

    @Test
    fun `Given an upper-case start then the text is untouched`() {
        assertEquals("Miércoles", capitalizeStart("Miércoles", Locale.forLanguageTag("es")))
    }

    @Test
    fun `Given an empty text then it stays empty`() {
        assertEquals("", capitalizeStart("", Locale.ENGLISH))
    }

    @Test
    fun `Given only the first letter then the rest keeps its case`() {
        assertEquals("Mié., 2 dic.", capitalizeStart("mié., 2 dic.", Locale.forLanguageTag("es")))
    }

    /** Every day of a year, in every pattern the app's formatters ask for (design D3, risks). */
    @Test
    fun `Given English or German then every date is byte for byte as before`() {
        val patterns = listOf(
            "EEEE, d MMMM",
            "EEEE d MMMM",
            "EEE d MMM",
            "EEE, MMM d",
            "EEE",
            "MMMM y",
            "MMMM",
            "d MMM",
            "MMM d, y",
            "EEEE, MMMM d, y"
        )
        val tags = listOf("en-US", "en-GB", "en-RU", "en", "de-DE", "de-AT", "de-CH")
        val changed = tags.flatMap { tag ->
            val locale = Locale.forLanguageTag(tag)
            patterns.flatMap { pattern ->
                val formatter = DateTimeFormatter.ofPattern(pattern, locale)
                (0L until DAYS_IN_A_YEAR).map { formatter.format(DECEMBER_2.plusDays(it)) }
                    .filter { capitalizeStart(it, locale) != it }
                    .map { "$tag $pattern: $it" }
            }
        }

        assertEquals(emptyList<String>(), changed)
    }

    private companion object {
        const val DAYS_IN_A_YEAR = 366L
    }
}
