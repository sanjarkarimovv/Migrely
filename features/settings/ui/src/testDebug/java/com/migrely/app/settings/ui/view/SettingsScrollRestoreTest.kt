package com.migrely.app.settings.ui.view

import android.app.Application
import androidx.activity.ComponentActivity
import androidx.compose.runtime.mutableStateOf
import androidx.compose.ui.test.getBoundsInRoot
import androidx.compose.ui.test.hasClickAction
import androidx.compose.ui.test.hasContentDescription
import androidx.compose.ui.test.junit4.StateRestorationTester
import androidx.compose.ui.test.junit4.createAndroidComposeRule
import androidx.compose.ui.test.performScrollTo
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.migrely.app.designsystem.theme.MigrelyTheme
import com.migrely.app.settings.ui.model.SettingsUiModel
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

/**
 * After a language pick or a rotation the activity is recreated and Settings starts again from Loading; the page comes
 * back where it was once the settings are read (ux 170-language section 1, D310).
 */
@RunWith(RobolectricTestRunner::class)
@Config(sdk = [35], application = Application::class)
class SettingsScrollRestoreTest {
    @get:Rule
    val rule = createAndroidComposeRule<ComponentActivity>()

    private val settings = mutableStateOf<SettingsUiModel?>(PREVIEW_SETTINGS)

    private fun row(name: String) = rule.onNode(hasContentDescription(name) and hasClickAction())

    private fun top(name: String): Dp = row(name).getBoundsInRoot().top

    @Test
    fun `Given a scrolled page when recreated from Loading then the page comes back where it was`() {
        val tester = StateRestorationTester(rule)
        tester.setContent {
            MigrelyTheme {
                SettingsContents(
                    settings = settings.value,
                    actions = PREVIEW_SETTINGS_ACTIONS,
                    messages = {}
                )
            }
        }
        row(LAST_LINK_ROW).performScrollTo()
        val scrolled = top(LAST_LINK_ROW)
        // Rows outside the visible part have no bounds (D193), so a row seen low on the page proves the scroll.
        assertTrue("the row must be on screen: $scrolled", scrolled > 0.dp)

        settings.value = null
        tester.emulateSavedInstanceStateRestore()
        rule.waitForIdle()
        settings.value = PREVIEW_SETTINGS
        rule.waitForIdle()

        assertEquals(scrolled, top(LAST_LINK_ROW))
    }

    private companion object {
        const val LAST_LINK_ROW = "Open-source licences"
    }
}
