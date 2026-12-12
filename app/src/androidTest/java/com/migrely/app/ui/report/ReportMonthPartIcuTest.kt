package com.migrely.app.ui.report

import android.icu.text.DateIntervalFormat
import android.icu.util.DateInterval
import android.icu.util.TimeZone
import android.os.Build
import android.util.Log
import androidx.test.ext.junit.runners.AndroidJUnit4
import com.migrely.app.designsystem.format.UzbekLetters
import com.migrely.app.di.reportDateTimeFormatter
import java.time.LocalDate
import java.time.ZoneOffset
import java.util.Locale
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith

private val SEPTEMBER_12: LocalDate = LocalDate.of(2026, 9, 12)
private val SEPTEMBER_30: LocalDate = LocalDate.of(2026, 9, 30)
private val DECEMBER_1: LocalDate = LocalDate.of(2026, 12, 1)
private val DECEMBER_11: LocalDate = LocalDate.of(2026, 12, 11)
private const val ASCII = 128
private val LOCALES = listOf("en-GB", "en-US", "de-DE", "es-ES", "pt-BR", "fr-FR", "uz-UZ")

/** The device's own ICU interval in UTC, the test's own call. */
private fun icu(from: LocalDate, to: LocalDate, locale: Locale): String {
    val millis = { date: LocalDate -> date.atStartOfDay(ZoneOffset.UTC).toInstant().toEpochMilli() }
    return DateIntervalFormat.getInstance("yMMMMd", locale)
        .apply { timeZone = TimeZone.GMT_ZONE }
        .format(DateInterval(millis(from), millis(to)))
}

private fun noBreak(text: String) =
    text.replace(' ', '\u00A0').replace('\u2009', '\u00A0').replace('-', '\u2011')

/** Each character outside ASCII as its code point, so the evidence shows which space ICU used. */
private fun codes(text: String) =
    text.map { if (it.code < ASCII) "$it" else "<U+%04X>".format(it.code) }.joinToString("")

/**
 * A month in part with the device's real ICU (BRD D315 (3), EC-REP-38, ux M2, task 4.1): the app's formatter gives the
 * device's interval for the dates, in the language's letters and no-break, whatever spacing this Android's ICU uses.
 * Every locale's strings are logged under "T103" with their code points, for the evidence of each API level.
 */
@RunWith(AndroidJUnit4::class)
class ReportMonthPartIcuTest {
    private val formatter = reportDateTimeFormatter { true }

    @Test
    fun givenTheSpecsLocales_thenEachRangeIsTheDevicesIntervalLetteredAndNoBreak() {
        listOf("en-GB", "de-DE", "uz-UZ").map(Locale::forLanguageTag).forEach { locale ->
            listOf(SEPTEMBER_12 to SEPTEMBER_30, DECEMBER_1 to DECEMBER_11).forEach { (from, to) ->
                val cell = formatter.formatMonthPart(from, to, locale)

                assertEquals(
                    "$locale",
                    noBreak(UzbekLetters.of(icu(from, to, locale), locale)),
                    cell
                )
                assertFalse("$locale $cell", cell.any { it == ' ' || it == '\u2009' || it == '-' })
                assertTrue("$locale $cell", cell.contains("2026"))
            }
        }
    }

    @Test
    fun givenEachLanguage_thenTheRangeNamesItsDaysAndMonth_andOneDayIsOneDate() {
        val month = mapOf(
            "en" to "September",
            "de" to "September",
            "es" to "septiembre",
            "pt" to "setembro",
            "fr" to "septembre",
            "uz" to "sentabr"
        )
        LOCALES.map(Locale::forLanguageTag).forEach { locale ->
            val range = formatter.formatMonthPart(SEPTEMBER_12, SEPTEMBER_30, locale)
            val day = formatter.formatMonthPart(DECEMBER_1, DECEMBER_1, locale)
            Log.i(
                "T103",
                "API ${Build.VERSION.SDK_INT} $locale range ${codes(range)} | day ${codes(day)}"
            )

            assertTrue("$locale $range", range.contains("12") && range.contains("30"))
            assertTrue("$locale $range", range.contains(month.getValue(locale.language)))
            assertFalse("$locale $day", day.contains('–'))
            assertEquals(
                "$locale $day",
                noBreak(UzbekLetters.of(icu(DECEMBER_1, DECEMBER_1, locale), locale)),
                day
            )
        }
    }
}
