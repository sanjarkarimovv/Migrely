package com.migrely.app.designsystem.format

import java.time.DayOfWeek
import java.util.Locale
import org.junit.Assert.assertEquals
import org.junit.Test

private val UZBEK: Locale = Locale.forLanguageTag("uz-UZ")

// Android's (CLDR's) Uzbek weekdays, full and short, Monday first, and their spelling in the new alphabet.
private val WEEKDAYS = listOf(
    "dushanba" to "duşanba",
    "seshanba" to "seşanba",
    "chorshanba" to "çorşanba",
    "payshanba" to "payşanba",
    "juma" to "juma",
    "shanba" to "şanba",
    "yakshanba" to "yakşanba"
)
private val SHORT_WEEKDAYS = listOf(
    "Dush" to "Duş",
    "Sesh" to "Seş",
    "Chor" to "Çor",
    "Pay" to "Pay",
    "Jum" to "Jum",
    "Shan" to "Şan",
    "Yak" to "Yak"
)
private val MONTHS = listOf(
    "yanvar", "fevral", "mart", "aprel", "may", "iyun",
    "iyul", "avgust", "sentabr", "oktabr", "noyabr", "dekabr"
)

/** Android's old-alphabet Uzbek dates in the letters of Law OʻRQ-1184 (BRD D312 (4)). */
class UzbekLettersTest {
    private fun uzbek(text: String) = UzbekLetters.of(text, UZBEK)

    @Test
    fun `Given every weekday, full and short, then sh and ch are new letters`() {
        val capitalised = WEEKDAYS.map { (old, new) -> old.capitalize() to new.capitalize() }
        val pairs = WEEKDAYS + capitalised + SHORT_WEEKDAYS

        assertEquals(pairs.map { it.second }, pairs.map { uzbek(it.first) })
    }

    @Test
    fun `Given every month, full, short and capitalised, then it is unchanged`() {
        val months = MONTHS + MONTHS.map { it.take(3) } + MONTHS.map { it.capitalize() }

        assertEquals(months, months.map(::uzbek))
    }

    @Test
    fun `Given o and g with each apostrophe, in both cases, then O and G with their marks`() {
        val olds = listOf("oʻ", "o‘", "o'", "Oʻ", "O‘", "O'", "gʻ", "g‘", "g'", "Gʻ")

        assertEquals(
            listOf("ö", "ö", "ö", "Ö", "Ö", "Ö", "ğ", "ğ", "ğ", "Ğ"),
            olds.map(::uzbek)
        )
    }

    @Test
    fun `Given capitals then each new letter keeps the first letter's case`() {
        assertEquals("ŞANBA ÇOR", uzbek("SHANBA CHOR"))
    }

    @Test
    fun `Given a whole date then only the old letters change`() {
        assertEquals(
            "Çorşanba, 2-dekabr, 14:05",
            uzbek("Chorshanba, 2-dekabr, 14:05")
        )
    }

    @Test
    fun `Given a text in the new letters then a second pass changes nothing`() {
        val once = (WEEKDAYS + SHORT_WEEKDAYS).joinToString(" ") { uzbek(it.first) }

        assertEquals(once, uzbek(once))
    }

    @Test
    fun `Given another language then nothing changes`() {
        listOf("en-US", "de-DE", "fr-FR", "es-MX", "pt-BR").forEach { tag ->
            val text = "Shanba ch o' Schach"

            assertEquals(tag, text, UzbekLetters.of(text, Locale.forLanguageTag(tag)))
        }
    }

    @Test
    fun `Given Uzbek then each weekday's initial is its new first letter`() {
        assertEquals(
            listOf("D", "S", "Ç", "P", "J", "Ş", "Y"),
            DayOfWeek.entries.map { UzbekLetters.initial(it, UZBEK) }
        )
    }

    @Test
    fun `Given English then each weekday's initial is Android's own`() {
        assertEquals(
            listOf("M", "T", "W", "T", "F", "S", "S"),
            DayOfWeek.entries.map { UzbekLetters.initial(it, Locale.US) }
        )
    }

    @Test
    fun `Given a date for a screen then new letters and the day joined to its month`() {
        assertEquals(
            "Şanba, 5-⁠dekabr",
            dateForScreen("Shanba, 5-dekabr", UZBEK)
        )
    }

    private fun String.capitalize() = replaceFirstChar { it.titlecase(UZBEK) }
}
