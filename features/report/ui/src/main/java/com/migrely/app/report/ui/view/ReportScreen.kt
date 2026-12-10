package com.migrely.app.report.ui.view

import android.content.ActivityNotFoundException
import android.content.ClipData
import android.content.Context
import android.content.Intent
import android.content.res.Configuration
import android.net.Uri
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.WindowInsetsSides
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.only
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.selection.toggleable
import androidx.compose.material3.Button
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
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
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.pluralStringResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.LiveRegionMode
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.liveRegion
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.style.Hyphens
import androidx.compose.ui.text.style.LineBreak
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.compose.LocalLifecycleOwner
import androidx.lifecycle.repeatOnLifecycle
import androidx.navigation.NavController
import com.migrely.app.architecture.ui.view.ScreenEnterObserver
import com.migrely.app.architecture.ui.view.ScreenLeaveObserver
import com.migrely.app.designsystem.dialog.MigrelyChoiceDialog
import com.migrely.app.designsystem.format.MigrelyDateFormat
import com.migrely.app.designsystem.format.dateForScreen
import com.migrely.app.designsystem.icon.MigrelyIcons
import com.migrely.app.designsystem.language.OwnLanguageName
import com.migrely.app.designsystem.layout.MigrelyInsets
import com.migrely.app.designsystem.layout.PageScroll
import com.migrely.app.designsystem.layout.ownWords
import com.migrely.app.designsystem.layout.wordsShownOnly
import com.migrely.app.designsystem.motion.rememberReduceMotion
import com.migrely.app.designsystem.picker.DateRangePickerLabels
import com.migrely.app.designsystem.picker.MigrelyDateRangePicker
import com.migrely.app.designsystem.snackbar.LocalMessageClock
import com.migrely.app.designsystem.snackbar.MESSAGE_OFFSET_BELOW_TOP_BAR
import com.migrely.app.designsystem.snackbar.MessageLayout
import com.migrely.app.designsystem.snackbar.MigrelySnackbar
import com.migrely.app.designsystem.snackbar.MigrelySnackbarHost
import com.migrely.app.designsystem.snackbar.SnackbarTone
import com.migrely.app.designsystem.snackbar.messageTimeoutMillis
import com.migrely.app.designsystem.snackbar.rememberMessageCountdown
import com.migrely.app.designsystem.theme.MigrelyTheme
import com.migrely.app.report.presentation.model.ReportViewState
import com.migrely.app.report.ui.R
import com.migrely.app.report.ui.di.ReportDependencies
import com.migrely.app.report.ui.model.ReportEventUiModel
import com.migrely.app.report.ui.model.ReportLanguageChoiceUiModel
import com.migrely.app.report.ui.model.ReportLanguageUiModel
import com.migrely.app.report.ui.model.ReportMessageUiModel
import com.migrely.app.report.ui.model.ReportOptionsUiModel
import com.migrely.app.report.ui.model.ReportPeriodUiModel
import com.migrely.app.report.ui.model.ReportViewStateUiModel
import com.migrely.app.report.ui.model.ShownReportMessageUiModel
import java.time.LocalDate
import java.time.format.DateTimeFormatter
import java.time.format.FormatStyle
import java.util.Locale
import kotlinx.coroutines.flow.onSubscription

private val CONTENT_MAX_WIDTH = 600.dp
private val MONTH_CHOICES = listOf(1, 3, 6, 12)
private val DEFAULT_PERIOD: ReportPeriodUiModel = ReportPeriodUiModel.Default

/** Callbacks from the report screen. */
data class ReportActions(
    val onBack: () -> Unit,
    val onPeriod: (ReportPeriodUiModel) -> Unit,
    val onCustom: () -> Unit,
    val onNotes: (Boolean) -> Unit,
    val onCredit: (Boolean) -> Unit,
    /** Opens the PDF language dialog with the language shown (BRD D309 (1)). */
    val onLanguage: (current: ReportLanguageUiModel) -> Unit,
    /**
     * Takes the credit switch and the PDF language as shown at the tap, which the report uses (BRD EC-REP-13,
     * EC-REP-23).
     */
    val onCreate: (includeCredit: Boolean, language: ReportLanguageUiModel) -> Unit
)

/**
 * The doctor report (BRD REP-F1–F4, EC-REP-01–03, D81–D85). The chosen period and the notes switch are kept here, and
 * the finished PDF goes out through the system's share sheet with a one-off read grant, so no permission is needed.
 */
@Composable
fun ReportDependencies.Report(navController: NavController, modifier: Modifier = Modifier) {
    var period by rememberSaveable { mutableStateOf<ReportPeriodUiModel>(DEFAULT_PERIOD) }
    var includeNotes by rememberSaveable { mutableStateOf(false) }
    var pickingRange by rememberSaveable { mutableStateOf(false) }
    var pickingLanguage by rememberSaveable { mutableStateOf<ReportLanguageUiModel?>(null) }
    val toPresentation = reportPeriodPresentationMapper
    ScreenEnterObserver { reportViewModel.onEnter(toPresentation.toPresentation(period)) }
    ViewModelObserver(navController)
    val viewState by reportViewModel.viewState.collectAsState(ReportViewState.Loading)
    val context = LocalContext.current
    // Stamped, so the same message twice in a row shows and is announced again; saved, so an error survives a rotation.
    var message by rememberSaveable { mutableStateOf<ShownReportMessageUiModel?>(null) }
    val messageClock = LocalMessageClock.current
    val show: (ReportMessageUiModel) -> Unit = {
        message = ShownReportMessageUiModel(it, messageClock.wallMillis())
    }

    fun errorShown(): Boolean = message?.let {
        reportMessageBehaviourUiMapper.toUi(it.message).tone == SnackbarTone.Error
    } ==
        true
    // An error belongs to the visit: Back or forward clears it; the share sheet and Android Settings keep it
    // (BRD D178 (2)).
    ScreenLeaveObserver(navController) { if (errorShown()) message = null }
    val shareTitle = stringResource(R.string.report_share)
    val lifecycle = LocalLifecycleOwner.current.lifecycle
    LaunchedEffect(reportEventPresenter, lifecycle) {
        // Only while the screen shows, so the share sheet never opens over another app. An outcome that comes while
        // the app is away is asked for again when it comes back, and after a rotation (review I3).
        lifecycle.repeatOnLifecycle(Lifecycle.State.STARTED) {
            reportEventPresenter.events
                .onSubscription { reportViewModel.onResume(toPresentation.toPresentation(period)) }
                .collect { event ->
                    reportViewModel.onOutcomeShownAction()
                    when (event) {
                        // A report was made: an error it made untrue goes, with no "Saved.", because the share sheet
                        // is the outcome and the app saved nothing (BRD D178 (1)).
                        is ReportEventUiModel.Share -> {
                            if (errorShown()) message = null
                            if (!share(
                                    context,
                                    event.uri,
                                    shareTitle
                                )
                            ) {
                                show(ReportMessageUiModel.NoAppToShare)
                            }
                        }
                        is ReportEventUiModel.Message -> show(event.message)
                    }
                }
        }
    }
    // Stretched to "Time to take action", paused while focus holds it (BRD EC-UX-16, D182; QA #56).
    val countdown = rememberMessageCountdown(
        message = message,
        timeoutMillis = messageTimeoutMillis(
            message?.let { reportMessageBehaviourUiMapper.toUi(it.message).baseDurationMillis }
        ),
        undoActionWallMillis = null,
        onExpired = { message = null }
    )
    ReportContents(
        viewState = reportViewStateUiMapper.toUi(viewState),
        period = period,
        includeNotes = includeNotes,
        actions = ReportActions(
            onBack = reportViewModel::onBackAction,
            onPeriod = {
                period = it
                reportViewModel.onPeriodAction(toPresentation.toPresentation(it))
            },
            onCustom = { pickingRange = true },
            onNotes = { includeNotes = it },
            onCredit = {
                reportViewModel.onCreditAction(it, toPresentation.toPresentation(period))
            },
            onLanguage = { pickingLanguage = it },
            onCreate = { includeCredit, language ->
                reportViewModel.onCreateAction(
                    toPresentation.toPresentation(period),
                    includeNotes,
                    includeCredit,
                    reportLanguagePresentationMapper.toPresentation(language)
                )
            }
        ),
        messages = {
            MigrelySnackbarHost(
                message = message?.takeUnless { countdown.isOver },
                reduceMotion = rememberReduceMotion(),
                topOffset = MESSAGE_OFFSET_BELOW_TOP_BAR,
                countdown = countdown
            ) { shown ->
                val behaviour = reportMessageBehaviourUiMapper.toUi(shown.message)
                MigrelySnackbar(
                    text = stringResource(shown.message.text()),
                    tone = behaviour.tone,
                    action = null,
                    baseDurationMillis = behaviour.baseDurationMillis,
                    dismissLabel = stringResource(R.string.report_message_dismiss),
                    onDismiss = { if (message == shown) message = null }
                )
            }
        },
        modifier = modifier
    )
    if (pickingRange) {
        RangeDialog(
            current = period as? ReportPeriodUiModel.Range,
            onPick = { from, to ->
                pickingRange = false
                period = ReportPeriodUiModel.Range(from, to)
                reportViewModel.onPeriodAction(toPresentation.toPresentation(period))
            },
            onDismiss = { pickingRange = false }
        )
    }
    pickingLanguage?.let { current ->
        ReportLanguageDialog(
            current = current,
            onChoose = { language ->
                pickingLanguage = null
                // The language already shown changes nothing (EC-L10N-60's rule, kept here).
                if (language != current) {
                    reportViewModel.onLanguageAction(
                        reportLanguagePresentationMapper.toPresentation(language),
                        toPresentation.toPresentation(period)
                    )
                }
            },
            onDismiss = { pickingLanguage = null }
        )
    }
}

/** The screen itself, without its view model. */
@OptIn(ExperimentalMaterial3Api::class, ExperimentalLayoutApi::class)
@Composable
fun ReportContents(
    viewState: ReportViewStateUiModel,
    period: ReportPeriodUiModel,
    includeNotes: Boolean,
    actions: ReportActions,
    messages: @Composable () -> Unit,
    modifier: Modifier = Modifier
) {
    MessageLayout(
        message = messages,
        modifier = modifier.fillMaxSize().background(MaterialTheme.colorScheme.background),
        topBar = {
            TopAppBar(
                title = {
                    Text(
                        stringResource(R.string.report_title),
                        modifier = Modifier.semantics {
                            heading()
                        }
                    )
                },
                navigationIcon = {
                    IconButton(onClick = actions.onBack) {
                        Icon(
                            MigrelyIcons.Back,
                            contentDescription = stringResource(R.string.report_back)
                        )
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = MaterialTheme.colorScheme.background
                ),
                windowInsets = MigrelyInsets.bars.only(
                    WindowInsetsSides.Top + WindowInsetsSides.Horizontal
                )
            )
        }
    ) {
        Column(Modifier.fillMaxSize()) {
            val working = viewState == ReportViewStateUiModel.Working
            if (working) {
                val description = stringResource(R.string.report_working)
                LinearProgressIndicator(
                    modifier = Modifier.fillMaxWidth().semantics {
                        contentDescription = description
                        liveRegion = LiveRegionMode.Polite
                    }
                )
            }
            Box(contentAlignment = Alignment.TopCenter, modifier = Modifier.fillMaxSize()) {
                PageScroll {
                    Column(
                        verticalArrangement = Arrangement.spacedBy(12.dp),
                        modifier = Modifier
                            .widthIn(max = CONTENT_MAX_WIDTH)
                            .fillMaxWidth()
                            .windowInsetsPadding(
                                MigrelyInsets.bars.only(
                                    WindowInsetsSides.Horizontal + WindowInsetsSides.Bottom
                                )
                            )
                            .pageScroll(rememberScrollState())
                            .padding(16.dp)
                    ) {
                        Text(
                            stringResource(R.string.report_period),
                            style = MaterialTheme.typography.titleMedium,
                            modifier = Modifier.semantics { heading() }
                        )
                        // The dates stay while a report is made, so the screen does not jump (walk B1).
                        var shownOptions by rememberSaveable {
                            mutableStateOf<ReportOptionsUiModel?>(null)
                        }
                        val options = (viewState as? ReportViewStateUiModel.Ready)?.options
                        if (options != null) shownOptions = options
                        // The stored credit switch, from the options or, when they cannot be read, on its own, so
                        // it follows a save in either state; kept while a report is made (BRD EC-REP-12, EC-REP-13).
                        var shownCredit by rememberSaveable { mutableStateOf<Boolean?>(null) }
                        when (viewState) {
                            is ReportViewStateUiModel.Ready ->
                                shownCredit = viewState.options.creditShown
                            is ReportViewStateUiModel.Unavailable ->
                                shownCredit = viewState.creditShown
                            ReportViewStateUiModel.Loading, ReportViewStateUiModel.Working -> Unit
                        }
                        // The PDF language, read with the options or on its own, kept while a report is made.
                        var shownLanguage by rememberSaveable {
                            mutableStateOf<ReportLanguageChoiceUiModel?>(null)
                        }
                        when (viewState) {
                            is ReportViewStateUiModel.Ready ->
                                shownLanguage =
                                    ReportLanguageChoiceUiModel(
                                        viewState.options.language,
                                        viewState.options.appLanguage
                                    )
                            is ReportViewStateUiModel.Unavailable ->
                                shownLanguage = ReportLanguageChoiceUiModel(
                                    viewState.language,
                                    viewState.appLanguage
                                )
                            ReportViewStateUiModel.Loading, ReportViewStateUiModel.Working -> Unit
                        }
                        // Until a period is chosen, the one the options made of the default is shown chosen (EC-REP-04).
                        val chosen = if (period ==
                            ReportPeriodUiModel.Default
                        ) {
                            shownOptions?.period
                        } else {
                            period
                        }
                        FlowRow(
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                            verticalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            shownOptions?.lastVisitEpochDay?.let { lastVisit ->
                                SinceVisitChip(
                                    lastVisit = LocalDate.ofEpochDay(lastVisit),
                                    selected = chosen is ReportPeriodUiModel.SinceLastVisit,
                                    enabled = !working,
                                    onClick = {
                                        actions.onPeriod(
                                            ReportPeriodUiModel.SinceLastVisit(lastVisit)
                                        )
                                    }
                                )
                            }
                            MONTH_CHOICES.forEach { months ->
                                FilterChip(
                                    selected = chosen == ReportPeriodUiModel.LastMonths(months),
                                    onClick = {
                                        actions.onPeriod(ReportPeriodUiModel.LastMonths(months))
                                    },
                                    enabled = !working,
                                    label = {
                                        Text(
                                            pluralStringResource(
                                                R.plurals.report_months,
                                                months,
                                                months
                                            ),
                                            modifier = Modifier.wordsShownOnly()
                                        )
                                    },
                                    modifier = Modifier
                                        .heightIn(min = 48.dp)
                                        .ownWords(
                                            pluralStringResource(
                                                R.plurals.report_months,
                                                months,
                                                months
                                            )
                                        )
                                )
                            }
                            FilterChip(
                                selected = chosen is ReportPeriodUiModel.Range,
                                onClick = actions.onCustom,
                                enabled = !working,
                                label = {
                                    Text(
                                        stringResource(R.string.report_custom),
                                        modifier = Modifier.wordsShownOnly()
                                    )
                                },
                                modifier = Modifier
                                    .heightIn(min = 48.dp)
                                    .ownWords(stringResource(R.string.report_custom))
                            )
                        }
                        shownOptions?.let { Covers(it) }
                        if (viewState is ReportViewStateUiModel.Unavailable) {
                            Text(
                                stringResource(R.string.report_unavailable),
                                style = MaterialTheme.typography.bodyLarge,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                        shownLanguage?.let { shown ->
                            LanguageRow(
                                language = shown.language,
                                enabled = !working,
                                onClick = { actions.onLanguage(shown.language) }
                            )
                            if (shown.differsFromApp) {
                                Text(
                                    stringResource(R.string.report_language_typed_note),
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                        }
                        SwitchRow(
                            title = stringResource(R.string.report_notes),
                            summary = stringResource(R.string.report_notes_summary),
                            checked = includeNotes,
                            enabled = !working,
                            onChange = actions.onNotes
                        )
                        // Shown once its stored value is read, and kept while a report is made (BRD EC-REP-13).
                        shownCredit?.let {
                            SwitchRow(
                                title = stringResource(R.string.report_credit_switch),
                                summary = stringResource(
                                    R.string.report_credit_switch_summary,
                                    creditLine(shownLanguage?.language)
                                ),
                                checked = it,
                                enabled = !working,
                                onChange = actions.onCredit
                            )
                        }
                        Button(
                            // Enabled only with options, so the switch's value is the one shown.
                            onClick = {
                                options?.let { actions.onCreate(it.creditShown, it.language) }
                            },
                            enabled = !working && options?.anythingLogged == true,
                            modifier = Modifier
                                .fillMaxWidth()
                                .heightIn(min = 56.dp)
                                .ownWords(stringResource(R.string.report_create))
                        ) {
                            Text(
                                stringResource(R.string.report_create),
                                modifier = Modifier.wordsShownOnly()
                            )
                        }
                        if (options != null && !options.anythingLogged) {
                            Text(
                                stringResource(R.string.report_nothing_logged),
                                style = MaterialTheme.typography.bodyMedium,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                modifier = Modifier.semantics { liveRegion = LiveRegionMode.Polite }
                            )
                        }
                        Text(
                            stringResource(R.string.report_about),
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
            }
        }
    }
}

/**
 * "Since Aug 20", or "Since Aug 20, 2025" in another year, read as "Since your last visit, Thursday, August 20, 2026"
 * (BRD EC-REP-04, D168).
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun SinceVisitChip(
    lastVisit: LocalDate,
    selected: Boolean,
    enabled: Boolean,
    onClick: () -> Unit
) {
    val locale = LocalConfiguration.current.locales[0]
    val description = stringResource(
        R.string.report_since_visit_description,
        MigrelyDateFormat.spoken(lastVisit, locale)
    )
    FilterChip(
        selected = selected,
        onClick = onClick,
        enabled = enabled,
        label = {
            // One label for TalkBack: the full one replaces the short text, so the chip is not read twice.
            Text(
                stringResource(
                    R.string.report_since_visit,
                    MigrelyDateFormat.monthDay(lastVisit, LocalDate.now(), locale)
                ),
                modifier = Modifier.clearAndSetSemantics { contentDescription = description }
            )
        },
        modifier = Modifier.heightIn(min = 48.dp)
    )
}

@Composable
private fun Covers(options: ReportOptionsUiModel) {
    // The activity's formatting locale, English with the phone's region (BRD D117).
    val locale = LocalConfiguration.current.locales[0]
    val format = DateTimeFormatter.ofLocalizedDate(FormatStyle.MEDIUM).withLocale(locale)
    Text(
        stringResource(
            if (options.period is ReportPeriodUiModel.SinceLastVisit) {
                R.string.report_covers_since_visit
            } else {
                R.string.report_covers
            },
            dateForScreen(LocalDate.ofEpochDay(options.fromEpochDay).format(format), locale),
            dateForScreen(LocalDate.ofEpochDay(options.toEpochDay).format(format), locale)
        ),
        style = MaterialTheme.typography.bodyLarge,
        modifier = Modifier.semantics { liveRegion = LiveRegionMode.Polite }
    )
}

/**
 * "PDF language" over its value, the language's own name, as one node with the role of a button that opens the dialog
 * (BRD D309 (1), EC-REP-22, ux 170-language section 2). Stacked, so neither is cut at 200%.
 */
@Composable
private fun LanguageRow(language: ReportLanguageUiModel, enabled: Boolean, onClick: () -> Unit) {
    val title = stringResource(R.string.report_language)
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .heightIn(min = 56.dp)
            .clickable(enabled = enabled, role = Role.Button, onClick = onClick)
            .ownWords(title),
        verticalArrangement = Arrangement.Center
    ) {
        Text(
            title,
            style = MaterialTheme.typography.bodyLarge,
            modifier = Modifier.wordsShownOnly()
        )
        Text(
            language.ownName().annotated(),
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
    }
}

/** The six languages by their own names; the one shown again changes nothing (BRD D309 (1)). */
@Composable
internal fun ReportLanguageDialog(
    current: ReportLanguageUiModel,
    onChoose: (ReportLanguageUiModel) -> Unit,
    onDismiss: () -> Unit
) {
    MigrelyChoiceDialog(
        title = stringResource(R.string.report_language),
        choices = ReportLanguageUiModel.entries,
        chosen = current,
        label = { it.ownName().annotated() },
        cancelLabel = stringResource(R.string.report_range_cancel),
        onChoose = onChoose,
        onDismiss = onDismiss
    )
}

private fun ReportLanguageUiModel.ownName() = when (this) {
    ReportLanguageUiModel.German -> OwnLanguageName.German
    ReportLanguageUiModel.English -> OwnLanguageName.English
    ReportLanguageUiModel.Spanish -> OwnLanguageName.Spanish
    ReportLanguageUiModel.French -> OwnLanguageName.French
    ReportLanguageUiModel.Uzbek -> OwnLanguageName.Uzbek
    ReportLanguageUiModel.Portuguese -> OwnLanguageName.Portuguese
}

/**
 * The credit line as the PDF prints it in [language], so the switch quotes the words the doctor will read (BRD D186,
 * D309 (8), legal condition 3); the app's own language until the PDF language is read.
 */
@Composable
private fun creditLine(language: ReportLanguageUiModel?): String {
    val context = LocalContext.current
    val configuration = LocalConfiguration.current
    return remember(language, configuration) {
        if (language == null) {
            context.getString(R.string.pdf_credit)
        } else {
            val inLanguage = Configuration(configuration).apply {
                setLocale(Locale.forLanguageTag(language.ownName().tag))
            }
            context.createConfigurationContext(inLanguage).getString(R.string.pdf_credit)
        }
    }
}

/** One node with Role switch, like the app's other switches (EC-UX-04): "Include notes" and the credit switch. */
@Composable
private fun SwitchRow(
    title: String,
    summary: String,
    checked: Boolean,
    enabled: Boolean,
    onChange: (Boolean) -> Unit
) {
    Row(
        verticalAlignment = Alignment.CenterVertically,
        modifier = Modifier
            .fillMaxWidth()
            .heightIn(min = 56.dp)
            .toggleable(
                value = checked,
                enabled = enabled,
                role = Role.Switch,
                onValueChange = onChange
            )
            // Its name from its own node, so a row cut by an edge still says it (#255, BRD D181 (2)).
            .ownWords(title)
    ) {
        Column(Modifier.weight(1f)) {
            Text(
                title,
                style = MaterialTheme.typography.bodyLarge,
                modifier = Modifier.wordsShownOnly()
            )
            // A summary can quote a long compound beside the switch, as German "Migränetagebuch-App": at 200% on a
            // 360 dp phone it was cut inside "App". Hyphenation breaks it between syllables instead (BRD D195, D309).
            Text(
                summary,
                style = MaterialTheme.typography.bodyMedium.copy(
                    hyphens = Hyphens.Auto,
                    lineBreak = LineBreak.Paragraph
                ),
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
        Switch(
            checked = checked,
            onCheckedChange = null,
            enabled = enabled,
            modifier = Modifier.padding(start = 16.dp)
        )
    }
}

/** A date range up to today, full screen (BRD D127). */
@Composable
private fun RangeDialog(
    current: ReportPeriodUiModel.Range?,
    onPick: (fromEpochDay: Long, toEpochDay: Long) -> Unit,
    onDismiss: () -> Unit
) {
    val today = LocalDate.now()
    MigrelyDateRangePicker(
        // The range chosen before, so it can be changed rather than chosen again (walk B5).
        initialStart = current?.fromEpochDay?.let(LocalDate::ofEpochDay),
        initialEnd = current?.toEpochDay?.let(LocalDate::ofEpochDay),
        lastDate = today,
        // A report covers at most 24 months (BRD D84), so the picker offers this year and the two before.
        yearRange = (today.year - 2)..today.year,
        labels = DateRangePickerLabels(
            title = stringResource(R.string.report_range_title),
            confirm = stringResource(R.string.report_range_confirm),
            cancel = stringResource(R.string.report_range_cancel),
            startDate = stringResource(R.string.report_range_start),
            endDate = stringResource(R.string.report_range_end),
            notChosen = stringResource(R.string.report_range_not_chosen),
            headlineDescription = stringResource(R.string.report_range_headline_description)
        ),
        onConfirm = { start, end -> onPick(start.toEpochDay(), end.toEpochDay()) },
        onDismiss = onDismiss
    )
}

/** The PDF through the share sheet, readable by the chosen app only. False when no app can take it. */
private fun share(context: Context, uri: String, title: String): Boolean {
    val document = Uri.parse(uri)
    val send = Intent(Intent.ACTION_SEND)
        .setType("application/pdf")
        .putExtra(Intent.EXTRA_STREAM, document)
        .addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
    send.clipData = ClipData.newRawUri(title, document)
    return try {
        context.startActivity(
            Intent.createChooser(send, title).addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
        )
        true
    } catch (_: ActivityNotFoundException) {
        false
    }
}

private fun ReportMessageUiModel.text() = when (this) {
    ReportMessageUiModel.NothingLogged -> R.string.report_message_nothing
    ReportMessageUiModel.StorageFull -> R.string.report_message_storage
    ReportMessageUiModel.SomethingWentWrong -> R.string.report_message_failed
    ReportMessageUiModel.NoAppToShare -> R.string.report_message_no_app
    ReportMessageUiModel.NotSaved -> R.string.report_message_not_saved
}

@Preview(name = "Doctor report")
@Composable
private fun ReportPreview() {
    MigrelyTheme {
        ReportContents(
            viewState = ReportViewStateUiModel.Ready(
                ReportOptionsUiModel(20_660, 20_751, anythingLogged = true)
            ),
            period = DEFAULT_PERIOD,
            includeNotes = false,
            actions = ReportActions({}, {}, {}, {}, {}, {}, { _, _ -> }),
            messages = {}
        )
    }
}

@Preview(name = "Doctor report, nothing logged")
@Composable
private fun ReportEmptyPreview() {
    MigrelyTheme {
        ReportContents(
            viewState = ReportViewStateUiModel.Ready(
                ReportOptionsUiModel(20_721, 20_751, anythingLogged = false)
            ),
            period = ReportPeriodUiModel.LastMonths(1),
            includeNotes = false,
            actions = ReportActions({}, {}, {}, {}, {}, {}, { _, _ -> }),
            messages = {}
        )
    }
}
