package com.migrely.app.locale

import android.app.Application
import android.icu.util.ULocale
import java.util.Locale
import org.junit.Assert.assertEquals
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

/**
 * [LanguageScript]'s fixed table of likely scripts is ICU's, on the oldest and the newest Android the tests run (BRD
 * D312 (2), change add-uzbek-localization design D1): Uzbek with no script, alone and in every region, gets the script
 * `ULocale.addLikelySubtags` gives it, so the app's language rule skips Uzbek exactly where Android's resources do.
 */
@RunWith(RobolectricTestRunner::class)
@Config(sdk = [26, 35], application = Application::class)
class LanguageScriptIcuTest {
    @Test
    fun `Uzbek with no script gets ICU's likely script in every region`() {
        val regions = listOf("") + Locale.getISOCountries()
        val differing = regions.mapNotNull { region ->
            val icu = ULocale.addLikelySubtags(ULocale(UZBEK, region)).script
            val table = LanguageScript.scriptOf(Locale(UZBEK, region))
            "uz-$region: ICU $icu, table $table".takeIf { icu != table }
        }

        assertEquals(emptyList<String>(), differing)
    }

    @Test
    fun `A script given in the locale is kept`() {
        listOf("uz-Cyrl-UZ", "uz-Arab-AF", "uz-Latn-AF").forEach { tag ->
            val locale = Locale.forLanguageTag(tag)
            assertEquals(tag, ULocale.forLocale(locale).script, LanguageScript.scriptOf(locale))
        }
    }

    private companion object {
        const val UZBEK = "uz"
    }
}
