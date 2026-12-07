package com.migrely.app.designsystem.format

import java.util.Locale

private const val WORD_JOINER = "\u2060"

// A hyphen right after a digit and right before a letter: the "7-" of Uzbek's "7-dekabr".
private val DAY_NUMBER_HYPHEN = Regex("""(?<=\p{Nd})-(?=\p{L})""")

/**
 * [text] with a WORD JOINER (U+2060) after each hyphen that follows a digit and comes before a letter, when [locale]
 * is Uzbek, so a date such as "7-dekabr" never ends a line on "7-" (BRD D312 (6), EC-L10N-70, change
 * add-uzbek-localization design D4). The joiner is default-ignorable: it is not drawn, and it only forbids the break.
 * Formatters reach it through [dateForScreen].
 *
 * Any other locale's text is returned as it is, so every English, German, Spanish, Portuguese and French date reads
 * byte for byte as before, en-PK's "07-Dec-2026" included; a text already joined is not joined twice.
 */
internal fun keepDayWithMonth(text: String, locale: Locale): String = if (locale.language != UZBEK) {
    text
} else {
    text.replace(DAY_NUMBER_HYPHEN, "-$WORD_JOINER")
}
