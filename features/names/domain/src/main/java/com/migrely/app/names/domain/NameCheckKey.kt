package com.migrely.app.names.domain

import java.text.Normalizer
import java.util.Locale

/** Which spellings of one name count as the same name in the duplicate check (BRD D312 (17) (b), EC-L10N-91). */
enum class NameRules {
    /** Every language: composed (NFC), lower case, and every apostrophe sign as one. */
    Plain,

    /**
     * The app in Uzbek, also: the new letters and the 1995 ones as one (ö = oʻ, ğ = gʻ, ş = sh, ç = ch), Turkish İ
     * and ı as i, and apostrophes dropped, so "Özbek", "Oʻzbek", "O'zbek" and "Ozbek" are one name.
     */
    Uzbek
}

// ʻ ‘ ’ ʼ ' ` ´: every apostrophe a keyboard or a paste can give.
private val APOSTROPHE_SIGNS = Regex("[ʻ‘’ʼ'`´]")
private const val APOSTROPHE = "'"
private val UZBEK_LETTERS = mapOf(
    "ö" to "o'",
    "ğ" to "g'",
    "ş" to "sh",
    "ç" to "ch"
)
private val DOTTED_OR_DOTLESS_I = Regex("[İı]")

/**
 * The key two names are compared by when they are not equal as typed (design D11): never stored and never shown, so a
 * name is kept exactly as the user typed it, its stored `name_key` is unchanged and nothing is migrated. German
 * "schön" and "schon" stay two names, because only [NameRules.Uzbek] folds letters.
 */
object NameCheckKey {
    fun of(name: String, rules: NameRules): String {
        val plain = Normalizer.normalize(name.trim(), Normalizer.Form.NFC)
            .replace(APOSTROPHE_SIGNS, APOSTROPHE)
        return when (rules) {
            NameRules.Plain -> plain.lowercase(Locale.ROOT)
            NameRules.Uzbek -> {
                val lower = plain.replace(DOTTED_OR_DOTLESS_I, "i").lowercase(Locale.ROOT)
                UZBEK_LETTERS.entries
                    .fold(lower) { text, (new, old) -> text.replace(new, old) }
                    .replace(APOSTROPHE, "")
            }
        }
    }
}
