package com.migrely.app.designsystem.format

import java.time.LocalDate
import java.time.format.DateTimeFormatter
import java.util.Locale
import org.junit.Assert.assertEquals
import org.junit.Test

private const val JOINER = "\u2060"
private val UZBEK_UZ: Locale = Locale.forLanguageTag("uz-UZ")

/**
 * A day number never ends a line on its hyphen (BRD D312 (6), EC-L10N-70, change add-uzbek-localization design D4):
 * Uzbek writes "7-dekabr", and a word joiner after the hyphen keeps "7-" with its month.
 */
class KeepDayWithMonthTest {
    @Test
    fun `Given a day number, a hyphen and a month then a joiner follows the hyphen`() {
        assertEquals("7-${JOINER}dekabr", keepDayWithMonth("7-dekabr", UZBEK_UZ))
    }

    @Test
    fun `Given an Uzbek date from the locale's data then its day keeps its month`() {
        val text = DateTimeFormatter.ofPattern(
            "EEEE, d-MMMM",
            UZBEK_UZ
        ).format(LocalDate.of(2026, 12, 3))

        assertEquals("payshanba, 3-${JOINER}dekabr", keepDayWithMonth(text, UZBEK_UZ))
    }

    @Test
    fun `Given several dates then each day keeps its month`() {
        assertEquals(
            "7-${JOINER}dekabr – 21-${JOINER}dekabr",
            keepDayWithMonth("7-dekabr – 21-dekabr", UZBEK_UZ)
        )
    }

    @Test
    fun `Given digits on both sides of a hyphen then nothing changes`() {
        assertEquals("2026-12-07", keepDayWithMonth("2026-12-07", UZBEK_UZ))
    }

    @Test
    fun `Given letters on both sides of a hyphen then nothing changes`() {
        val text = "Quarta-feira, 2 de dezembro"

        assertEquals(text, keepDayWithMonth(text, UZBEK_UZ))
    }

    @Test
    fun `Given a letter then a hyphen then a digit then nothing changes`() {
        assertEquals("dek-7", keepDayWithMonth("dek-7", UZBEK_UZ))
    }

    @Test
    fun `Given a text already joined then it is not joined twice`() {
        val once = keepDayWithMonth("7-dekabr", UZBEK_UZ)

        assertEquals(once, keepDayWithMonth(once, UZBEK_UZ))
    }

    /** CLDR's medium date for en-PK and en-BZ is "dd-MMM-y": only Uzbek gets the joiner (code review, S4). */
    @Test
    fun `Given another language's day number, a hyphen and a month then nothing changes`() {
        listOf("en-PK", "en-BZ", "en-IN", "de-DE", "fr-FR").map(Locale::forLanguageTag).forEach {
            assertEquals(it.toLanguageTag(), "07-Dec-2026", keepDayWithMonth("07-Dec-2026", it))
        }
    }

    @Test
    fun `Given Uzbek in another region or script tag then the day keeps its month`() {
        listOf("uz", "uz-Latn-AF", "uz-Latn-UZ").map(Locale::forLanguageTag).forEach {
            assertEquals(it.toLanguageTag(), "7-${JOINER}dekabr", keepDayWithMonth("7-dekabr", it))
        }
    }

    @Test
    fun `Given an empty text then it stays empty`() {
        assertEquals("", keepDayWithMonth("", UZBEK_UZ))
    }
}
