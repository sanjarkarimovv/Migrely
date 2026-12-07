package com.migrely.app.onboarding.ui.view

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.LiveRegionMode
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.liveRegion
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.LifecycleResumeEffect
import androidx.navigation.NavController
import com.migrely.app.architecture.ui.view.ScreenEnterObserver
import com.migrely.app.designsystem.dialog.MigrelyChoiceDialog
import com.migrely.app.designsystem.input.TapGuard
import com.migrely.app.designsystem.language.LanguageRow
import com.migrely.app.designsystem.language.OwnLanguageName
import com.migrely.app.designsystem.language.rememberLanguagePickFocus
import com.migrely.app.designsystem.layout.MigrelyInsets
import com.migrely.app.designsystem.layout.PageScroll
import com.migrely.app.designsystem.layout.ownWords
import com.migrely.app.designsystem.layout.wordsShownOnly
import com.migrely.app.designsystem.motion.rememberReduceMotion
import com.migrely.app.designsystem.snackbar.MessageLayout
import com.migrely.app.designsystem.snackbar.MigrelySnackbar
import com.migrely.app.designsystem.snackbar.MigrelySnackbarHost
import com.migrely.app.designsystem.snackbar.SnackbarTone
import com.migrely.app.designsystem.snackbar.messageTimeoutMillis
import com.migrely.app.designsystem.snackbar.rememberMessageCountdown
import com.migrely.app.designsystem.theme.MigrelyTheme
import com.migrely.app.onboarding.presentation.model.AttackFrequencyPresentationModel
import com.migrely.app.onboarding.presentation.model.OnboardingGoalPresentationModel
import com.migrely.app.onboarding.presentation.model.OnboardingViewState
import com.migrely.app.onboarding.ui.R
import com.migrely.app.onboarding.ui.di.OnboardingDependencies
import com.migrely.app.onboarding.ui.model.AppLanguageUiModel
import com.migrely.app.onboarding.ui.model.OnboardingLanguageUiModel

private const val STEPS = 4
private const val GOAL = 0
private const val FREQUENCY = 1
private const val PERIOD = 2
private const val REMINDER = 3

/** "Couldn't save that answer" is an error: 8 s, stretched to the accessibility timeout (BRD EC-UX-16; QA #56). */
private const val READING_MILLIS = 8_000L
private const val STEP_GUARD_MILLIS = 800L
private val CONTENT_MAX_WIDTH = 600.dp

/** Callbacks from the onboarding steps. */
data class OnboardingActions(
    val onGoal: (OnboardingGoalPresentationModel) -> Unit,
    val onFrequency: (AttackFrequencyPresentationModel) -> Unit,
    val onPeriodTracking: (Boolean) -> Unit,
    val onSkip: () -> Unit,
    val onRestore: () -> Unit,
    val onLanguage: () -> Unit
)

/**
 * Onboarding (BRD ONB-F1–F3, EC-BAK-05, D77). Each step can be skipped, an answer moves straight on, and Back returns
 * to the previous step. The fourth step hosts the reminders feature's offer through [reminderOffer], which `:app`
 * fills; it calls its `onDone` once the offer is answered. Step 1 starts with the Language row, which picks Migrely's
 * language as Settings does (BRD EC-L10N-79, ux 180-uzbek U6).
 */
@Composable
fun OnboardingDependencies.Onboarding(
    navController: NavController,
    reminderOffer: @Composable (onDone: () -> Unit) -> Unit,
    modifier: Modifier = Modifier
) {
    ScreenEnterObserver { onboardingViewModel.onEnter() }
    // Rebuilt in a language just picked, or after Android's App language page: the row reads the language again.
    LifecycleResumeEffect(onboardingViewModel) {
        onboardingViewModel.onResume()
        onPauseOrDispose { }
    }
    ViewModelObserver(navController)
    val viewState by onboardingViewModel.viewState.collectAsState(OnboardingViewState.Loading)
    val language = onboardingViewStateUiMapper.toUi(viewState)
    var step by rememberSaveable { mutableIntStateOf(GOAL) }
    var choosingLanguage by rememberSaveable { mutableStateOf(false) }
    val languageFocus = remember { FocusRequester() }
    val languagePickFocus = rememberLanguagePickFocus(
        ready = step == GOAL && language != null,
        row = languageFocus
    )
    // When the last failure was posted, so a second one is a new message and is spoken again (BRD D178 (5)).
    var notSavedAt by remember { mutableStateOf<Long?>(null) }
    LaunchedEffect(onboardingEventPresenter) {
        onboardingEventPresenter.notSaved.collect {
            // A language pick that is not kept recreates nothing: focus stays on the row (ux U6 6.3).
            languagePickFocus.onNotApplied()
            notSavedAt = System.currentTimeMillis()
        }
    }
    // Stretched to "Time to take action", paused while focus holds it (BRD EC-UX-16, D182).
    val countdown = rememberMessageCountdown(
        message = notSavedAt,
        timeoutMillis = messageTimeoutMillis(READING_MILLIS),
        undoActionWallMillis = null,
        onExpired = { notSavedAt = null }
    )
    BackHandler(enabled = step > GOAL) { step-- }
    val next: () -> Unit = {
        if (step < REMINDER) step++ else onboardingViewModel.onFinishAction()
    }
    OnboardingContents(
        step = step,
        actions = OnboardingActions(
            onGoal = { goal ->
                onboardingViewModel.onGoalAction(goal)
                next()
            },
            onFrequency = { frequency ->
                onboardingViewModel.onFrequencyAction(frequency)
                next()
            },
            onPeriodTracking = { on ->
                onboardingViewModel.onPeriodTrackingAction(on)
                next()
            },
            onSkip = next,
            onRestore = onboardingViewModel::onRestoreAction,
            onLanguage = { choosingLanguage = true }
        ),
        language = language,
        reminderOffer = { reminderOffer(onboardingViewModel::onFinishAction) },
        messages = {
            MigrelySnackbarHost(
                message = notSavedAt?.takeUnless { countdown.isOver },
                reduceMotion = rememberReduceMotion(),
                countdown = countdown
            ) {
                MigrelySnackbar(
                    text = stringResource(R.string.onboarding_not_saved),
                    tone = SnackbarTone.Error,
                    action = null,
                    baseDurationMillis = READING_MILLIS,
                    dismissLabel = stringResource(R.string.onboarding_message_dismiss),
                    onDismiss = { notSavedAt = null }
                )
            }
        },
        modifier = modifier,
        languageFocus = languageFocus
    )
    if (choosingLanguage && language != null) {
        LanguageDialog(
            current = language.chosen,
            onChoose = { picked ->
                choosingLanguage = false
                if (picked != language.chosen) languagePickFocus.onPicked()
                onboardingViewModel.onLanguageAction(
                    appLanguageUiToPresentationMapper.toPresentation(picked)
                )
            },
            onDismiss = { choosingLanguage = false }
        )
    }
}

/**
 * The steps themselves, without their view model. [step] counts from 0. [language] is step 1's Language row, null until
 * it is read; [languageFocus] is the row's, so focus can come back to it.
 */
@Composable
fun OnboardingContents(
    step: Int,
    actions: OnboardingActions,
    language: OnboardingLanguageUiModel?,
    reminderOffer: @Composable () -> Unit,
    messages: @Composable () -> Unit,
    modifier: Modifier = Modifier,
    languageFocus: FocusRequester = remember { FocusRequester() }
) {
    // No top bar: the message is the first stop (BRD D178 (4), ux Q2).
    MessageLayout(
        message = messages,
        modifier = modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
    ) {
        OnboardingSteps(step, actions, reminderOffer) {
            LanguageRow(
                title = stringResource(R.string.onboarding_language),
                value = language?.shown?.label(),
                onClick = actions.onLanguage,
                modifier = Modifier.focusRequester(languageFocus),
                horizontalPadding = 0.dp
            )
        }
    }
}

@Composable
private fun OnboardingSteps(
    step: Int,
    actions: OnboardingActions,
    reminderOffer: @Composable () -> Unit,
    languageRow: @Composable () -> Unit
) {
    Box(Modifier.fillMaxSize()) {
        Box(contentAlignment = Alignment.TopCenter, modifier = Modifier.fillMaxSize()) {
            PageScroll {
                Column(
                    verticalArrangement = Arrangement.spacedBy(12.dp),
                    modifier = Modifier
                        .widthIn(max = CONTENT_MAX_WIDTH)
                        .fillMaxWidth()
                        .windowInsetsPadding(MigrelyInsets.bars)
                        .pageScroll(rememberScrollState())
                        .padding(16.dp)
                ) {
                    StepHeader(step = step, onSkip = actions.onSkip)
                    when (step) {
                        GOAL -> {
                            // Before the question, so a person who cannot read it finds the globe first (ux U6).
                            languageRow()
                            GoalStep(actions)
                        }
                        FREQUENCY -> FrequencyStep(actions)
                        PERIOD -> PeriodStep(actions)
                        else -> ReminderStep(reminderOffer)
                    }
                }
            }
        }
        // Each step draws its choices where the last step's were, so a double tap must not answer the next one
        // (BRD EC-UX-18).
        TapGuard(
            key = step,
            durationMillis = STEP_GUARD_MILLIS,
            modifier = Modifier.matchParentSize()
        )
    }
}

@Composable
private fun StepHeader(step: Int, onSkip: () -> Unit) {
    Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.fillMaxWidth()) {
        Text(
            text = stringResource(R.string.onboarding_step, step + 1, STEPS),
            style = MaterialTheme.typography.labelLarge,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            modifier = Modifier.weight(1f)
        )
        val skip = stringResource(R.string.onboarding_skip_description)
        TextButton(
            onClick = onSkip,
            modifier = Modifier
                .heightIn(min = 48.dp)
                .semantics { contentDescription = skip }
        ) {
            // One spoken name (BRD D181 (2), #217): the button says "Skip this step", so the word
            // it shows is left out of its semantics; otherwise TalkBack adds "Skip" after it.
            Text(
                text = stringResource(R.string.onboarding_skip),
                modifier = Modifier.clearAndSetSemantics { }
            )
        }
    }
}

@Composable
private fun Title(text: String) {
    Text(
        text = text,
        style = MaterialTheme.typography.headlineSmall,
        color = MaterialTheme.colorScheme.onSurface,
        // Read out as each step appears, so the new question is heard, not only its number.
        modifier = Modifier
            .padding(vertical = 8.dp)
            .semantics {
                heading()
                liveRegion = LiveRegionMode.Polite
            }
    )
}

@Composable
private fun Body(text: String) {
    Text(
        text = text,
        style = MaterialTheme.typography.bodyLarge,
        color = MaterialTheme.colorScheme.onSurfaceVariant
    )
}

/** An answer, which says its words from its own node, so a button cut by the page's edge is still named (#255). */
@Composable
private fun Choice(text: String, onClick: () -> Unit) {
    OutlinedButton(
        onClick = onClick,
        modifier = Modifier
            .fillMaxWidth()
            .heightIn(min = 56.dp)
            .ownWords(text)
    ) {
        Text(
            text,
            style = MaterialTheme.typography.bodyLarge,
            modifier = Modifier
                .fillMaxWidth()
                .wordsShownOnly()
        )
    }
}

@Composable
private fun GoalStep(actions: OnboardingActions) {
    Title(stringResource(R.string.onboarding_goal_title))
    Choice(stringResource(R.string.onboarding_goal_doctor)) {
        actions.onGoal(OnboardingGoalPresentationModel.RecordForDoctor)
    }
    Choice(stringResource(R.string.onboarding_goal_triggers)) {
        actions.onGoal(OnboardingGoalPresentationModel.FindTriggers)
    }
    Choice(stringResource(R.string.onboarding_goal_painkillers)) {
        actions.onGoal(OnboardingGoalPresentationModel.FewerPainkillers)
    }
    Text(
        text = stringResource(R.string.onboarding_disclaimer),
        style = MaterialTheme.typography.bodyMedium,
        color = MaterialTheme.colorScheme.onSurfaceVariant,
        modifier = Modifier.padding(top = 8.dp)
    )
    TextButton(
        onClick = actions.onRestore,
        modifier = Modifier
            .heightIn(min = 48.dp)
            .ownWords(stringResource(R.string.onboarding_restore))
    ) {
        Text(stringResource(R.string.onboarding_restore), modifier = Modifier.wordsShownOnly())
    }
}

@Composable
private fun FrequencyStep(actions: OnboardingActions) {
    Title(stringResource(R.string.onboarding_frequency_title))
    Choice(stringResource(R.string.onboarding_frequency_under_four)) {
        actions.onFrequency(AttackFrequencyPresentationModel.FewerThanFour)
    }
    Choice(stringResource(R.string.onboarding_frequency_four_to_fourteen)) {
        actions.onFrequency(AttackFrequencyPresentationModel.FourToFourteen)
    }
    Choice(stringResource(R.string.onboarding_frequency_fifteen_or_more)) {
        actions.onFrequency(AttackFrequencyPresentationModel.FifteenOrMore)
    }
}

@Composable
private fun PeriodStep(actions: OnboardingActions) {
    Title(stringResource(R.string.onboarding_period_title))
    Body(stringResource(R.string.onboarding_period_body))
    Choice(stringResource(R.string.onboarding_period_yes)) { actions.onPeriodTracking(true) }
    Choice(stringResource(R.string.onboarding_period_no)) { actions.onPeriodTracking(false) }
}

@Composable
private fun ReminderStep(reminderOffer: @Composable () -> Unit) {
    Title(stringResource(R.string.onboarding_reminder_title))
    Body(stringResource(R.string.onboarding_reminder_body))
    reminderOffer()
}

/** A language by its own name, in its own language for TalkBack; the phone's in the app's language. */
@Composable
private fun AppLanguageUiModel.label(): AnnotatedString = when (this) {
    AppLanguageUiModel.MatchPhone -> AnnotatedString(
        stringResource(R.string.onboarding_language_system)
    )
    AppLanguageUiModel.German -> OwnLanguageName.German.annotated()
    AppLanguageUiModel.English -> OwnLanguageName.English.annotated()
    AppLanguageUiModel.Spanish -> OwnLanguageName.Spanish.annotated()
    AppLanguageUiModel.French -> OwnLanguageName.French.annotated()
    AppLanguageUiModel.Uzbek -> OwnLanguageName.Uzbek.annotated()
    AppLanguageUiModel.Portuguese -> OwnLanguageName.Portuguese.annotated()
}

/** The same dialog as Settings › Language: the phone's, then the six by their own names; the stored choice selected. */
@Composable
private fun LanguageDialog(
    current: AppLanguageUiModel,
    onChoose: (AppLanguageUiModel) -> Unit,
    onDismiss: () -> Unit
) {
    MigrelyChoiceDialog(
        title = stringResource(R.string.onboarding_language),
        choices = AppLanguageUiModel.entries,
        chosen = current,
        label = { it.label() },
        cancelLabel = stringResource(R.string.onboarding_cancel),
        onChoose = onChoose,
        onDismiss = onDismiss
    )
}

internal val PREVIEW_ONBOARDING_ACTIONS = OnboardingActions({}, {}, {}, {}, {}, {})
internal val PREVIEW_ONBOARDING_LANGUAGE = OnboardingLanguageUiModel(
    chosen = AppLanguageUiModel.MatchPhone,
    shown = AppLanguageUiModel.English
)

@Preview(name = "Onboarding, step 1")
@Composable
private fun OnboardingGoalPreview() {
    MigrelyTheme {
        OnboardingContents(
            step = GOAL,
            actions = PREVIEW_ONBOARDING_ACTIONS,
            language = PREVIEW_ONBOARDING_LANGUAGE,
            reminderOffer = {},
            messages = {}
        )
    }
}

@Preview(name = "Onboarding, step 3")
@Composable
private fun OnboardingPeriodPreview() {
    MigrelyTheme {
        OnboardingContents(
            step = PERIOD,
            actions = PREVIEW_ONBOARDING_ACTIONS,
            language = PREVIEW_ONBOARDING_LANGUAGE,
            reminderOffer = {},
            messages = {}
        )
    }
}
