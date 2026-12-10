package com.migrely.app.backup.ui.view

import android.content.ActivityNotFoundException
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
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
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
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
import androidx.compose.ui.res.booleanResource
import androidx.compose.ui.res.pluralStringResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.LiveRegionMode
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.liveRegion
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.compose.LocalLifecycleOwner
import androidx.lifecycle.repeatOnLifecycle
import androidx.navigation.NavController
import com.migrely.app.architecture.ui.view.ScreenEnterObserver
import com.migrely.app.architecture.ui.view.ScreenLeaveObserver
import com.migrely.app.backup.presentation.model.ImportModePresentationModel
import com.migrely.app.backup.presentation.model.YourDataViewState
import com.migrely.app.backup.ui.R
import com.migrely.app.backup.ui.di.YourDataDependencies
import com.migrely.app.backup.ui.model.AutomaticCopyUiModel
import com.migrely.app.backup.ui.model.BackupSummaryUiModel
import com.migrely.app.backup.ui.model.PendingImportUiModel
import com.migrely.app.backup.ui.model.ShownYourDataMessageUiModel
import com.migrely.app.backup.ui.model.YourDataEventUiModel
import com.migrely.app.backup.ui.model.YourDataMessageUiModel
import com.migrely.app.designsystem.dialog.MigrelyAlertDialog
import com.migrely.app.designsystem.format.dateForScreen
import com.migrely.app.designsystem.icon.MigrelyIcons
import com.migrely.app.designsystem.layout.MigrelyInsets
import com.migrely.app.designsystem.layout.PageScroll
import com.migrely.app.designsystem.layout.ownWords
import com.migrely.app.designsystem.layout.wordsShownOnly
import com.migrely.app.designsystem.motion.rememberReduceMotion
import com.migrely.app.designsystem.snackbar.LocalMessageClock
import com.migrely.app.designsystem.snackbar.MESSAGE_OFFSET_BELOW_TOP_BAR
import com.migrely.app.designsystem.snackbar.MessageLayout
import com.migrely.app.designsystem.snackbar.MigrelySnackbar
import com.migrely.app.designsystem.snackbar.MigrelySnackbarHost
import com.migrely.app.designsystem.snackbar.SnackbarTone
import com.migrely.app.designsystem.snackbar.messageTimeoutMillis
import com.migrely.app.designsystem.snackbar.rememberMessageCountdown
import com.migrely.app.designsystem.theme.MigrelyTheme
import java.time.Instant
import java.time.LocalDate
import java.time.ZoneId
import java.time.format.DateTimeFormatter
import java.time.format.FormatStyle
import kotlinx.coroutines.flow.onSubscription

private val CONTENT_MAX_WIDTH = 600.dp

/** Some file apps label a .json file as text or as plain bytes, so those are offered too; the file is checked anyway. */
private val BACKUP_TYPES = arrayOf("application/json", "text/*", "application/octet-stream")

/** Callbacks from the Your data screen. [onRestoreCopy] asks to confirm first. */
data class YourDataActions(
    val onBack: () -> Unit,
    val onExportBackup: () -> Unit,
    val onExportCsv: () -> Unit,
    val onImport: () -> Unit,
    val onRestoreCopy: () -> Unit
)

/**
 * "Your data" (BRD BAK-F1–F3, BAK-F5, D71–D73, D98). Files are chosen through the system's file picker, so no storage
 * permission is asked for. A picked backup, or the automatic copy, is checked and shown before anything changes.
 */
@Composable
fun YourDataDependencies.YourData(navController: NavController, modifier: Modifier = Modifier) {
    ScreenEnterObserver { yourDataViewModel.onEnter() }
    ViewModelObserver(navController)
    val viewState by yourDataViewModel.viewState.collectAsState(YourDataViewState.Idle(null))
    val uiState = yourDataViewStateUiMapper.toUi(viewState)
    // Kept across a rotation, so the question is not lost while the user decides.
    var pending by rememberSaveable { mutableStateOf<PendingImportUiModel?>(null) }
    var confirmingRestore by rememberSaveable { mutableStateOf(false) }
    // Stamped, so the same message twice in a row shows and is announced again; saved, so an error survives a rotation.
    var message by rememberSaveable { mutableStateOf<ShownYourDataMessageUiModel?>(null) }
    val messageClock = LocalMessageClock.current
    val show: (YourDataMessageUiModel) -> Unit = {
        message = ShownYourDataMessageUiModel(it, messageClock.wallMillis())
    }
    // An error belongs to the visit: Back or forward clears it; the file picker and Android Settings keep it
    // (BRD D178 (2)). A later message replaces it as before.
    ScreenLeaveObserver(navController) {
        if (message?.let {
                yourDataMessageBehaviourUiMapper.toUi(it.message).tone ==
                    SnackbarTone.Error
            } ==
            true
        ) {
            message = null
        }
    }
    val lifecycle = LocalLifecycleOwner.current.lifecycle
    LaunchedEffect(yourDataEventPresenter, lifecycle) {
        // Only while the screen shows, so a message is not timed out unseen while the app is away. An outcome that
        // arrives meanwhile, or during a rotation, is asked for again when the screen listens.
        lifecycle.repeatOnLifecycle(Lifecycle.State.STARTED) {
            yourDataEventPresenter.events.onSubscription {
                yourDataViewModel.onResume()
            }.collect { event ->
                when (event) {
                    is YourDataEventUiModel.Confirm -> pending = event.pending
                    is YourDataEventUiModel.Message -> show(event.message)
                }
                yourDataViewModel.onOutcomeShownAction()
            }
        }
    }
    // Each kind stays its own time, stretched to "Time to take action", paused while focus holds it (BRD D182).
    val countdown = rememberMessageCountdown(
        message = message,
        timeoutMillis = messageTimeoutMillis(
            message?.let { yourDataMessageBehaviourUiMapper.toUi(it.message).baseDurationMillis }
        ),
        undoActionWallMillis = null,
        onExpired = { message = null }
    )
    val exportBackup =
        rememberLauncherForActivityResult(
            ActivityResultContracts.CreateDocument("application/json")
        ) { uri ->
            uri?.let { yourDataViewModel.onExportBackupAction(it.toString()) }
        }
    val exportCsv =
        rememberLauncherForActivityResult(
            ActivityResultContracts.CreateDocument("text/csv")
        ) { uri ->
            uri?.let { yourDataViewModel.onExportCsvAction(it.toString()) }
        }
    val pickBackup =
        rememberLauncherForActivityResult(ActivityResultContracts.OpenDocument()) { uri ->
            uri?.let { yourDataViewModel.onImportFileAction(it.toString()) }
        }
    val launching: (() -> Unit) -> Unit = { launch ->
        try {
            launch()
        } catch (_: ActivityNotFoundException) {
            show(YourDataMessageUiModel.NoFilePicker)
        }
    }
    YourDataContents(
        working = uiState.working,
        automaticCopy = uiState.automaticCopy,
        actions = YourDataActions(
            onBack = yourDataViewModel::onBackAction,
            onExportBackup = {
                launching { exportBackup.launch("migrely-${LocalDate.now()}.json") }
            },
            onExportCsv = {
                launching { exportCsv.launch("migrely-attacks-${LocalDate.now()}.csv") }
            },
            onImport = { launching { pickBackup.launch(BACKUP_TYPES) } },
            onRestoreCopy = { confirmingRestore = true }
        ),
        messages = {
            MigrelySnackbarHost(
                message = message?.takeUnless { countdown.isOver },
                reduceMotion = rememberReduceMotion(),
                topOffset = MESSAGE_OFFSET_BELOW_TOP_BAR,
                countdown = countdown
            ) { shown ->
                val behaviour = yourDataMessageBehaviourUiMapper.toUi(shown.message)
                MigrelySnackbar(
                    text = shown.message.text(),
                    tone = behaviour.tone,
                    action = null,
                    baseDurationMillis = behaviour.baseDurationMillis,
                    dismissLabel = stringResource(R.string.your_data_message_dismiss),
                    onDismiss = { if (message == shown) message = null }
                )
            }
        },
        modifier = modifier
    )
    pending?.let { import ->
        ImportDialog(
            pending = import,
            onImport = { mode ->
                pending = null
                yourDataViewModel.onImportAction(import.uri, mode)
            },
            onDismiss = { pending = null }
        )
    }
    val copy = uiState.automaticCopy
    if (confirmingRestore && copy != null) {
        RestoreDialog(
            copy = copy,
            onRestore = {
                confirmingRestore = false
                // Exactly the copy the dialog showed, even if a newer one was saved meanwhile.
                yourDataViewModel.onRestoreCopyAction(Instant.ofEpochMilli(copy.madeAtEpochMillis))
            },
            onDismiss = { confirmingRestore = false }
        )
    }
}

/** The screen itself, without its view model. */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun YourDataContents(
    working: Boolean,
    automaticCopy: AutomaticCopyUiModel?,
    actions: YourDataActions,
    messages: @Composable () -> Unit,
    modifier: Modifier = Modifier
) {
    MessageLayout(
        message = messages,
        modifier = modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background),
        topBar = {
            TopAppBar(
                title = {
                    Text(
                        stringResource(R.string.your_data_title),
                        modifier = Modifier.semantics { heading() }
                    )
                },
                navigationIcon = {
                    IconButton(onClick = actions.onBack) {
                        Icon(
                            MigrelyIcons.Back,
                            contentDescription = stringResource(R.string.your_data_back)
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
            if (working) {
                val description = stringResource(R.string.your_data_working)
                LinearProgressIndicator(
                    modifier = Modifier
                        .fillMaxWidth()
                        .semantics {
                            contentDescription = description
                            liveRegion = LiveRegionMode.Polite
                        }
                )
            }
            Box(contentAlignment = Alignment.TopCenter, modifier = Modifier.fillMaxSize()) {
                PageScroll {
                    Column(
                        verticalArrangement = Arrangement.spacedBy(4.dp),
                        modifier = Modifier
                            .widthIn(max = CONTENT_MAX_WIDTH)
                            .fillMaxWidth()
                            .windowInsetsPadding(
                                MigrelyInsets.bars.only(
                                    WindowInsetsSides.Horizontal + WindowInsetsSides.Bottom
                                )
                            )
                            .pageScroll(rememberScrollState())
                            .padding(vertical = 8.dp)
                    ) {
                        ActionRow(
                            title = stringResource(R.string.your_data_export_backup),
                            summary = stringResource(R.string.your_data_export_backup_summary),
                            enabled = !working,
                            onClick = actions.onExportBackup
                        )
                        ActionRow(
                            title = stringResource(R.string.your_data_export_csv),
                            summary = stringResource(csvSummary()),
                            enabled = !working,
                            onClick = actions.onExportCsv
                        )
                        ActionRow(
                            title = stringResource(R.string.your_data_import),
                            summary = stringResource(R.string.your_data_import_summary),
                            enabled = !working,
                            onClick = actions.onImport
                        )
                        // Only when there is a copy: the undo of the last "Replace" (BRD D98).
                        if (automaticCopy != null) {
                            ActionRow(
                                title = stringResource(
                                    R.string.your_data_restore_copy,
                                    automaticCopy.madeAtText()
                                ),
                                summary = stringResource(R.string.your_data_restore_copy_summary),
                                enabled = !working,
                                onClick = actions.onRestoreCopy
                            )
                        }
                        Text(
                            text = stringResource(R.string.your_data_note),
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            modifier = Modifier.padding(horizontal = 16.dp, vertical = 12.dp)
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun ActionRow(title: String, summary: String, enabled: Boolean, onClick: () -> Unit) {
    Row(
        verticalAlignment = Alignment.CenterVertically,
        modifier = Modifier
            .fillMaxWidth()
            .heightIn(min = 56.dp)
            .clickable(enabled = enabled, role = Role.Button, onClick = onClick)
            .ownWords(title)
            .padding(horizontal = 16.dp, vertical = 12.dp)
    ) {
        Column(Modifier.weight(1f)) {
            Text(
                text = title,
                modifier = Modifier.wordsShownOnly(),
                style = MaterialTheme.typography.bodyLarge,
                color = if (enabled) {
                    MaterialTheme.colorScheme.onSurface
                } else {
                    MaterialTheme.colorScheme.onSurfaceVariant
                }
            )
            Text(
                text = summary,
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
    }
}

@Composable
private fun ImportDialog(
    pending: PendingImportUiModel,
    onImport: (ImportModePresentationModel) -> Unit,
    onDismiss: () -> Unit
) {
    MigrelyAlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(stringResource(R.string.your_data_confirm_title)) },
        text = {
            PageScroll {
                Column(
                    verticalArrangement = Arrangement.spacedBy(12.dp),
                    modifier = Modifier.pageScroll(rememberScrollState())
                ) {
                    Text(pending.summary.text())
                    if (pending.phoneHasRecords) {
                        Text(
                            stringResource(R.string.your_data_confirm_choice)
                        )
                    }
                }
            }
        },
        confirmButton = {
            if (pending.phoneHasRecords) {
                Row {
                    TextButton(onClick = { onImport(ImportModePresentationModel.Add) }) {
                        Text(stringResource(R.string.your_data_add))
                    }
                    // Replace swaps everything on the phone, so it reads as the destructive choice.
                    TextButton(
                        onClick = { onImport(ImportModePresentationModel.Replace) },
                        colors = ButtonDefaults.textButtonColors(
                            contentColor = MaterialTheme.colorScheme.error
                        )
                    ) {
                        Text(stringResource(R.string.your_data_replace))
                    }
                }
            } else {
                // With nothing on the phone, replacing and adding are the same.
                TextButton(onClick = { onImport(ImportModePresentationModel.Replace) }) {
                    Text(stringResource(R.string.your_data_import_confirm))
                }
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text(stringResource(R.string.your_data_cancel)) }
        }
    )
}

/** Shows what the copy holds before it takes the place of what the phone holds, as an import does. */
@Composable
private fun RestoreDialog(
    copy: AutomaticCopyUiModel,
    onRestore: () -> Unit,
    onDismiss: () -> Unit
) {
    MigrelyAlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(stringResource(R.string.your_data_restore_title, copy.madeAtText())) },
        text = {
            PageScroll {
                Column(
                    verticalArrangement = Arrangement.spacedBy(12.dp),
                    modifier = Modifier.pageScroll(rememberScrollState())
                ) {
                    Text(copy.summary.text())
                    Text(stringResource(R.string.your_data_restore_replaces))
                }
            }
        },
        confirmButton = {
            // Like Replace, it swaps everything on the phone.
            TextButton(
                onClick = onRestore,
                colors = ButtonDefaults.textButtonColors(
                    contentColor = MaterialTheme.colorScheme.error
                )
            ) {
                Text(stringResource(R.string.your_data_restore))
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text(stringResource(R.string.your_data_cancel)) }
        }
    )
}

/** When the copy was made, in the phone's own date and time format and zone. */
@Composable
private fun AutomaticCopyUiModel.madeAtText(): String {
    val locale = LocalConfiguration.current.locales[0]
    return remember(madeAtEpochMillis, locale) {
        dateForScreen(
            DateTimeFormatter.ofLocalizedDateTime(FormatStyle.MEDIUM, FormatStyle.SHORT)
                .withLocale(locale)
                .withZone(ZoneId.systemDefault())
                .format(Instant.ofEpochMilli(madeAtEpochMillis)),
            locale
        )
    }
}

@Composable
private fun BackupSummaryUiModel.text() = stringResource(
    R.string.your_data_confirm_holds,
    pluralStringResource(R.plurals.your_data_migraines, attacks, attacks),
    pluralStringResource(R.plurals.your_data_medications, medications, medications),
    pluralStringResource(R.plurals.your_data_marked_days, dayMarks, dayMarks)
)

@Composable
private fun YourDataMessageUiModel.text(): String = when (this) {
    YourDataMessageUiModel.BackupSaved -> stringResource(R.string.your_data_backup_saved)
    YourDataMessageUiModel.CsvSaved -> stringResource(R.string.your_data_csv_saved)
    is YourDataMessageUiModel.Replaced ->
        pluralStringResource(R.plurals.your_data_replaced, attacks, attacks)
    is YourDataMessageUiModel.Restored ->
        pluralStringResource(R.plurals.your_data_restored, attacks, attacks)
    is YourDataMessageUiModel.Added -> when {
        addedAttacks > 0 && skippedAttacks > 0 ->
            pluralStringResource(R.plurals.your_data_added, addedAttacks, addedAttacks) + " " +
                pluralStringResource(
                    R.plurals.your_data_already_here,
                    skippedAttacks,
                    skippedAttacks
                )
        addedAttacks > 0 -> pluralStringResource(
            R.plurals.your_data_added,
            addedAttacks,
            addedAttacks
        )
        addedOthers > 0 && skippedAttacks > 0 -> stringResource(R.string.your_data_added_others)
        // A file without migraines says nothing about them (QA #87).
        addedOthers > 0 -> stringResource(R.string.your_data_added_new_entries)
        else -> stringResource(R.string.your_data_nothing_new)
    }
    YourDataMessageUiModel.NotABackup -> stringResource(R.string.your_data_not_a_backup)
    YourDataMessageUiModel.Newer -> stringResource(R.string.your_data_newer)
    YourDataMessageUiModel.StorageFull -> stringResource(R.string.your_data_storage_full)
    YourDataMessageUiModel.SomethingWentWrong -> stringResource(
        R.string.your_data_something_went_wrong
    )
    YourDataMessageUiModel.NoFilePicker -> stringResource(R.string.your_data_no_file_picker)
}

private val PREVIEW_ACTIONS = YourDataActions({}, {}, {}, {}, {})

@Preview(name = "Your data")
@Composable
private fun YourDataPreview() {
    MigrelyTheme {
        YourDataContents(
            working = false,
            automaticCopy = null,
            actions = PREVIEW_ACTIONS,
            messages = {}
        )
    }
}

@Preview(name = "Your data, a copy to restore, light")
@Composable
private fun YourDataCopyPreview() {
    MigrelyTheme(dark = false) {
        YourDataContents(
            working = false,
            automaticCopy = AutomaticCopyUiModel(
                madeAtEpochMillis = 1_793_000_000_000L,
                summary = BackupSummaryUiModel(16, 2, 5)
            ),
            actions = PREVIEW_ACTIONS,
            messages = {}
        )
    }
}

@Preview(name = "Your data, working")
@Composable
private fun YourDataWorkingPreview() {
    MigrelyTheme {
        YourDataContents(
            working = true,
            automaticCopy = null,
            actions = PREVIEW_ACTIONS,
            messages = {}
        )
    }
}

/**
 * The CSV is English in every app language (BRD D309, EC-REP-25): in any other app language its row says so. The
 * resources decide, so a phone language Migrely lacks, which shows English, keeps the English summary.
 */
@Composable
private fun csvSummary(): Int = if (booleanResource(R.bool.your_data_csv_language_noted)) {
    R.string.your_data_export_csv_summary_in_english
} else {
    R.string.your_data_export_csv_summary
}
