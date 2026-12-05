package com.migrely.app.subscription.ui.view

import android.app.Application
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onAllNodesWithText
import org.junit.Assert.assertEquals
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

/**
 * Before a purchase the PDF is in the app's language, so the paywall names no PDF language in any app language
 * (BRD D309 (8)); 1.5.0 to 1.6.x had "the PDF is in English" here.
 */
@RunWith(RobolectricTestRunner::class)
@Config(sdk = [35], application = Application::class)
class PaywallNoPdfLanguageLineTest {
    @get:Rule
    val rule = createComposeRule()

    private fun languageLines(words: List<String>): Int {
        rule.setContent { subscriptionScreens.getValue("Paywall")() }
        return words.sumOf {
            rule.onAllNodesWithText(
                it,
                substring = true,
                useUnmergedTree = true
            ).fetchSemanticsNodes().size
        }
    }

    @Test
    @Config(qualifiers = "de")
    fun `In German the paywall says nothing about the PDF's language`() {
        assertEquals(0, languageLines(listOf("Englisch", "Deutsch")))
    }

    @Test
    @Config(qualifiers = "fr")
    fun `In French the paywall says nothing about the PDF's language`() {
        assertEquals(0, languageLines(listOf("anglais", "français")))
    }
}
