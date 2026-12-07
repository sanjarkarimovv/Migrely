package com.migrely.app.report.ui.view

import android.app.Application
import android.text.Spanned
import android.text.style.LocaleSpan
import androidx.activity.ComponentActivity
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.input.InputMode
import androidx.compose.ui.input.InputModeManager
import androidx.compose.ui.input.key.Key
import androidx.compose.ui.platform.LocalInputModeManager
import androidx.compose.ui.semantics.SemanticsActions
import androidx.compose.ui.semantics.SemanticsProperties
import androidx.compose.ui.test.ExperimentalTestApi
import androidx.compose.ui.test.assertIsFocused
import androidx.compose.ui.test.assertIsNotEnabled
import androidx.compose.ui.test.assertIsSelected
import androidx.compose.ui.test.hasClickAction
import androidx.compose.ui.test.hasContentDescription
import androidx.compose.ui.test.hasText
import androidx.compose.ui.test.isSelectable
import androidx.compose.ui.test.junit4.createAndroidComposeRule
import androidx.compose.ui.test.onAllNodesWithText
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performKeyInput
import androidx.compose.ui.test.performScrollTo
import androidx.compose.ui.test.performSemanticsAction
import androidx.compose.ui.test.pressKey
import com.migrely.app.designsystem.theme.MigrelyTheme
import com.migrely.app.report.ui.model.ReportLanguageUiModel
import com.migrely.app.report.ui.model.ReportOptionsUiModel
import com.migrely.app.report.ui.model.ReportPeriodUiModel
import com.migrely.app.report.ui.model.ReportViewStateUiModel
import com.migrely.app.test.talkback.TalkBackTree
import com.migrely.app.test.talkback.turnOnTalkBack
import com.migrely.app.test.talkback.unmergedNodes
import org.junit.Assert.assertEquals
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

private const val PDF_LANGUAGE = "PDF language"
private const val TYPED_NOTE =
    "Anything you typed yourself, such as notes, your own symptoms and triggers and " +
        "medication names, stays as you wrote it."

/** The PDF language on the report screen (BRD D309 (1), EC-REP-22, ux 170-language section 2). */
@RunWith(RobolectricTestRunner::class)
@Config(sdk = [35], application = Application::class)
class ReportLanguageRowTest {
    @get:Rule
    val rule = createAndroidComposeRule<ComponentActivity>()

    private val opened = mutableListOf<ReportLanguageUiModel>()
    private val created = mutableListOf<ReportLanguageUiModel>()

    private fun options(
        language: ReportLanguageUiModel,
        app: ReportLanguageUiModel = ReportLanguageUiModel.English
    ) = ReportOptionsUiModel(
        20_660,
        20_751,
        anythingLogged = true,
        language = language,
        appLanguage = app
    )

    private var viewState: ReportViewStateUiModel by mutableStateOf(ReportViewStateUiModel.Loading)

    private fun show(initial: ReportViewStateUiModel) {
        viewState = initial
        setContent()
    }

    private var inputMode: InputModeManager? = null

    private fun setContent() = rule.setContent {
        inputMode = LocalInputModeManager.current
        MigrelyTheme {
            ReportContents(
                viewState = viewState,
                period = ReportPeriodUiModel.Default,
                includeNotes = false,
                actions = ReportActions(
                    onBack = {},
                    onPeriod = {},
                    onCustom = {},
                    onNotes = {},
                    onCredit = {},
                    onLanguage = { opened += it },
                    onCreate = { _, language -> created += language }
                ),
                messages = {}
            )
        }
    }

    private fun row() = rule.onNode(hasContentDescription(PDF_LANGUAGE) and hasClickAction())

    @Test
    fun `Given Espanol then TalkBack says it in Spanish, and the row opens the dialog`() {
        rule.runOnUiThread { rule.activity.turnOnTalkBack() }
        show(ReportViewStateUiModel.Ready(options(ReportLanguageUiModel.Spanish)))

        val node = row().performScrollTo().fetchSemanticsNode()
        val valueId = rule.onNodeWithText("Español", useUnmergedTree = true).fetchSemanticsNode().id
        var words = ""
        var locales = emptyList<String>()
        rule.runOnUiThread {
            val tree = TalkBackTree(rule.activity)
            words = tree.spokenName(rule.unmergedNodes().getValue(node.id))
            locales = (tree.node(valueId)?.text as? Spanned)?.let { spanned ->
                spanned.getSpans(0, spanned.length, LocaleSpan::class.java).map {
                    it.locales[0].toLanguageTag()
                }
            }.orEmpty()
        }
        row().performClick()

        assertEquals("PDF language Español", words)
        assertEquals(listOf("es"), locales)
        assertEquals(listOf(ReportLanguageUiModel.Spanish), opened)
    }

    @Test
    fun `Given a PDF language unlike the app's then the typed-text line shows, else not`() {
        show(ReportViewStateUiModel.Ready(options(ReportLanguageUiModel.German)))
        rule.onNodeWithText(TYPED_NOTE).performScrollTo()

        viewState = ReportViewStateUiModel.Ready(options(ReportLanguageUiModel.English))

        assertEquals(0, rule.onAllNodesWithText(TYPED_NOTE).fetchSemanticsNodes().size)
    }

    @Test
    fun `The credit switch quotes the credit line in the PDF language`() {
        show(ReportViewStateUiModel.Ready(options(ReportLanguageUiModel.French)))

        rule.onNodeWithText(
            "One small line on the last page: “Réalisé avec Migrely, une application " +
                "personnelle de journal de " +
                "migraine. Ce n’est pas un dispositif médical. migrely.health”",
            substring = true,
            useUnmergedTree = true
        ).performScrollTo()
    }

    @OptIn(ExperimentalTestApi::class)
    @Test
    fun `Given keyboard focus on the row when Enter then the dialog opens with the language`() {
        show(ReportViewStateUiModel.Ready(options(ReportLanguageUiModel.French)))
        rule.runOnIdle { inputMode!!.requestInputMode(InputMode.Keyboard) }

        row().performScrollTo().performSemanticsAction(SemanticsActions.RequestFocus)
        row().assertIsFocused().performKeyInput { pressKey(Key.Enter) }

        assertEquals(listOf(ReportLanguageUiModel.French), opened)
    }

    @Test
    fun `When creating then the PDF language shown goes with it`() {
        show(ReportViewStateUiModel.Ready(options(ReportLanguageUiModel.Portuguese)))

        rule.onNode(
            hasContentDescription("Create report") and hasClickAction()
        ).performScrollTo().performClick()

        assertEquals(listOf(ReportLanguageUiModel.Portuguese), created)
    }

    @Test
    fun `Given the options cannot be read then the row still shows the PDF language`() {
        show(
            ReportViewStateUiModel.Unavailable(
                true,
                ReportLanguageUiModel.French,
                ReportLanguageUiModel.English
            )
        )

        row().performScrollTo()
        rule.onNodeWithText("Français", useUnmergedTree = true).assertExists()
    }

    @Test
    fun `While a report is made then the row keeps the language, and cannot be changed`() {
        show(ReportViewStateUiModel.Ready(options(ReportLanguageUiModel.German)))
        rule.waitForIdle()

        viewState = ReportViewStateUiModel.Working

        row().performScrollTo().assertIsNotEnabled()
        rule.onNodeWithText("Deutsch", useUnmergedTree = true).assertExists()
    }

    @Test
    fun `The dialog lists the six by own names, the shown one chosen, no Match the phone`() {
        val picked = mutableListOf<ReportLanguageUiModel>()
        rule.setContent {
            MigrelyTheme {
                ReportLanguageDialog(ReportLanguageUiModel.French, onChoose = {
                    picked += it
                }, onDismiss = {})
            }
        }

        val names = listOf(
            "Deutsch",
            "English",
            "Español",
            "Français",
            "\u00D6zbek\u00E7a",
            "Português (Brasil)"
        )
        val shown = rule.onAllNodes(isSelectable()).fetchSemanticsNodes().map { node ->
            node.config[SemanticsProperties.Text].joinToString { it.text }
        }
        assertEquals(names, shown)
        rule.onNode(hasText("Français") and isSelectable()).assertIsSelected()
        assertEquals(0, rule.onAllNodesWithText("Match the phone").fetchSemanticsNodes().size)
        // A dialog's own window takes no injected touch under Robolectric, as in MigrelyChoiceDialogTest.
        rule.onNode(
            hasText("Deutsch") and isSelectable()
        ).performSemanticsAction(SemanticsActions.OnClick)
        assertEquals(listOf(ReportLanguageUiModel.German), picked)
    }
}
