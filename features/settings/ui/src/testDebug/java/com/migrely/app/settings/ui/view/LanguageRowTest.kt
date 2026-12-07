package com.migrely.app.settings.ui.view

import android.app.Application
import android.text.Spanned
import android.text.style.LocaleSpan
import androidx.activity.ComponentActivity
import androidx.compose.runtime.remember
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.input.InputMode
import androidx.compose.ui.input.InputModeManager
import androidx.compose.ui.platform.LocalInputModeManager
import androidx.compose.ui.semantics.SemanticsActions
import androidx.compose.ui.test.assertIsFocused
import androidx.compose.ui.test.assertIsNotFocused
import androidx.compose.ui.test.hasClickAction
import androidx.compose.ui.test.hasContentDescription
import androidx.compose.ui.test.junit4.StateRestorationTester
import androidx.compose.ui.test.junit4.createAndroidComposeRule
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performScrollTo
import androidx.compose.ui.test.performSemanticsAction
import com.migrely.app.designsystem.language.LanguagePickFocus
import com.migrely.app.designsystem.language.rememberLanguagePickFocus
import com.migrely.app.designsystem.theme.MigrelyTheme
import com.migrely.app.settings.ui.model.AppLanguageUiModel
import com.migrely.app.settings.ui.model.SettingsUiModel
import com.migrely.app.test.talkback.TalkBackTree
import com.migrely.app.test.talkback.turnOnTalkBack
import com.migrely.app.test.talkback.unmergedNodes
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

private const val LANGUAGE = "Language"

/** Settings › Look › Language (BRD D310, ux 170-language section 1, EC-L10N-48, EC-L10N-52, EC-L10N-59). */
@RunWith(RobolectricTestRunner::class)
@Config(sdk = [35], application = Application::class)
class LanguageRowTest {
    @get:Rule
    val rule = createAndroidComposeRule<ComponentActivity>()

    private var languageOpened = 0
    private var inputMode: InputModeManager? = null

    private fun show(settings: SettingsUiModel) = rule.setContent {
        inputMode = LocalInputModeManager.current
        MigrelyTheme {
            SettingsContents(
                settings = settings,
                actions = PREVIEW_SETTINGS_ACTIONS.copy(onLanguage = { languageOpened++ }),
                messages = {}
            )
        }
    }

    private fun languageRow() = rule.onNode(hasContentDescription(LANGUAGE) and hasClickAction())

    private fun spoken(): Pair<String, List<String>> {
        val row = languageRow().performScrollTo().fetchSemanticsNode()
        val summaryId = rule.onNodeWithText(
            "Deutsch",
            useUnmergedTree = true
        ).fetchSemanticsNode().id
        var words = ""
        var locales = emptyList<String>()
        rule.runOnUiThread {
            val tree = TalkBackTree(rule.activity)
            words = tree.spokenName(rule.unmergedNodes().getValue(row.id))
            val text = tree.node(summaryId)?.text as? Spanned
            locales = text?.let { spanned ->
                spanned.getSpans(0, spanned.length, LocaleSpan::class.java)
                    .map { it.locales[0].toLanguageTag() }
            }.orEmpty()
        }
        return words to locales
    }

    @Test
    fun `Given a pick then the row says its own name, in its own language for TalkBack`() {
        rule.runOnUiThread { rule.activity.turnOnTalkBack() }
        show(PREVIEW_SETTINGS.copy(language = AppLanguageUiModel.German))

        val (words, locales) = spoken()

        assertEquals("Language Deutsch", words)
        assertEquals(listOf("de"), locales)
    }

    @Test
    fun `Given the phone's language then the row says so in the app's language`() {
        show(PREVIEW_SETTINGS.copy(language = AppLanguageUiModel.MatchPhone))

        languageRow().performScrollTo()
        rule.onNodeWithText("Match the phone", useUnmergedTree = true).assertExists()
    }

    /** It sits under Theme, and stays during an attack, when Share and rate goes (EC-L10N-52). */
    @Test
    fun `During an attack then the row is under Theme as usual, and opens the dialog`() {
        show(PREVIEW_SETTINGS.copy(showShareAndRate = false, language = AppLanguageUiModel.Spanish))

        val theme = rule.onNode(hasContentDescription("Theme") and hasClickAction())
            .fetchSemanticsNode().boundsInRoot
        val language = languageRow().fetchSemanticsNode().boundsInRoot
        assertTrue(language.top >= theme.bottom)
        languageRow().performSemanticsAction(SemanticsActions.OnClick)
        assertEquals(1, languageOpened)
    }
}

/** Focus after the recreation a pick causes (ux 170-language section 1). */
@RunWith(RobolectricTestRunner::class)
@Config(sdk = [35], application = Application::class)
class LanguagePickFocusTest {
    @get:Rule
    val rule = createAndroidComposeRule<ComponentActivity>()

    private var inputMode: InputModeManager? = null
    private var focus: LanguagePickFocus? = null

    private fun show(): StateRestorationTester {
        val tester = StateRestorationTester(rule)
        tester.setContent {
            inputMode = LocalInputModeManager.current
            val row = remember { FocusRequester() }
            focus = rememberLanguagePickFocus(ready = true, row = row)
            MigrelyTheme {
                SettingsContents(
                    settings = PREVIEW_SETTINGS,
                    actions = PREVIEW_SETTINGS_ACTIONS,
                    messages = {},
                    languageFocus = row
                )
            }
        }
        rule.runOnIdle { inputMode!!.requestInputMode(InputMode.Keyboard) }
        return tester
    }

    private fun languageRow() = rule.onNode(hasContentDescription(LANGUAGE) and hasClickAction())

    @Test
    fun `Given a pick when Settings is recreated then focus is on the Language row`() {
        val tester = show()

        rule.runOnIdle { focus!!.onPicked() }
        languageRow().assertIsNotFocused()
        tester.emulateSavedInstanceStateRestore()
        rule.runOnIdle { inputMode!!.requestInputMode(InputMode.Keyboard) }
        rule.waitForIdle()

        languageRow().assertIsFocused()
    }

    @Test
    fun `Given a pick that was not applied then a later recreation leaves focus alone`() {
        val tester = show()

        rule.runOnIdle {
            focus!!.onPicked()
            focus!!.onNotApplied()
        }
        tester.emulateSavedInstanceStateRestore()
        rule.waitForIdle()

        languageRow().assertIsNotFocused()
    }

    @Test
    fun `Given no pick then a recreation, as a rotation, leaves focus alone`() {
        val tester = show()

        tester.emulateSavedInstanceStateRestore()
        rule.waitForIdle()

        languageRow().assertIsNotFocused()
    }
}
