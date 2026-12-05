package com.migrely.app.attack.ui.view

import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performScrollTo
import androidx.navigation.NavController
import androidx.test.core.app.ApplicationProvider
import com.migrely.app.attack.ui.model.AllDaySwitchUiModel
import com.migrely.app.attack.ui.model.AttackDetailsEventUiModel
import com.migrely.app.attack.ui.model.AttackRangeUiModel
import com.migrely.app.attack.ui.model.TimeErrorReasonUiModel
import com.migrely.app.attack.ui.model.TimeErrorUiModel
import com.migrely.app.attack.ui.model.TimeFieldUiModel
import com.migrely.app.attack.ui.notification.AttackDetailsEventPresenter
import com.migrely.app.designsystem.theme.MigrelyTheme
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

private const val MERGE = "Merge them"

/**
 * An all-day overlap offers "Merge them" only when the domain allows it: never for a new date, whose merge would keep
 * the old date and every day in between (change 69 review, lead option (a)).
 */
@RunWith(RobolectricTestRunner::class)
@Config(sdk = [35], qualifiers = "w411dp-h891dp")
class AllDayOverlapMergeTest {
    @get:Rule
    val rule = createComposeRule()

    private val events = AttackDetailsEventPresenter()

    private fun showOverlap(mergeable: Boolean) {
        val navController = NavController(ApplicationProvider.getApplicationContext())
        val offDetails = previewDetails().copy(allDay = AllDaySwitchUiModel.Off)
        rule.setContent {
            MigrelyTheme {
                attackDetailsTestDependencies(events, offDetails).AttackDetails(
                    attackId = "a",
                    announceMerge = false,
                    navController = navController
                )
            }
        }
        rule.waitForIdle()
        events.show(
            AttackDetailsEventUiModel.TimeRejected(
                TimeErrorUiModel(
                    TimeFieldUiModel.AllDay,
                    TimeErrorReasonUiModel.Overlaps(
                        listOf(AttackRangeUiModel(1_792_700_000_000L, 1_792_703_600_000L)),
                        requestedStartEpochMillis = 1_792_670_400_000L,
                        requestedEndEpochMillis = 1_792_756_740_000L,
                        mergeable = mergeable
                    )
                )
            )
        )
        rule.waitForIdle()
    }

    @Test
    fun `Given a new date that overlaps then the attack is named and no merge is offered`() {
        showOverlap(mergeable = false)

        rule.onNodeWithText("This would overlap", substring = true).performScrollTo().assertExists()
        rule.onNodeWithText(MERGE).assertDoesNotExist()
    }

    /** Negative control: turning "All day" on keeps the merge. */
    @Test
    fun `Given turning on overlaps then Merge them is offered`() {
        showOverlap(mergeable = true)

        rule.onNodeWithText(MERGE).performScrollTo().assertExists()
    }
}
