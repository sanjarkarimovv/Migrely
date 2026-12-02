package com.migrely.app.subscription.ui.view

import android.content.res.Configuration
import android.os.LocaleList
import androidx.activity.ComponentActivity
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.semantics.SemanticsNode
import androidx.compose.ui.test.assertCountEquals
import androidx.compose.ui.test.junit4.createAndroidComposeRule
import androidx.compose.ui.test.onAllNodesWithText
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.onRoot
import com.migrely.app.designsystem.theme.MigrelyTheme
import com.migrely.app.subscription.ui.mapper.PdfLanguageNoteShownResolver
import com.migrely.app.subscription.ui.model.PaywallContextUiModel
import com.migrely.app.subscription.ui.model.PaywallViewStateUiModel
import com.migrely.app.subscription.ui.model.PremiumStatusUiModel
import com.migrely.app.test.talkback.TalkBackTree
import com.migrely.app.test.talkback.mergedNodes
import com.migrely.app.test.talkback.mergedWords
import com.migrely.app.test.talkback.turnOnTalkBack
import java.util.Locale
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config
import org.robolectric.annotation.GraphicsMode

private const val GERMAN_NOTE = "Der PDF-Bericht für deine Arztpraxis ist auf Englisch."
private const val ENGLISH_NOTE = "The PDF report for your doctor is in English."
private const val ENGLISH_LEAD = "Premium adds the doctor report and Insights."

/**
 * The paywall says the PDF is in English, under the lead text and before the plans, whenever the app's language is
 * not English (BRD D304 (11), EC-L10N-39, change add-es-pt-fr-localization design D4). The app's language is the one
 * `:app` resolves from the phone's list (design D2), never the configuration's first locale.
 */
@RunWith(RobolectricTestRunner::class)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
@Config(sdk = [35], qualifiers = "w400dp-h1600dp")
class PaywallPdfLanguageNoteTest {
    @get:Rule
    val rule = createAndroidComposeRule<ComponentActivity>()

    private var context by mutableStateOf(PaywallContextUiModel.Onboarding)
    private var viewState by mutableStateOf<PaywallViewStateUiModel>(
        PaywallViewStateUiModel.Ready(PREVIEW_OFFERS)
    )
    private var unlocked by mutableStateOf<PremiumStatusUiModel?>(null)

    private fun show(appLocale: Locale, phoneLocales: LocaleList? = null) {
        val pdfLanguageNoted = PdfLanguageNoteShownResolver { appLocale }.resolve()
        rule.setContent {
            val configuration = phoneLocales?.let { locales ->
                Configuration(LocalConfiguration.current).apply { setLocales(locales) }
            } ?: LocalConfiguration.current
            CompositionLocalProvider(LocalConfiguration provides configuration) {
                MigrelyTheme {
                    PaywallContents(
                        context = context,
                        pdfLanguageNoted = pdfLanguageNoted,
                        viewState = viewState,
                        chosen = null,
                        unlocked = unlocked,
                        actions = PaywallActions({}, {}, {}, {}, {}, {}, {}),
                        messages = {}
                    )
                }
            }
        }
    }

    @Test
    @Config(qualifiers = "+de-rDE")
    fun `Given German then every entry says the PDF is in English`() {
        show(Locale.GERMANY)

        PaywallContextUiModel.entries.forEach { entry ->
            rule.runOnIdle { context = entry }
            rule.onAllNodesWithText(GERMAN_NOTE).assertCountEquals(1)
        }
    }

    @Test
    @Config(qualifiers = "+de-rDE")
    fun `Given German then the line stays while loading, unavailable or unreachable`() {
        show(Locale.GERMANY)

        listOf(
            PaywallViewStateUiModel.Loading,
            PaywallViewStateUiModel.Unavailable,
            PaywallViewStateUiModel.Unreachable,
            PaywallViewStateUiModel.Ready(PREVIEW_OFFERS)
        ).forEach { state ->
            rule.runOnIdle { viewState = state }
            rule.onAllNodesWithText(GERMAN_NOTE).assertCountEquals(1)
        }
    }

    @Test
    @Config(qualifiers = "+de-rDE")
    fun `Given German when Premium is unlocked then the success has no line`() {
        show(Locale.GERMANY)

        rule.runOnIdle { unlocked = PremiumStatusUiModel.Lifetime(subscriptionRenewsToo = false) }

        rule.onAllNodesWithText(GERMAN_NOTE).assertCountEquals(0)
    }

    @Test
    @Config(qualifiers = "+en-rUS")
    fun `Given English then no line about the PDF's language`() {
        context = PaywallContextUiModel.Settings
        show(Locale.US)

        rule.onNodeWithText(ENGLISH_LEAD).assertExists()
        rule.onAllNodesWithText(ENGLISH_NOTE).assertCountEquals(0)
    }

    /**
     * Russian, then English (United States): Android shows the English text and `:app` resolves en-RU, while the
     * configuration's first locale is Russian. A check on that first locale would show the line here.
     */
    @Test
    @Config(qualifiers = "+en-rUS")
    fun `Given Russian then English then no line, although the first locale is not English`() {
        context = PaywallContextUiModel.Settings
        show(
            appLocale = Locale.forLanguageTag("en-RU"),
            phoneLocales = LocaleList.forLanguageTags("ru-RU,en-US")
        )

        rule.onNodeWithText(ENGLISH_LEAD).assertExists()
        rule.onAllNodesWithText(ENGLISH_NOTE).assertCountEquals(0)
    }

    @Test
    @Config(qualifiers = "+de-rDE")
    fun `Given German then TalkBack reads the line before the first plan card`() {
        rule.runOnUiThread { rule.activity.turnOnTalkBack() }
        show(Locale.GERMANY)
        rule.waitForIdle()
        val nodes = rule.mergedNodes()
        val reading = mutableListOf<Int>()
        fun visit(node: SemanticsNode) {
            reading += node.id
            node.children.forEach(::visit)
        }
        visit(rule.onRoot().fetchSemanticsNode())
        var stops: List<String> = emptyList()
        rule.runOnUiThread {
            stops = TalkBackTree(rule.activity).order(reading)
                .mapNotNull { id -> nodes[id]?.mergedWords() }
        }

        val note = stops.indexOfFirst { GERMAN_NOTE in it }
        val firstCard = stops.indexOfFirst { PREVIEW_OFFERS.products.first().price in it }
        assertTrue("the line is a stop: $stops", note >= 0)
        assertTrue("a plan card is a stop: $stops", firstCard >= 0)
        assertTrue("the line comes before the first plan card: $stops", note < firstCard)
    }
}
