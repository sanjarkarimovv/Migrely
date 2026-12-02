package com.migrely.app.designsystem.format

import androidx.compose.runtime.Composable
import androidx.compose.ui.platform.LocalConfiguration
import java.util.Locale

/**
 * [text] with its first letter upper case by [locale]'s rule, the rest left alone (BRD D304 (5), EC-L10N-34, change
 * add-es-pt-fr-localization design D3). Spanish, Portuguese and French write month and weekday names in lower case,
 * so a date that starts a line, a title, a heading or a button would start in lower case ("miércoles, 2 de
 * diciembre"). Only such a line goes through it: a date placed inside a sentence keeps its language's case.
 *
 * A text whose first character is upper case already, or not a letter, as a digit, is returned as it is, so every
 * English and German date reads byte for byte as before.
 */
fun capitalizeStart(text: String, locale: Locale): String = text.replaceFirstChar { first ->
    if (first.isLowerCase()) first.titlecase(locale) else first.toString()
}

/**
 * [capitalizeStart] by the activity's language: the formatting locale `:app` sets on the activity's configuration
 * (BRD D117, D195), for a line composed on screen.
 */
@Composable
fun capitalizedStart(text: String): String =
    capitalizeStart(text, LocalConfiguration.current.locales[0])
