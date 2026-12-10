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

    /** A screen date in the new letters (EC-L10N-95): the converter, then the capital. */
    private fun uzbekLine(pattern: String, date: LocalDate, tag: String = "uz-UZ"): String {
        val locale = Locale.forLanguageTag(tag)
        val screen =
            dateForScreen(DateTimeFormatter.ofPattern(pattern, locale).format(date), locale)
        return capitalizeStart(screen, locale)
    }

    @Test
    fun `Given Uzbek dates in the new letters opening with ç, ş and i then their capitals`() {
        assertEquals("\u00C7or\u015Fanba, 2-\u2060dekabr", uzbekLine("EEEE, d-MMMM", DECEMBER_2))
        val saturday = DECEMBER_2.plusDays(3)
        assertEquals("\u015Eanba, 5-\u2060dekabr", uzbekLine("EEEE, d-MMMM", saturday))
        assertEquals("Iyun 2026", uzbekLine("MMMM y", LocalDate.of(2026, 6, 1)))
    }

    @Test
    fun `Given Uzbek text opening with ğ or ö then their capitals`() {
        val uzbek = Locale.forLanguageTag("uz-UZ")

        assertEquals("\u011Ei\u015Ft", capitalizeStart("\u011Fi\u015Ft", uzbek))
        assertEquals("\u00D6\u00E7iq", capitalizeStart("\u00F6\u00E7iq", uzbek))
    }

    /** Uzbek's capital of i is I, never Turkish İ, on a Turkish phone too (uz-TR, the phone's default Turkish). */
    @Test
    fun `Given the Uzbek app on a Turkish phone then i starts as I`() {
        val phone = Locale.getDefault()
        Locale.setDefault(Locale.forLanguageTag("tr-TR"))
        try {
            assertEquals("Iyun 2026", uzbekLine("MMMM y", LocalDate.of(2026, 6, 1), "uz-TR"))
        } finally {
            Locale.setDefault(phone)
        }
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
