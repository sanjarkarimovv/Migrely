package com.migrely.app.designsystem.format

import android.app.Application
import android.icu.text.DateFormatSymbols
import android.icu.util.ULocale
import java.util.Locale
import org.junit.Assert.assertEquals
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

private val UZBEK: Locale = Locale.forLanguageTag("uz-UZ")
private val OLD_LETTERS = Regex("""[sScC][hH]|[ʻ‘']""")

/**
 * [UzbekLetters] on the names Android's own ICU gives an Uzbek phone (BRD D312 (4)), on the oldest and the newest
 * Android the tests run: every weekday and month, in each context and width, comes out with no old letter, and the
 * months come out as they went in.
 */
@RunWith(RobolectricTestRunner::class)
@Config(sdk = [26, 35], application = Application::class)
class UzbekLettersIcuTest {
    private val symbols = DateFormatSymbols(ULocale.forLocale(UZBEK))
    private val contexts = listOf(DateFormatSymbols.FORMAT, DateFormatSymbols.STANDALONE)
    private val widths = listOf(DateFormatSymbols.WIDE, DateFormatSymbols.ABBREVIATED)

    private fun weekdays() = contexts.flatMap { context ->
        widths.flatMap { width -> symbols.getWeekdays(context, width).filter(String::isNotEmpty) }
    }

    private fun months() = contexts.flatMap { context ->
        widths.flatMap { width -> symbols.getMonths(context, width).toList() }
    }

    @Test
    fun `Given ICU's Uzbek weekdays then none keeps an old letter`() {
        val old = weekdays().map { UzbekLetters.of(it, UZBEK) }.filter(OLD_LETTERS::containsMatchIn)

        assertEquals(emptyList<String>(), old)
    }

    @Test
    fun `Given ICU's Uzbek weekdays then the ones with sh or ch are rewritten`() {
        val wide = symbols.getWeekdays(DateFormatSymbols.FORMAT, DateFormatSymbols.WIDE).drop(1)

        assertEquals(
            listOf(
                "yakşanba",
                "duşanba",
                "seşanba",
                "çorşanba",
                "payşanba",
                "juma",
                "şanba"
            ),
            wide.map { UzbekLetters.of(it, UZBEK).lowercase(UZBEK) }
        )
    }

    @Test
    fun `Given ICU's Uzbek months then they are unchanged`() {
        val months = months()

        assertEquals(months, months.map { UzbekLetters.of(it, UZBEK) })
    }
}
