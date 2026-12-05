package com.migrely.app.history.ui.view

import androidx.activity.ComponentActivity
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.test.junit4.createAndroidComposeRule
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performScrollTo
import com.migrely.app.designsystem.theme.MigrelyTheme
import com.migrely.app.history.ui.model.HistoryMonthUiModel
import com.migrely.app.history.ui.model.HistoryViewStateUiModel
import org.junit.Assert.assertEquals
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner

private fun month(chronic: Boolean): HistoryMonthUiModel =
    previewMonth().let { it.copy(stats = it.stats.copy(chronic = chronic)) }

/** The "15 or more migraine days" notice keeps the safety-card moment when it shows (BRD D188, D306, EC-REV-21). */
@RunWith(RobolectricTestRunner::class)
class ChronicNoticeMarkTest {
    @get:Rule
    val rule = createAndroidComposeRule<ComponentActivity>()

    private var marks = 0
    private var shown by mutableStateOf(month(chronic = true))
    private var selectedEpochDay by mutableStateOf<Long?>(null)

    private fun showHistory() = rule.setContent {
        MigrelyTheme {
            HistoryContents(
                viewState = HistoryViewStateUiModel.Ready(shown, null),
                selectedEpochDay = selectedEpochDay,
                mappers = previewMappers,
                actions = previewActions.copy(onChronicNoticeShown = { marks++ }),
                messages = {},
                overuseIndicator = {}
            )
        }
    }

    @Test
    fun `Given 15 or more migraine days when the notice shows then the moment is kept once`() {
        showHistory()

        rule.onNodeWithText("15 or more migraine days", substring = true).performScrollTo()
        rule.waitForIdle()
        assertEquals(1, marks)
    }

    @Test
    fun `Given fewer than 15 migraine days then no notice and no mark`() {
        shown = month(chronic = false)

        showHistory()

        rule.waitForIdle()
        rule.onNodeWithText("15 or more migraine days", substring = true).assertDoesNotExist()
        assertEquals(0, marks)
    }

    @Test
    fun `Given the notice shows when the screen changes around it then no second mark`() {
        showHistory()
        rule.waitForIdle()

        selectedEpochDay = shown.days.first().epochDay
        rule.waitForIdle()

        assertEquals(1, marks)
    }

    @Test
    fun `Given a month without the notice when one with it is shown then the moment is kept`() {
        shown = month(chronic = false)
        showHistory()
        rule.waitForIdle()

        shown = month(chronic = true).copy(month = 9)
        rule.waitForIdle()

        assertEquals(1, marks)
    }
}
