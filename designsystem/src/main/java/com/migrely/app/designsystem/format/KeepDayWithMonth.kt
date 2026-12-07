package com.migrely.app.designsystem.format

private const val WORD_JOINER = "⁠"

// A hyphen right after a digit and right before a letter: the "7-" of Uzbek's "7-dekabr".
private val DAY_NUMBER_HYPHEN = Regex("""(?<=\p{Nd})-(?=\p{L})""")

/**
 * [text] with a WORD JOINER (U+2060) after each hyphen that follows a digit and comes before a letter, so a date such
 * as Uzbek's "7-dekabr" never ends a line on "7-" (BRD D312 (6), EC-L10N-70, change add-uzbek-localization design D4).
 * The joiner is default-ignorable: it is not drawn, and it only forbids the break. Every formatter whose output can
 * hold a day number and a month name passes it through here.
 *
 * A text with no such hyphen is returned as it is, so every English, German, Spanish, Portuguese and French date
 * reads byte for byte as before; a text already joined is not joined twice.
 */
fun keepDayWithMonth(text: String): String = text.replace(DAY_NUMBER_HYPHEN, "-$WORD_JOINER")
