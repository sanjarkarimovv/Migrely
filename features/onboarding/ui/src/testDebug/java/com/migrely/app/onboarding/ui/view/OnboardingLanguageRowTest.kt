package com.migrely.app.onboarding.ui.view

import android.app.Application
import android.text.Spanned
import android.text.style.LocaleSpan
import androidx.activity.ComponentActivity
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.ui.input.InputMode
import androidx.compose.ui.input.InputModeManager
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalInputModeManager
import androidx.compose.ui.semantics.SemanticsActions
import androidx.compose.ui.semantics.getOrNull
import androidx.compose.ui.test.assertIsFocused
import androidx.compose.ui.test.assertIsNotFocused
import androidx.compose.ui.test.assertIsSelected
import androidx.compose.ui.test.hasClickAction
import androidx.compose.ui.test.hasContentDescription
import androidx.compose.ui.test.hasText
import androidx.compose.ui.test.junit4.StateRestorationTester
import androidx.compose.ui.test.junit4.createAndroidComposeRule
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollTo
import androidx.compose.ui.test.performSemanticsAction
import androidx.compose.ui.text.TextLayoutResult
import androidx.compose.ui.unit.Density
import androidx.navigation.compose.rememberNavController
import com.migrely.app.architecture.domain.UseCaseExecutor
import com.migrely.app.architecture.ui.navigation.mapper.NavigationEventDestinationMapper
import com.migrely.app.architecture.ui.navigation.model.UiDestination
import com.migrely.app.coroutine.CoroutineContextProvider
import com.migrely.app.designsystem.theme.MigrelyTheme
import com.migrely.app.onboarding.domain.model.AppLanguageDomainModel
import com.migrely.app.onboarding.domain.model.AttackFrequencyDomainModel
import com.migrely.app.onboarding.domain.model.OnboardingGoalDomainModel
import com.migrely.app.onboarding.domain.model.OnboardingLanguageDomainModel
import com.migrely.app.onboarding.domain.model.OnboardingWriteResultDomainModel
import com.migrely.app.onboarding.domain.repository.FinishOnboardingRepository
import com.migrely.app.onboarding.domain.repository.GetAppLanguageRepository
import com.migrely.app.onboarding.domain.repository.SetAppLanguageRepository
import com.migrely.app.onboarding.domain.repository.SetAttackFrequencyRepository
import com.migrely.app.onboarding.domain.repository.SetGoalRepository
import com.migrely.app.onboarding.domain.repository.SetPeriodTrackingRepository
import com.migrely.app.onboarding.domain.usecase.FinishOnboardingUseCase
import com.migrely.app.onboarding.domain.usecase.GetAppLanguageUseCase
import com.migrely.app.onboarding.domain.usecase.SaveAppLanguageUseCase
import com.migrely.app.onboarding.domain.usecase.SaveAttackFrequencyUseCase
import com.migrely.app.onboarding.domain.usecase.SaveGoalUseCase
import com.migrely.app.onboarding.domain.usecase.SavePeriodTrackingUseCase
import com.migrely.app.onboarding.presentation.mapper.AppLanguageDomainMapper
import com.migrely.app.onboarding.presentation.mapper.AppLanguagePresentationMapper
import com.migrely.app.onboarding.presentation.mapper.AttackFrequencyDomainMapper
import com.migrely.app.onboarding.presentation.mapper.OnboardingGoalDomainMapper
import com.migrely.app.onboarding.presentation.mapper.OnboardingLanguagePresentationMapper
import com.migrely.app.onboarding.presentation.navigation.OnboardingPresentationNavigationEvent
import com.migrely.app.onboarding.presentation.viewmodel.OnboardingViewModel
import com.migrely.app.onboarding.ui.di.OnboardingDependencies
import com.migrely.app.onboarding.ui.mapper.AppLanguageUiMapper
import com.migrely.app.onboarding.ui.mapper.AppLanguageUiToPresentationMapper
import com.migrely.app.onboarding.ui.mapper.OnboardingEventPresenter
import com.migrely.app.onboarding.ui.mapper.OnboardingNotificationUiMapper
import com.migrely.app.onboarding.ui.mapper.OnboardingViewStateUiMapper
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
private const val WAIT_MILLIS = 5_000L
private const val LARGEST_FONT = 2f

/** Past the guard that keeps a double tap from answering the next step (BRD EC-UX-18). */
private const val PAST_TAP_GUARD_MILLIS = 1_000L

/**
 * Step 1's Language row (BRD EC-L10N-65, EC-L10N-79, ux 180-uzbek U6), with the real view model over a fake language
 * store, as `:app` wires it.
 */
@RunWith(RobolectricTestRunner::class)
@Config(sdk = [35], application = Application::class, qualifiers = "w360dp-h640dp")
class OnboardingLanguageRowTest {
    @get:Rule
    val rule = createAndroidComposeRule<ComponentActivity>()

    private val store = FakeStore()
    private var dependencies = dependencies(store)
    private var inputMode: InputModeManager? = null

    private fun show(fontScale: Float = 1f): StateRestorationTester {
        val tester = StateRestorationTester(rule)
        tester.setContent {
            inputMode = LocalInputModeManager.current
            val density = LocalDensity.current
            CompositionLocalProvider(LocalDensity provides Density(density.density, fontScale)) {
                MigrelyTheme {
                    dependencies.Onboarding(rememberNavController(), reminderOffer = {})
                }
            }
        }
        waitForValue(store.shownName())
        pastTapGuard()
        return tester
    }

    private fun pastTapGuard() {
        rule.mainClock.advanceTimeBy(PAST_TAP_GUARD_MILLIS)
        rule.waitForIdle()
    }

    private fun waitForValue(name: String) = rule.waitUntil(WAIT_MILLIS) {
        rule.onAllNodes(hasText(name), useUnmergedTree = true)
            .fetchSemanticsNodes().isNotEmpty()
    }

    private fun languageRow() = rule.onNode(hasContentDescription(LANGUAGE) and hasClickAction())

    private fun keyboard() = rule.runOnIdle { inputMode!!.requestInputMode(InputMode.Keyboard) }

    /** A phone in Russian before any pick: English is shown and named, by its own name, in English for TalkBack. */
    @Test
    fun `Step 1 starts with the row, which says the language shown in its own language`() {
        rule.runOnUiThread { rule.activity.turnOnTalkBack() }
        show()

        val row = languageRow().fetchSemanticsNode()
        val skip = rule.onNode(hasContentDescription("Skip this step")).fetchSemanticsNode()
        val title = rule.onNodeWithText("What brings you to Migrely?").fetchSemanticsNode()
        assertTrue(row.boundsInRoot.top >= skip.boundsInRoot.bottom)
        assertTrue(title.boundsInRoot.top >= row.boundsInRoot.bottom)
        val valueId = rule.onNodeWithText("English", useUnmergedTree = true).fetchSemanticsNode().id
        var words = ""
        var locales = emptyList<String>()
        rule.runOnUiThread {
            val tree = TalkBackTree(rule.activity)
            words = tree.spokenName(rule.unmergedNodes().getValue(row.id))
            locales = (tree.node(valueId)?.text as? Spanned)?.let { text ->
                text.getSpans(0, text.length, LocaleSpan::class.java).map {
                    it.locales[0].toLanguageTag()
                }
            }.orEmpty()
        }
        assertEquals("Language English", words)
        assertEquals(listOf("en"), locales)
    }

    @Test
    fun `Steps 2 to 4 have no row`() {
        show()

        repeat(3) {
            rule.onNode(hasContentDescription("Skip this step")).performClick()
            pastTapGuard()
            assertTrue(
                rule.onAllNodes(hasContentDescription(LANGUAGE)).fetchSemanticsNodes().isEmpty()
            )
        }
    }

    /** The stored choice is selected while the row names the language shown; both are true (ux U6 6.2). */
    @Test
    fun `Cancel changes nothing and focus stays on the row`() {
        show()
        keyboard()
        rule.runOnIdle { languageRow().performSemanticsAction(SemanticsActions.RequestFocus) }
        languageRow().performClick()

        rule.onNode(hasText("Match the phone") and hasClickAction()).assertIsSelected()
        rule.onNodeWithText("Cancel").performClick()
        rule.waitForIdle()

        assertTrue(rule.onAllNodes(hasText("Match the phone")).fetchSemanticsNodes().isEmpty())
        assertEquals(emptyList<AppLanguageDomainModel>(), store.writes)
        languageRow().assertIsFocused()
    }

    @Test
    fun `A pick is kept, and focus is on the row once step 1 comes back in it`() {
        val tester = show()

        languageRow().performClick()
        rule.onNode(hasText("Deutsch") and hasClickAction()).performClick()
        // A node query lets the main thread run between checks, so the save can answer.
        rule.waitUntil(WAIT_MILLIS) {
            rule.onAllNodes(hasText("Match the phone")).fetchSemanticsNodes().isEmpty() &&
                store.writes.isNotEmpty()
        }
        keyboard()
        languageRow().assertIsNotFocused()
        // As Android rebuilds the activity in the new language.
        dependencies = dependencies(store)
        tester.emulateSavedInstanceStateRestore()
        keyboard()
        waitForValue("Deutsch")

        assertEquals(listOf(AppLanguageDomainModel.German), store.writes)
        rule.waitForIdle()
        languageRow().assertIsFocused()
    }

    /** The language stays; the onboarding message says so, and a later rotation leaves focus alone (ux U6 6.3). */
    @Test
    fun `A pick that is not kept is reported and moves nothing`() {
        store.failWrites = true
        val tester = show()

        languageRow().performClick()
        rule.onNode(hasText("Deutsch") and hasClickAction()).performClick()
        rule.waitUntil(WAIT_MILLIS) {
            rule.onAllNodes(hasText("Couldn't save that answer. Migrely works without it."))
                .fetchSemanticsNodes().isNotEmpty()
        }
        tester.emulateSavedInstanceStateRestore()
        keyboard()
        waitForValue("English")
        rule.waitForIdle()

        languageRow().assertIsNotFocused()
    }

    /** A new process restores the screen's state, not the view model: the row still reads the language. */
    @Test
    fun `After process death step 1 shows the language picked`() {
        val tester = show()
        store.chosen = AppLanguageDomainModel.Uzbek
        store.shown = AppLanguageDomainModel.Uzbek

        dependencies = dependencies(store)
        tester.emulateSavedInstanceStateRestore()

        waitForValue("Özbekça")
        rule.onNodeWithText("What brings you to Migrely?").assertExists()
    }

    /** At 200% on a 360 dp phone the longest names keep one line (ux U6 6.3). */
    @Test
    fun `At 200 percent the row and the dialog's longest names keep one line`() {
        store.shown = AppLanguageDomainModel.Uzbek
        show(fontScale = LARGEST_FONT)

        assertEquals(1, lines("Özbekça"))
        languageRow().performScrollTo().performClick()
        listOf("Özbekça", "Português (Brasil)", "Match the phone").forEach { name ->
            assertEquals(name, 1, lines(name, inDialog = true))
        }
    }

    private fun lines(text: String, inDialog: Boolean = false): Int {
        val nodes = rule.onAllNodes(hasText(text), useUnmergedTree = true).fetchSemanticsNodes()
        val node = if (inDialog) nodes.last() else nodes.first()
        val layouts = mutableListOf<TextLayoutResult>()
        node.config.getOrNull(SemanticsActions.GetTextLayoutResult)?.action?.invoke(layouts)
        check(layouts.isNotEmpty()) { "$text has no text layout: ${node.config}" }
        return layouts.single().lineCount
    }
}

/** The language store and the other answers, as the repositories see them. */
private class FakeStore :
    GetAppLanguageRepository,
    SetAppLanguageRepository,
    SetGoalRepository,
    SetAttackFrequencyRepository,
    SetPeriodTrackingRepository,
    FinishOnboardingRepository {
    @Volatile var chosen = AppLanguageDomainModel.MatchPhone

    @Volatile var shown = AppLanguageDomainModel.English

    @Volatile var failWrites = false
    val writes: MutableList<AppLanguageDomainModel> = java.util.Collections.synchronizedList(
        mutableListOf()
    )

    fun shownName() = when (shown) {
        AppLanguageDomainModel.Uzbek -> "Özbekça"
        AppLanguageDomainModel.German -> "Deutsch"
        else -> "English"
    }

    override fun appLanguage() = OnboardingLanguageDomainModel(chosen = chosen, shown = shown)

    override fun setAppLanguage(
        language: AppLanguageDomainModel
    ): OnboardingWriteResultDomainModel {
        if (failWrites) return OnboardingWriteResultDomainModel.Failed
        // Kept before it is counted, so a test that waits for the count reads the new language.
        chosen = language
        shown = language
        writes += language
        return OnboardingWriteResultDomainModel.Done
    }

    override fun setGoal(goal: OnboardingGoalDomainModel) = OnboardingWriteResultDomainModel.Done

    override fun setAttackFrequency(frequency: AttackFrequencyDomainModel) =
        OnboardingWriteResultDomainModel.Done

    override fun setPeriodTracking(on: Boolean) = OnboardingWriteResultDomainModel.Done

    override fun finishOnboarding() = OnboardingWriteResultDomainModel.Done
}

private fun dependencies(store: FakeStore): OnboardingDependencies {
    val contexts = CoroutineContextProvider.Default
    val presenter = OnboardingEventPresenter()
    return OnboardingDependencies(
        onboardingViewModel = OnboardingViewModel(
            SaveGoalUseCase(store, contexts),
            SaveAttackFrequencyUseCase(store, contexts),
            SavePeriodTrackingUseCase(store, contexts),
            FinishOnboardingUseCase(store, contexts),
            GetAppLanguageUseCase(store, contexts),
            SaveAppLanguageUseCase(store, contexts),
            OnboardingGoalDomainMapper(),
            AttackFrequencyDomainMapper(),
            AppLanguageDomainMapper(),
            OnboardingLanguagePresentationMapper(AppLanguagePresentationMapper()),
            UseCaseExecutor()
        ),
        onboardingEventPresenter = presenter,
        onboardingViewStateUiMapper = OnboardingViewStateUiMapper(AppLanguageUiMapper()),
        appLanguageUiToPresentationMapper = AppLanguageUiToPresentationMapper(),
        navigationMapper = NoDestinations,
        notificationMapper = OnboardingNotificationUiMapper(presenter)
    )
}

private object NoDestinations :
    NavigationEventDestinationMapper<OnboardingPresentationNavigationEvent>(
        OnboardingPresentationNavigationEvent::class
    ) {
    override fun mapTypedEvent(navigationEvent: OnboardingPresentationNavigationEvent) =
        UiDestination { }
}
