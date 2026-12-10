package com.migrely.app.locale

import java.util.Locale

/**
 * The script of the app's text, for a language written in more than one (BRD D312 (2), change add-uzbek-localization
 * design D1). Android matches `values-uz` only to a locale whose script, given or likely, is the folder's own, Latin:
 * uz-Cyrl-UZ and uz-AF get no Uzbek words. The app's language rule asks the same question, so a phone never reads
 * English words with Uzbek dates, or Uzbek words with Cyrillic or Arabic ones.
 */
internal object LanguageScript {
    /** The script the app's text of a language is written in, for each language written in more than one. */
    private val WRITTEN = mapOf("uz" to "Latn")

    /**
     * CLDR's likely script of a language with no script, and of a language in a region where it differs, as ICU's
     * `addLikelySubtags` gives them (`LanguageScriptIcuTest` compares every region).
     */
    private val LIKELY = mapOf("uz" to "Latn", "uz-AF" to "Arab", "uz-CN" to "Cyrl")

    /** Whether the app's text in [locale]'s language is in [locale]'s script; true for a language with one script. */
    fun isWritten(locale: Locale): Boolean =
        WRITTEN[locale.language]?.let { it == scriptOf(locale) } ?: true

    /**
     * [locale] with its written script made explicit when its region alone would give another, so Uzbek picked on a
     * phone in Afghanistan formats as uz-Latn-AF, never with Arabic month names, and still matches `values-uz`.
     */
    fun pinned(locale: Locale): Locale {
        val written = WRITTEN[locale.language]
        return if (written == null || scriptOf(locale) == written) {
            locale
        } else {
            Locale.Builder().setLocale(locale).setScript(written).build()
        }
    }

    /**
     * [locale] with its likely script made explicit, for a language written in more than one: a per-app "uz-AF" from
     * adb or Android's App language page is Arabic Uzbek, which Android's resources skip, so Settings must not show it
     * as Özbekça over English screens (PR 2 review). Any other locale is returned as it is.
     */
    fun withLikelyScript(locale: Locale): Locale =
        if (locale.language in WRITTEN && locale.script.isEmpty()) {
            Locale.Builder().setLocale(locale).setScript(scriptOf(locale)).build()
        } else {
            locale
        }

    /** The script given in [locale], else its likely one; empty for a language the table does not know. */
    fun scriptOf(locale: Locale): String = locale.script.ifEmpty {
        LIKELY["${locale.language}-${locale.country}"] ?: LIKELY[locale.language].orEmpty()
    }
}
