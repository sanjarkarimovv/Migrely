package com.migrely.app.designsystem.format

import android.app.Application
import java.time.LocalDate
import java.util.Locale
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

private val NOVEMBER_20: LocalDate = LocalDate.of(2026, 11, 20)
private val TODAY: LocalDate = LocalDate.of(2026, 11, 10)

/**
 * A day as the locale writes it (BRD EC-TIM-05, design D5). SDK 35: Robolectric's Android 16 sandbox needs a JDK
 * internals export.
 */
@RunWith(RobolectricTestRunner::class)
@Config(sdk = [35], application = Application::class)
class MigrelyDateFormatTest {
    @Test
    fun `Given en-US when a day this year is shown then the weekday, month and day`() {
        assertEquals("Fri, Nov 20", MigrelyDateFormat.short(NOVEMBER_20, TODAY, Locale.US))
    }

    @Test
    fun `Given en-GB when a day this year is shown then in that region's order`() {
        // The day before the month; the punctuation follows the phone's own locale data.
        val shown = MigrelyDateFormat.short(NOVEMBER_20, TODAY, Locale.UK)
        assertTrue(shown, shown.startsWith("Fri") && shown.endsWith("20 Nov"))
    }

    @Test
    fun `Given a day in another year when shown then with its year`() {
        assertEquals(
            "Fri, Jan 8, 2027",
            MigrelyDateFormat.short(LocalDate.of(2027, 1, 8), TODAY, Locale.US)
        )
    }

    @Test
    fun `When a day is spoken then in full, with the year`() {
        assertEquals("Friday, November 20, 2026", MigrelyDateFormat.spoken(NOVEMBER_20, Locale.US))
    }

    @Test
    fun `Given a day this year when shown as month and day then no weekday`() {
        assertEquals(
            "Aug 20",
            MigrelyDateFormat.monthDay(LocalDate.of(2026, 8, 20), TODAY, Locale.US)
        )
    }

    @Test
    fun `Given a day in another year when shown as month and day then with its year`() {
        assertEquals(
            "Aug 20, 2025",
            MigrelyDateFormat.monthDay(LocalDate.of(2025, 8, 20), TODAY, Locale.US)
        )
    }

    /** Uzbek writes "7-dek"; its day number never ends a line on the hyphen (BRD D312 (6), EC-L10N-70). */
    @Test
    fun `Given Uzbek then each form keeps the day number with its month`() {
        val uzbek = Locale.forLanguageTag("uz-UZ")
        val december7 = LocalDate.of(2026, 12, 7)
        val forms = listOf(
            MigrelyDateFormat.short(december7, TODAY, uzbek),
            MigrelyDateFormat.spoken(december7, uzbek),
            MigrelyDateFormat.monthDay(december7, TODAY, uzbek)
        )

        forms.forEach { assertTrue(it, "7-\u2060dek" in it) }
        // Monday: Android writes "Dush" and "dushanba", the new alphabet "Du\u015F" (D312 (4)).
        assertTrue(forms[0], forms[0].startsWith("Du\u015F"))
        assertTrue(forms[1], forms[1].lowercase(uzbek).startsWith("du\u015Fanba"))
    }
}
