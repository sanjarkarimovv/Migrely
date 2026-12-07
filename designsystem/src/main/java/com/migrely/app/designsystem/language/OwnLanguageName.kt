package com.migrely.app.designsystem.language

import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.intl.LocaleList
import androidx.compose.ui.text.withStyle

/**
 * Migrely's six languages, each by its own name, never translated, in the order of those names, as Android's own
 * language list sorts them, so it never changes with the app's language (BRD D309, D310, ux 170-language section 1).
 * [tag] is the language the name is written in.
 */
enum class OwnLanguageName(val tag: String, val ownName: String) {
    German("de", "Deutsch"),
    English("en", "English"),
    Spanish("es", "Español"),
    French("fr", "Français"),
    Uzbek("uz", "\u00D6zbek\u00E7a"),
    Portuguese("pt-BR", "Português (Brasil)");

    /**
     * The name marked as written in its own language, so TalkBack says it with that language's voice: Android gets a
     * `LocaleSpan` over it (EC-L10N-59).
     */
    fun annotated(): AnnotatedString = buildAnnotatedString {
        withStyle(SpanStyle(localeList = LocaleList(tag))) { append(ownName) }
    }
}
