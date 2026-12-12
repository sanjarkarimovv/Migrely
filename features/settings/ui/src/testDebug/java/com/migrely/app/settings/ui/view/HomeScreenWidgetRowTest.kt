package com.migrely.app.settings.ui.view

import android.app.Application
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.SemanticsActions
import androidx.compose.ui.semantics.SemanticsProperties
import androidx.compose.ui.test.SemanticsMatcher
import androidx.compose.ui.test.assert
import androidx.compose.ui.test.hasText
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollTo
import com.migrely.app.designsystem.theme.MigrelyTheme
import com.migrely.app.settings.ui.model.SettingsUiModel
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

private const val WIDGET = "Home screen widget"
private const val SUMMARY = "Add “Migraine started” to your home screen"

/** The row that adds the "Migraine started" widget (BRD D316, EC-WID-21, EC-WID-22, ux W10 to W12). */
@RunWith(RobolectricTestRunner::class)
@Config(sdk = [35], application = Application::class)
class HomeScreenWidgetRowTest {
    @get:Rule
    val rule = createComposeRule()

    private var settings by mutableStateOf<SettingsUiModel?>(null)
    private var requests = 0
    private var shares = 0
    private var now = 10_000L

    private fun show() = rule.setContent {
        MigrelyTheme {
            SettingsContents(
                settings = settings,
                actions = PREVIEW_SETTINGS_ACTIONS.copy(
                    onHomeScreenWidget = { requests++ },
                    onShare = { shares++ }
                ),
                messages = {},
                openingGuard = OpeningGuard(300L) { now }
            )
        }
    }

    private fun row(title: String) = rule.onNodeWithText(title, substring = true)

    @Test
    fun `The row is one button node with its title and summary, and no click label`() {
        settings = PREVIEW_SETTINGS
        show()

        val node = row(WIDGET).performScrollTo()
            .assert(hasText(SUMMARY))
            .assert(SemanticsMatcher.expectValue(SemanticsProperties.Role, Role.Button))
            .fetchSemanticsNode()
        assertEquals(WIDGET, node.config[SemanticsProperties.Text].first().text)
        assertNull(node.config[SemanticsActions.OnClick].label)
    }

    @Test
    fun `The row is the last of Your diary, after Your data`() {
        settings = PREVIEW_SETTINGS
        show()

        fun top(text: String) = row(text).fetchSemanticsNode().positionInRoot.y
        assertTrue(top("Your data") < top(WIDGET))
        assertTrue(top(WIDGET) < top("Look"))
    }

    @Test
    fun `While loading, during an attack, or where pinning is unsupported, no row`() {
        show()
        row(WIDGET).assertDoesNotExist()

        settings = PREVIEW_SETTINGS.copy(showWidgetRow = false)
        rule.waitForIdle()
        row(WIDGET).assertDoesNotExist()
        row("Your data").assertExists()
    }

    @Test
    fun `When an attack starts the row leaves, and comes back when it ends`() {
        settings = PREVIEW_SETTINGS
        show()
        row(WIDGET).assertExists()

        settings = PREVIEW_SETTINGS.copy(showShareAndRate = false, showWidgetRow = false)
        rule.waitForIdle()
        row(WIDGET).assertDoesNotExist()

        settings = PREVIEW_SETTINGS
        rule.waitForIdle()
        row(WIDGET).assertExists()
    }

    @Test
    fun `A quick double tap asks for one launcher dialog`() {
        settings = PREVIEW_SETTINGS
        show()

        row(WIDGET).performScrollTo().performClick()
        now += 100
        row(WIDGET).performClick()

        assertEquals(1, requests)
    }

    /** One guard for the three rows: the widget dialog and a share sheet never open from one double tap. */
    @Test
    fun `A tap on Share right after the widget row opens nothing more`() {
        settings = PREVIEW_SETTINGS
        show()

        row(WIDGET).performScrollTo().performClick()
        now += 100
        row("Share Migrely").performScrollTo().performClick()

        assertEquals(1, requests)
        assertEquals(0, shares)
    }

    @Test
    fun `Taps further apart than the double-tap timeout each ask`() {
        settings = PREVIEW_SETTINGS
        show()

        row(WIDGET).performScrollTo().performClick()
        now += 400
        row(WIDGET).performClick()

        assertEquals(2, requests)
    }
}
