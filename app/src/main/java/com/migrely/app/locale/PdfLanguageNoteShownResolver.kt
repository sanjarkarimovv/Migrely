package com.migrely.app.locale

import java.util.Locale

/**
 * Whether a screen says the PDF report is in English (BRD D195, D304 (11), EC-L10N-09, EC-L10N-39, change
 * add-es-pt-fr-localization design D4): only when the app's language is not English. The one rule for the paywall and
 * the report screen, so the two never disagree on this disclosure. [appLocale] is the app's language as
 * [FormattingLocaleResolver] gives it from the phone's list (design D2): a phone listing Russian, then English, is
 * English (en-RU).
 */
class PdfLanguageNoteShownResolver(private val appLocale: () -> Locale) {
    fun resolve(): Boolean = appLocale().language != Locale.ENGLISH.language
}
