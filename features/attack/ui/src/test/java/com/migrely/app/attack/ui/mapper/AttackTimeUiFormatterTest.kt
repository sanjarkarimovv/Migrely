package com.migrely.app.attack.ui.mapper

import java.time.Instant
import java.time.LocalDate
import java.time.ZoneId
import java.util.Locale
import org.junit.Assert.assertEquals
import org.junit.Test

// 14:05 on Friday 23 October 2026 in Tashkent (UTC+5).
private val START = Instant.parse("2026-10-23T09:05:00Z").toEpochMilli()
private const val DAY = 24 * 3_600_000L

class AttackTimeUiFormatterTest {
    private fun formatter(
        deviceZone: String = "Asia/Tashkent",
        is24Hour: Boolean = true,
        locale: Locale = Locale.UK
    ) = AttackTimeUiFormatter(
        locale = { locale },
        is24HourFormat = { is24Hour },
        deviceZone = { ZoneId.of(deviceZone) },
        bestDateTimePattern = { _, skeleton ->
            when (skeleton) {
                "Hm" -> "HH:mm"
                "hm" -> "h:mm a"
                "EEEdMMM" -> "EEE d MMM"
                "EEEdMMMM" -> "EEE d MMMM"
                else -> "EEEE, d MMMM"
            }
        }
    )

    @Test
    fun `When formatting a date and time then weekday, date and clock`() {
        assertEquals("Fri 23 Oct, 14:05", formatter().formatDateTime(START, "Asia/Tashkent"))
    }

    @Test
    fun `Given the user is in Berlin then shows Tashkent time with its city`() {
        assertEquals(
            "14:05 (Tashkent)",
            formatter(deviceZone = "Europe/Berlin").formatClock(START, "Asia/Tashkent")
        )
    }

    @Test
    fun `Given 12-hour format then uses am and pm`() {
        assertEquals(
            "2:05 pm",
            formatter(is24Hour = false).formatClock(START, "Asia/Tashkent").lowercase(Locale.UK)
        )
    }

    @Test
    fun `Given a time on the attack's first day then only the clock`() {
        assertEquals(
            "15:05",
            formatter().formatWithinAttack(START + 3_600_000L, START, "Asia/Tashkent")
        )
    }

    @Test
    fun `Given a time on a later day then the date too`() {
        assertEquals(
            "Sat 24 Oct, 14:05",
            formatter().formatWithinAttack(START + DAY, START, "Asia/Tashkent")
        )
    }

    @Test
    fun `When formatting the day then the full weekday and date`() {
        assertEquals("Friday, 23 October", formatter().formatDay(START, "Asia/Tashkent"))
    }

    /** French writes weekdays in lower case; the day under the title starts upper case (design D3). */
    @Test
    fun `Given French when formatting the day then it starts upper case`() {
        assertEquals(
            "Vendredi, 23 octobre",
            formatter(locale = Locale.FRANCE).formatDay(START, "Asia/Tashkent")
        )
    }

    /** A date that may sit inside a sentence keeps its language's case. */
    @Test
    fun `Given French when formatting a date and time then its case is kept`() {
        assertEquals(
            "ven. 23 oct., 14:05",
            formatter(locale = Locale.FRANCE).formatDateTime(START, "Asia/Tashkent")
        )
    }

    @Test
    fun `Given an unknown zone then falls back to the device zone`() {
        assertEquals("14:05", formatter().formatClock(START, "Mars/Base"))
    }

    @Test
    fun `When formatting an all-day date then weekday, day and month, with no city`() {
        // The date is the attack's own; a phone in Berlin shows the same words.
        assertEquals(
            "Wed 2 December",
            formatter(deviceZone = "Europe/Berlin").formatDate(LocalDate.parse("2026-12-02"))
        )
    }

    /** Uzbek's "23-oktabr" never ends a line on "23-" (BRD D312 (6), EC-L10N-70): a word joiner follows the hyphen. */
    @Test
    fun `Given Uzbek then every date keeps its day number with its month`() {
        val uzbek = AttackTimeUiFormatter(
            locale = { Locale.forLanguageTag("uz-UZ") },
            is24HourFormat = { true },
            deviceZone = { ZoneId.of("Asia/Tashkent") },
            bestDateTimePattern = { _, skeleton ->
                // Android's own Uzbek patterns (ICU 75).
                when (skeleton) {
                    "Hm" -> "HH:mm"
                    "EEE" -> "EEE"
                    "dMMM" -> "d-MMM"
                    "EEEdMMM" -> "EEE, d-MMM"
                    "EEEdMMMM" -> "EEE, d-MMMM"
                    else -> "EEEE, d-MMMM"
                }
            }
        )

        assertEquals("Juma, 23-\u2060oktabr", uzbek.formatDay(START, "Asia/Tashkent"))
        assertEquals("Jum, 23-\u2060okt, 14:05", uzbek.formatDateTime(START, "Asia/Tashkent"))
        assertEquals("Jum, 23-\u2060oktabr", uzbek.formatDate(LocalDate.of(2026, 10, 23)))
        // Saturday: Android writes "Shan", the new alphabet "\u015Ean" (D312 (4)).
        assertEquals("\u015Ean, 24-\u2060oktabr", uzbek.formatDate(LocalDate.of(2026, 10, 24)))
    }
}
