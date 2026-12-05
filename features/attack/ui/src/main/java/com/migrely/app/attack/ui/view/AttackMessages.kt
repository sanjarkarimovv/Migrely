package com.migrely.app.attack.ui.view

import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.pluralStringResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.Dp
import com.migrely.app.attack.ui.R
import com.migrely.app.attack.ui.mapper.AttackMessageBehaviourUiMapper
import com.migrely.app.attack.ui.model.AttackMessageUiModel
import com.migrely.app.attack.ui.model.ShownAttackMessageUiModel
import com.migrely.app.attack.ui.model.TimesUndoUiModel
import com.migrely.app.designsystem.snackbar.MESSAGE_OFFSET_BELOW_TOP_BAR
import com.migrely.app.designsystem.snackbar.MigrelySnackbar
import com.migrely.app.designsystem.snackbar.MigrelySnackbarHost
import com.migrely.app.designsystem.snackbar.SnackbarAction
import com.migrely.app.designsystem.snackbar.messageTimeoutMillis
import com.migrely.app.designsystem.snackbar.rememberMessageCountdown
import com.migrely.app.designsystem.snackbar.rememberMessageTimeLeft

/**
 * The details screen's messages, following the home screen's pattern (profile section 10): the newest message replaces
 * the one on screen, its duration stretches to the user's "Time to take action", and its countdown pauses while focus
 * holds it and survives a rotation (BRD EC-UX-16, D182). With [announcePolitely] an error waits for what TalkBack is
 * saying, such as the safety card; a message that replaces another switches at once on every screen now (BRD D178 (5)).
 * [onMessageBottomChanged] tells where the message ends (BRD D165 (1), (3)).
 */
@Suppress("LongParameterList")
@Composable
internal fun AttackMessages(
    shown: ShownAttackMessageUiModel?,
    behaviourMapper: AttackMessageBehaviourUiMapper,
    reduceMotion: Boolean,
    isShown: (ShownAttackMessageUiModel) -> Boolean,
    onClear: (ShownAttackMessageUiModel) -> Unit,
    onUndoTimes: (TimesUndoUiModel) -> Unit,
    onUndoPoint: (AttackMessageUiModel.PointRemoved) -> Unit,
    onUndoIntake: (AttackMessageUiModel.IntakeRemoved) -> Unit = {},
    announcePolitely: Boolean = false,
    onMessageBottomChanged: (Dp) -> Unit = {},
    modifier: Modifier = Modifier
) {
    val currentOnClear by rememberUpdatedState(onClear)
    // Undo acts only while its message is still on screen, read from the state itself at tap time, so two taps in
    // one frame or a tap on a message fading out cannot undo twice.
    val currentIsShown by rememberUpdatedState(isShown)

    val shownBehaviour = shown?.let { behaviourMapper.toUi(it.message) }
    val countdown = rememberMessageCountdown(
        message = shown,
        timeoutMillis = messageTimeoutMillis(shownBehaviour?.baseDurationMillis),
        // Each Undo here counts its ceiling from when it could be seen.
        undoActionWallMillis = shown?.shownAtEpochMillis?.takeIf {
            shownBehaviour?.hasUndo == true
        },
        onExpired = { shown?.let(currentOnClear) }
    )

    MigrelySnackbarHost(
        message = shown?.takeUnless { countdown.isOver },
        reduceMotion = reduceMotion,
        modifier = modifier,
        topOffset = MESSAGE_OFFSET_BELOW_TOP_BAR,
        onMessageBottomChanged = onMessageBottomChanged,
        countdown = countdown
    ) { visible ->
        val behaviour = behaviourMapper.toUi(visible.message)
        val message = visible.message

        // Undo acts once, and only while its message is on screen.
        fun undoTimes(undo: TimesUndoUiModel) {
            if (currentIsShown(visible)) {
                currentOnClear(visible)
                onUndoTimes(undo)
            }
        }
        val action = when (message) {
            is AttackMessageUiModel.PointsRemovedByTimeChange ->
                undoTimesAction { undoTimes(message.undo) }

            // The same Undo, for an "All day" change that removed no pain entry (BRD D308 (9)).
            is AttackMessageUiModel.TimesChanged -> undoTimesAction { undoTimes(message.undo) }

            is AttackMessageUiModel.PointRemoved -> SnackbarAction(
                label = stringResource(R.string.attack_snackbar_undo),
                spokenLabel = stringResource(R.string.snackbar_undo_point_description),
                onClick = {
                    if (currentIsShown(visible)) {
                        currentOnClear(visible)
                        onUndoPoint(message)
                    }
                }
            )

            is AttackMessageUiModel.IntakeRemoved -> SnackbarAction(
                label = stringResource(R.string.attack_snackbar_undo),
                spokenLabel = stringResource(R.string.snackbar_undo_intake_description),
                onClick = {
                    if (currentIsShown(visible)) {
                        currentOnClear(visible)
                        onUndoIntake(message)
                    }
                }
            )

            else -> null
        }
        MigrelySnackbar(
            text = messageText(message),
            tone = behaviour.tone,
            action = action,
            baseDurationMillis = behaviour.baseDurationMillis,
            dismissLabel = stringResource(R.string.attack_snackbar_dismiss),
            onDismiss = { currentOnClear(visible) },
            timeLeft = if (!reduceMotion &&
                behaviour.hasUndo
            ) {
                rememberMessageTimeLeft()
            } else {
                null
            },
            announcePolitely = announcePolitely
        )
    }
}

@Composable
private fun undoTimesAction(onClick: () -> Unit) = SnackbarAction(
    label = stringResource(R.string.attack_snackbar_undo),
    spokenLabel = stringResource(R.string.snackbar_undo_times_description),
    onClick = onClick
)

@Composable
private fun messageText(message: AttackMessageUiModel): String = when (message) {
    is AttackMessageUiModel.PointsRemovedByTimeChange -> pluralStringResource(
        R.plurals.message_points_removed,
        message.undo.removedPoints.size,
        message.undo.removedPoints.size
    )

    is AttackMessageUiModel.TimesChanged -> stringResource(R.string.message_time_changed)
    is AttackMessageUiModel.PointRemoved -> stringResource(R.string.message_point_removed)
    is AttackMessageUiModel.IntakeRemoved -> stringResource(R.string.message_intake_removed)
    AttackMessageUiModel.PointOutsideAttack -> stringResource(R.string.message_point_outside)
    AttackMessageUiModel.TagLimitReached -> stringResource(R.string.message_tag_limit)
    AttackMessageUiModel.AttacksMerged -> stringResource(R.string.message_attacks_merged)
    AttackMessageUiModel.Undone -> stringResource(R.string.attack_message_undone)
    AttackMessageUiModel.UndoNotPossible -> stringResource(
        R.string.attack_message_undo_not_possible
    )
    AttackMessageUiModel.Saved -> stringResource(R.string.attack_message_saved)
    AttackMessageUiModel.StorageFull -> stringResource(R.string.attack_message_storage_full)
    AttackMessageUiModel.SomethingWentWrong -> stringResource(R.string.attack_message_generic)
}
