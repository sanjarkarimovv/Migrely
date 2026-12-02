package com.migrely.app.subscription.ui.mapper

import java.util.Locale

/**
 * Whether the paywall says the PDF report is in English (BRD D304 (11), EC-L10N-39, change add-es-pt-fr-localization
 * design D4): only when the app's language is not English. [appLocale] is that language as `:app` resolves it from the
 * phone's list (design D2), never the configuration's first locale: on a phone listing Russian, then English, the app is
 * English while that first locale is Russian.
 */
class PdfLanguageNoteShownResolver(private val appLocale: () -> Locale) {
    fun resolve(): Boolean = appLocale().language != Locale.ENGLISH.language
}
