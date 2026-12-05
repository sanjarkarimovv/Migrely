package com.migrely.app.attack.ui.view

import androidx.compose.ui.test.assertIsOn
import androidx.compose.ui.test.isToggleable
import androidx.compose.ui.test.junit4.StateRestorationTester
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollTo
import androidx.navigation.NavController
import androidx.test.core.app.ApplicationProvider
import com.migrely.app.attack.presentation.model.AddPastAttackViewState
import com.migrely.app.attack.presentation.model.PastAttackDraftPresentationModel
import com.migrely.app.attack.presentation.viewmodel.AddPastAttackViewModel
import com.migrely.app.attack.ui.di.AddPastAttackDependencies
import com.migrely.app.attack.ui.mapper.AttackMessageBehaviourUiMapper
import com.migrely.app.attack.ui.mapper.PastAttackDraftUiMapper
import com.migrely.app.attack.ui.model.PastAttackDraftUiModel
import com.migrely.app.attack.ui.notification.AddPastAttackEventPresenter
import com.migrely.app.designsystem.theme.MigrelyTheme
import java.time.Instant
import java.time.LocalDate
import java.time.ZoneId
import kotlinx.coroutines.flow.emptyFlow
import kotlinx.coroutines.flow.flowOf
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.mockito.kotlin.any
import org.mockito.kotlin.doReturn
import org.mockito.kotlin.mock
import org.mockito.kotlin.times
import org.mockito.kotlin.verify
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

private const val ZONE = "Asia/Tashkent"
private const val NOW = 1_792_756_800_000L
private val YESTERDAY: LocalDate = LocalDate.of(2026, 10, 22)

/**
 * "All day" and its date live in the saved draft (BRD D308, EC-ATK-34): a rotation or a process restore keeps them,
 * and a double tap on "Add migraine" sends one all-day add (EC-ATK-17).
 */
@RunWith(RobolectricTestRunner::class)
@Config(sdk = [35], qualifiers = "w411dp-h891dp")
class AddPastAllDayRestoreTest {
    @get:Rule
    val rule = createComposeRule()

    private val viewModel: AddPastAttackViewModel = mock {
        on { viewState } doReturn flowOf(
            AddPastAttackViewState.Ready(
                PastAttackDraftPresentationModel(
                    Instant.ofEpochMilli(NOW - 7_200_000L),
                    Instant.ofEpochMilli(NOW),
                    ZoneId.of(ZONE),
                    YESTERDAY
                )
            )
        )
        on { notification } doReturn emptyFlow()
        on { navigationEvent } doReturn emptyFlow()
    }
    private val draftMapper: PastAttackDraftUiMapper = mock {
        on { toUi(any()) } doReturn PastAttackDraftUiModel(NOW - 7_200_000L, NOW, ZONE, YESTERDAY)
    }
    private val dependencies = AddPastAttackDependencies(
        addPastAttackViewModel = viewModel,
        pastAttackDraftUiMapper = draftMapper,
        attackTimeUiFormatter = previewTimeFormatter,
        addPastAttackEventPresenter = AddPastAttackEventPresenter(),
        attackMessageBehaviourUiMapper = AttackMessageBehaviourUiMapper(),
        addPastAttackNavigationMapper = mock(),
        addPastAttackNotificationMapper = mock()
    )
    private val dateRow = "Change the date, now " + previewTimeFormatter.formatDate(YESTERDAY)

    @Test
    fun `All day and its date survive a restore, and a double tap adds once`() {
        val restoration = StateRestorationTester(rule)
        val navController = NavController(ApplicationProvider.getApplicationContext())
        restoration.setContent {
            MigrelyTheme { dependencies.AddPastAttack(navController, day = null) }
        }
        rule.onNode(isToggleable()).performClick()
        rule.onNodeWithContentDescription(dateRow).assertExists()

        restoration.emulateSavedInstanceStateRestore()

        rule.onNode(isToggleable()).assertIsOn()
        rule.onNodeWithContentDescription(dateRow).assertExists()
        val add = rule.onNodeWithText("Add migraine").performScrollTo()
        add.performClick()
        add.performClick()
        rule.waitForIdle()
        verify(viewModel, times(1)).onAddAllDayAction(YESTERDAY)
    }
}
