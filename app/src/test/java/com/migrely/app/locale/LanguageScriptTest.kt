package com.migrely.app.locale

import java.util.Locale
import org.junit.Assert.assertEquals
import org.junit.Test

/**
 * A per-app tag of a language written in more than one script is read with its likely script (change
 * add-uzbek-localization D1, PR 2 review), so Settings never shows Özbekça over screens Android's resources left English.
 */
class LanguageScriptTest {
    @Test
    fun `Uzbek with no script gets its likely one, a given script and other languages are kept`() {
        mapOf(
            "uz" to "uz-Latn",
            "uz-UZ" to "uz-Latn-UZ",
            "uz-AF" to "uz-Arab-AF",
            "uz-CN" to "uz-Cyrl-CN",
            "uz-Cyrl-UZ" to "uz-Cyrl-UZ",
            "uz-Latn-AF" to "uz-Latn-AF",
            "es-ES" to "es-ES",
            "ru" to "ru"
        ).forEach { (tag, expected) ->
            assertEquals(
                tag,
                expected,
                LanguageScript.withLikelyScript(Locale.forLanguageTag(tag)).toLanguageTag()
            )
        }
    }
}
