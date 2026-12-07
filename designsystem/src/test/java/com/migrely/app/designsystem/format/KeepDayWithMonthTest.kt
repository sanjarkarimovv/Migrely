package com.migrely.app.designsystem.format

import java.time.LocalDate
import java.time.format.DateTimeFormatter
import java.util.Locale
import org.junit.Assert.assertEquals
import org.junit.Test

private const val JOINER = "\u2060"

/**
 * A day number never ends a line on its hyphen (BRD D312 (6), EC-L10N-70, change add-uzbek-localization design D4):
 * Uzbek writes "7-dekabr", and a word joiner after the hyphen keeps "7-" with its month.
 */
class KeepDayWithMonthTest {
    @Test
    fun `Given a day number, a hyphen and a month then a joiner follows the hyphen`() {
        assertEquals("7-${JOINER}dekabr", keepDayWithMonth("7-dekabr"))
    }

    @Test
    fun `Given an Uzbek date from the locale's data then its day keeps its month`() {
        val uzbek = Locale.forLanguageTag("uz-UZ")
        val text = DateTimeFormatter.ofPattern(
            "EEEE, d-MMMM",
            uzbek
        ).format(LocalDate.of(2026, 12, 3))

        assertEquals("payshanba, 3-${JOINER}dekabr", keepDayWithMonth(text))
    }

    @Test
    fun `Given several dates then each day keeps its month`() {
        assertEquals(
            "7-${JOINER}dekabr – 21-${JOINER}dekabr",
            keepDayWithMonth("7-dekabr – 21-dekabr")
        )
    }

    @Test
    fun `Given digits on both sides of a hyphen then nothing changes`() {
        assertEquals("2026-12-07", keepDayWithMonth("2026-12-07"))
    }

    @Test
    fun `Given letters on both sides of a hyphen then nothing changes`() {
        assertEquals("Quarta-feira, 2 de dezembro", keepDayWithMonth("Quarta-feira, 2 de dezembro"))
    }

    @Test
    fun `Given a letter then a hyphen then a digit then nothing changes`() {
        assertEquals("dek-7", keepDayWithMonth("dek-7"))
    }

    @Test
    fun `Given a text already joined then it is not joined twice`() {
        val once = keepDayWithMonth("7-dekabr")

        assertEquals(once, keepDayWithMonth(once))
    }

    @Test
    fun `Given an empty text then it stays empty`() {
        assertEquals("", keepDayWithMonth(""))
    }
}
