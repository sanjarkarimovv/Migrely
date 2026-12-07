package com.migrely.app.designsystem.format

import android.text.format.DateFormat
import androidx.test.ext.junit.runners.AndroidJUnit4
import java.time.DayOfWeek
import java.time.LocalDate
import java.time.format.DateTimeFormatter
import java.util.Locale
import org.junit.Assert.assertEquals
import org.junit.Test
import org.junit.runner.RunWith

private val UZBEK: Locale = Locale.forLanguageTag("uz-UZ")
private val OLD_LETTERS = Regex("""[sScC][hH]|[ʻ‘']""")

// Monday 2026-12-07 to Sunday 2026-12-13.
private val WEEK: List<LocalDate> = (0L until 7L).map { LocalDate.of(2026, 12, 7).plusDays(it) }

/**
 * The phone's own Uzbek dates, as the app's formatters ask for them, come out in the new letters (BRD D312 (4)):
 * Android's pattern, java.time's names from the phone's ICU, then [dateForScreen].
 */
@RunWith(AndroidJUnit4::class)
class UzbekLettersDeviceTest {
    private fun shown(date: LocalDate, skeleton: String): String = dateForScreen(
        DateTimeFormatter.ofPattern(DateFormat.getBestDateTimePattern(UZBEK, skeleton), UZBEK)
            .format(date),
        UZBEK
    )

    @Test
    fun givenEveryWeekdayInEachFormThenNoOldLetterIsLeft() {
        val skeletons = listOf("EEEE", "EEE", "EEEEdMMMM", "EEEdMMM", "EEEMMMdy", "EEEEMMMMdy")
        val old = WEEK.flatMap { day -> skeletons.map { shown(day, it) } }
            .filter(OLD_LETTERS::containsMatchIn)

        assertEquals(emptyList<String>(), old)
    }

    @Test
    fun givenTheFullWeekdaysThenTheyReadInTheNewAlphabet() {
        assertEquals(
            listOf(
                "duşanba",
                "seşanba",
                "çorşanba",
                "payşanba",
                "juma",
                "şanba",
                "yakşanba"
            ),
            WEEK.map { shown(it, "EEEE").lowercase(UZBEK) }
        )
    }

    @Test
    fun givenEveryMonthThenItIsAsTheDeviceWritesIt() {
        val months = (1..12).map { LocalDate.of(2026, it, 1) }
        val pattern = DateFormat.getBestDateTimePattern(UZBEK, "MMMMy")
        val device = months.map { DateTimeFormatter.ofPattern(pattern, UZBEK).format(it) }

        assertEquals(device, months.map { shown(it, "MMMMy") })
    }

    @Test
    fun givenTheCalendarHeadThenTheInitialsAreInTheNewAlphabet() {
        assertEquals(
            listOf("D", "S", "Ç", "P", "J", "Ş", "Y"),
            DayOfWeek.entries.map { UzbekLetters.initial(it, UZBEK) }
        )
    }
}
