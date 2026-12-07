package com.migrely.app.designsystem.format

import java.time.DayOfWeek
import java.time.format.TextStyle
import java.util.Locale

private const val UZBEK = "uz"

// The 1995 alphabet's digraphs and apostrophe letters, as Android's date data still writes them: sh, ch, and o or g
// followed by ʻ (U+02BB), ‘ (U+2018) or ' (U+0027).
private val OLD_LETTERS = Regex("""[SsCc][Hh]|[OoGg][ʻ‘']""")

private val NEW_LETTERS = mapOf(
    'S' to "Ş",
    's' to "ş",
    'C' to "Ç",
    'c' to "ç",
    'O' to "Ö",
    'o' to "ö",
    'G' to "Ğ",
    'g' to "ğ"
)

/**
 * Uzbek in the alphabet of Law OʻRQ-1184 (BRD D312 (4)): Ş ş, Ç ç, Ö ö and Ğ ğ, each one precomposed letter. Android's
 * date data (ICU, CLDR) still writes the 1995 alphabet, "payshanba", "Chor", so every date or weekday Android formats
 * for an Uzbek screen or PDF passes through [of]. Month names hold none of the old letters and stay as they are.
 */
object UzbekLetters {
    /**
     * [text] with sh, ch, oʻ and gʻ (with ʻ, ‘ or ') written as Ş, Ç, Ö and Ğ, keeping the first letter's case, when
     * [locale] is Uzbek; any other locale's text is returned as it is. Applying it twice changes nothing more.
     */
    fun of(text: String, locale: Locale): String =
        if (locale.language != UZBEK) {
            text
        } else {
            text.replace(OLD_LETTERS) { match -> NEW_LETTERS.getValue(match.value.first()) }
        }

    /**
     * A weekday's one-letter initial for a calendar's head. In Uzbek it is the first letter of the new spelling of its
     * full name, so Wednesday ("Çorşanba") reads Ç and Saturday ("Şanba") Ş, where Android's own initials say C and S.
     */
    fun initial(day: DayOfWeek, locale: Locale): String =
        if (locale.language != UZBEK) {
            day.getDisplayName(TextStyle.NARROW, locale)
        } else {
            of(day.getDisplayName(TextStyle.FULL_STANDALONE, locale), locale).take(1).uppercase(locale)
        }
}

/**
 * A date or time Android formatted, as a screen shows it: in Uzbek's new letters ([UzbekLetters]) and with its day
 * number kept with its month ([keepDayWithMonth]). Every formatter whose output can hold a weekday, a day number or a
 * month name passes through it.
 */
fun dateForScreen(text: String, locale: Locale): String = keepDayWithMonth(UzbekLetters.of(text, locale))
