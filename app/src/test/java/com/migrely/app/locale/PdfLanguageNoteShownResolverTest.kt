package com.migrely.app.locale

import java.util.Locale
import org.junit.Assert.assertEquals
import org.junit.Test
import org.junit.runner.RunWith
import org.junit.runners.Parameterized

/**
 * The paywall and the report screen name the PDF's language only in an app whose language is not English (BRD D195,
 * D304 (11), design D4). The input is the app's language as [FormattingLocaleResolver] gives it: a phone listing
 * Russian, then English, gives en-RU (its row in [FormattingLocaleResolverTest]).
 */
@RunWith(Parameterized::class)
class PdfLanguageNoteShownResolverTest(private val appLocale: String, private val shown: Boolean) {
    companion object {
        @JvmStatic
        @Parameterized.Parameters(name = "app in {0}: line shown {1}")
        fun parameters() = listOf(
            arrayOf<Any>("en-US", false),
            arrayOf<Any>("en-RU", false),
            arrayOf<Any>("en", false),
            arrayOf<Any>("de-DE", true),
            arrayOf<Any>("de-AT", true),
            arrayOf<Any>("es-MX", true),
            arrayOf<Any>("pt-BR", true),
            arrayOf<Any>("fr-CA", true)
        )
    }

    @Test
    fun `When resolving then the line shows only outside English`() {
        val classUnderTest = PdfLanguageNoteShownResolver { Locale.forLanguageTag(appLocale) }

        assertEquals(shown, classUnderTest.resolve())
    }
}
