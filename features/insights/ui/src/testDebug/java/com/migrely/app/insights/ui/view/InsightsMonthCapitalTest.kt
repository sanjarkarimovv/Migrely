package com.migrely.app.insights.ui.view

import android.content.res.Configuration
import android.os.LocaleList
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.semantics.SemanticsProperties
import androidx.compose.ui.test.assertCountEquals
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onAllNodesWithContentDescription
import com.migrely.app.designsystem.theme.MigrelyTheme
import com.migrely.app.insights.ui.model.InsightsMonthUiModel
import org.junit.Assert.assertEquals
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

private val DECEMBER = InsightsMonthUiModel(
    year = 2026,
    month = 12,
    migraineDays = 3,
    migraines = 2,
    medicationDays = 1,
    bedRestMigraines = 0,
    fraction = 0.5f
)

/**
 * The month that opens a bar of the last 12 months starts upper case in the app's language (BRD D304 (5), EC-L10N-34,
 * change add-es-pt-fr-localization design D3, spec "A month title in French"); English and German read as before.
 * The bar reads as one description that starts with its label, so the description shows what the label shows.
 */
@RunWith(RobolectricTestRunner::class)
@Config(sdk = [35])
class InsightsMonthCapitalTest {
    @get:Rule
    val rule = createComposeRule()

    private fun monthBarDescription(languageTag: String): String {
        rule.setContent {
            val configuration = Configuration(LocalConfiguration.current).apply {
                setLocales(LocaleList.forLanguageTags(languageTag))
            }
            CompositionLocalProvider(LocalConfiguration provides configuration) {
                MigrelyTheme { TrendsSection(listOf(DECEMBER)) }
            }
        }
        val bars = rule.onAllNodesWithContentDescription("2026", substring = true)
        bars.assertCountEquals(1)
        return bars[0].fetchSemanticsNode().config[SemanticsProperties.ContentDescription].single()
    }

    @Test
    fun `Given Spanish then the month bar starts upper case`() {
        assertEquals("Diciembre", monthBarDescription("es-MX").substringBefore(' '))
    }

    @Test
    fun `Given French then the month bar starts upper case, its accent kept`() {
        assertEquals("Décembre", monthBarDescription("fr-FR").substringBefore(' '))
    }

    @Test
    fun `Given German then the month bar reads as before`() {
        assertEquals("Dezember", monthBarDescription("de-DE").substringBefore(' '))
    }

    @Test
    fun `Given English then the month bar reads as before`() {
        assertEquals("December", monthBarDescription("en-US").substringBefore(' '))
    }
}
