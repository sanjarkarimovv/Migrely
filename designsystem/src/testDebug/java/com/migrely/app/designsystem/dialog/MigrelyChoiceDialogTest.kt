package com.migrely.app.designsystem.dialog

import android.app.Application
import android.text.Spanned
import android.text.style.LocaleSpan
import androidx.activity.ComponentActivity
import androidx.compose.ui.input.InputMode
import androidx.compose.ui.input.InputModeManager
import androidx.compose.ui.input.key.Key
import androidx.compose.ui.platform.LocalInputModeManager
import androidx.compose.ui.semantics.SemanticsActions
import androidx.compose.ui.semantics.SemanticsProperties
import androidx.compose.ui.test.ExperimentalTestApi
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.assertIsNotSelected
import androidx.compose.ui.test.assertIsSelected
import androidx.compose.ui.test.hasText
import androidx.compose.ui.test.isSelectable
import androidx.compose.ui.test.junit4.createAndroidComposeRule
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performKeyInput
import androidx.compose.ui.test.performScrollTo
import androidx.compose.ui.test.performSemanticsAction
import androidx.compose.ui.test.pressKey
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.TextLayoutResult
import com.migrely.app.designsystem.language.OwnLanguageName
import com.migrely.app.designsystem.theme.MigrelyTheme
import com.migrely.app.test.talkback.TalkBackTree
import com.migrely.app.test.talkback.turnOnTalkBack
import com.migrely.app.test.talkback.unmergedNodes
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.RuntimeEnvironment
import org.robolectric.annotation.Config
import org.robolectric.annotation.GraphicsMode

private const val MATCH_PHONE = "Match the phone"
private const val UZBEK = "\u00D6zbek\u00E7a"

/**
 * The one choice dialog of Theme, Language and PDF language (ux 170-language section 1, BRD D310, EC-L10N-59,
 * EC-L10N-60): the languages by their own names in a fixed order, each spoken in its own language, the current one
 * selected, one pick per dialog, and every choice reachable at 200% font in a short landscape window.
 */
@RunWith(RobolectricTestRunner::class)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
@Config(sdk = [35], application = Application::class)
class MigrelyChoiceDialogTest {
    @get:Rule
    val rule = createAndroidComposeRule<ComponentActivity>()

    private val picks = mutableListOf<OwnLanguageName?>()
    private var dismissed = 0

    private var inputMode: InputModeManager? = null

    private fun show(chosen: OwnLanguageName? = OwnLanguageName.English) {
        rule.setContent {
            MigrelyTheme {
                MigrelyChoiceDialog(
                    title = "Language",
                    choices = listOf(null) + OwnLanguageName.entries,
                    chosen = chosen,
                    label = {
                        inputMode = LocalInputModeManager.current
                        it?.annotated() ?: AnnotatedString(MATCH_PHONE)
                    },
                    cancelLabel = "Cancel",
                    onChoose = { picks += it },
                    onDismiss = { dismissed++ }
                )
            }
        }
    }

    private fun row(text: String) = rule.onNode(hasText(text) and isSelectable())

    @Test
    fun `When shown then the phone's first, then the languages by own name, current selected`() {
        show()

        val shown = rule.onAllNodes(isSelectable()).fetchSemanticsNodes().map { node ->
            node.config[SemanticsProperties.Text].joinToString { it.text }
        }
        assertEquals(
            listOf(
                MATCH_PHONE,
                "Deutsch",
                "English",
                "Español",
                "Français",
                UZBEK,
                "Português (Brasil)"
            ),
            shown
        )
        row("English").assertIsSelected()
        listOf(MATCH_PHONE, "Deutsch", "Español", "Français", UZBEK, "Português (Brasil)").forEach {
            row(it).assertIsNotSelected()
        }
    }

    @Test
    fun `When the phone's is current then it is the one selected`() {
        show(chosen = null)

        row(MATCH_PHONE).assertIsSelected()
        row("English").assertIsNotSelected()
    }

    /**
     * TalkBack reads the LocaleSpan and says the name with that language's voice (EC-L10N-59). The row merges its
     * children, so Android gives the name, and its span, on the row's Text child, which TalkBack reads with the row.
     */
    @Test
    fun `Given TalkBack then each name carries its own language, and the phone's none`() {
        rule.runOnUiThread { rule.activity.turnOnTalkBack() }
        show()
        val expected = mapOf(
            "Deutsch" to "de",
            "English" to "en",
            "Español" to "es",
            "Français" to "fr",
            UZBEK to "uz",
            "Português (Brasil)" to "pt-BR",
            MATCH_PHONE to null
        )

        expected.forEach { (name, tag) ->
            // Six languages and the phone's fill more than the dialog shows; a row off screen has no view node.
            val rowNode = row(name).performScrollTo().fetchSemanticsNode()
            val textId = rule.onNodeWithText(name, useUnmergedTree = true).fetchSemanticsNode().id
            var text: CharSequence? = null
            var spoken = ""
            var state: String? = null
            val unmergedRow = rule.unmergedNodes().getValue(rowNode.id)
            rule.runOnUiThread {
                val tree = TalkBackTree.ofLatestDialog()
                text = tree.node(textId)?.text
                spoken = tree.spokenName(unmergedRow)
                state = tree.node(rowNode.id)?.stateDescription?.toString()
            }
            val locales = (text as? Spanned)?.let { spanned ->
                spanned.getSpans(0, spanned.length, LocaleSpan::class.java)
                    .map { it.locales[0].toLanguageTag() }
            }.orEmpty()
            assertEquals(name, listOfNotNull(tag), locales)
            assertTrue("$name: $spoken", spoken.endsWith(name))
            assertEquals(name, if (name == "English") "Selected" else "Not selected", state)
        }
    }

    @Test
    fun `When a choice is picked twice quickly, then another, then one pick`() {
        show()

        row("Español").performSemanticsAction(SemanticsActions.OnClick)
        row("Español").performSemanticsAction(SemanticsActions.OnClick)
        row("Deutsch").performSemanticsAction(SemanticsActions.OnClick)

        assertEquals(listOf(OwnLanguageName.Spanish), picks)
        assertEquals(0, dismissed)
    }

    @Test
    fun `When Cancel then nothing is picked`() {
        show()

        rule.onNodeWithText("Cancel").performSemanticsAction(SemanticsActions.OnClick)

        assertEquals(emptyList<OwnLanguageName?>(), picks)
        assertEquals(1, dismissed)
    }

    @OptIn(ExperimentalTestApi::class)
    @Test
    fun `Given keyboard focus on a choice when Enter then it is picked`() {
        show()
        rule.runOnIdle { inputMode!!.requestInputMode(InputMode.Keyboard) }

        row("Français").performSemanticsAction(SemanticsActions.RequestFocus)
        row("Français").performKeyInput { pressKey(Key.Enter) }

        assertEquals(listOf(OwnLanguageName.French), picks)
    }

    /** The area of a dialog on the API 36 emulator in landscape (ScrollingDialogContentTest), at the largest font. */
    @Test
    @Config(qualifiers = "w640dp-h326dp-land-xxhdpi")
    fun `Given 200 percent font in landscape then each choice scrolls into view, Cancel stays`() {
        RuntimeEnvironment.setFontScale(2f)
        show()

        listOf("Português (Brasil)", MATCH_PHONE).forEach { name ->
            row(name).performScrollTo().assertIsDisplayed()
            rule.onNodeWithText("Cancel").assertIsDisplayed()
            rule.onNodeWithText("Language").assertIsDisplayed()
        }
        // No name is cut: each wraps within its row rather than overflowing it.
        listOf(
            MATCH_PHONE,
            "Deutsch",
            "English",
            "Español",
            "Français",
            UZBEK,
            "Português (Brasil)"
        ).forEach { name ->
            val layouts = mutableListOf<TextLayoutResult>()
            rule.onNodeWithText(name, useUnmergedTree = true)
                .performSemanticsAction(SemanticsActions.GetTextLayoutResult) { it(layouts) }
            assertTrue(name, layouts.isNotEmpty() && layouts.none { it.hasVisualOverflow })
        }
    }
}
