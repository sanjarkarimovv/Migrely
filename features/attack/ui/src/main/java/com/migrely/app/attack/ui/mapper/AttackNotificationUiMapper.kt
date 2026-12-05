package com.migrely.app.attack.ui.mapper

import com.migrely.app.architecture.ui.notification.mapper.NotificationUiMapper
import com.migrely.app.architecture.ui.notification.model.UiNotification
import com.migrely.app.attack.presentation.model.AttackDetailsPresentationNotification
import com.migrely.app.attack.presentation.model.IntensityPointPresentationModel
import com.migrely.app.attack.presentation.model.TimeRejectionPresentationModel
import com.migrely.app.attack.presentation.model.TimesUndoPresentationModel
import com.migrely.app.attack.ui.model.AttackDetailsEventUiModel
import com.migrely.app.attack.ui.model.AttackMessageUiModel
import com.migrely.app.attack.ui.model.IntensityPointUiModel
import com.migrely.app.attack.ui.model.TimeErrorReasonUiModel
import com.migrely.app.attack.ui.model.TimeErrorUiModel
import com.migrely.app.attack.ui.model.TimesUndoUiModel
import com.migrely.app.attack.ui.notification.AttackDetailsEventPresenter

class AttackNotificationUiMapper(
    private val attackDetailsEventPresenter: AttackDetailsEventPresenter,
    private val timeFieldUiMapper: TimeFieldUiMapper,
    private val attackRangeUiMapper: AttackRangeUiMapper,
    private val attackIntakeUiMapper: AttackIntakeUiMapper
) : NotificationUiMapper<AttackDetailsPresentationNotification> {
    override fun toUi(notification: AttackDetailsPresentationNotification): UiNotification {
        val event = when (notification) {
            is AttackDetailsPresentationNotification.TimeRejected ->
                AttackDetailsEventUiModel.TimeRejected(
                    TimeErrorUiModel(
                        timeFieldUiMapper
                            .toUi(notification.field),
                        reasonOf(notification.reason)
                    )
                )

            // The pickers keep times inside the attack, so a rejected entry only follows a race; say so briefly.
            is AttackDetailsPresentationNotification.PointRejected ->
                AttackDetailsEventUiModel.Message(AttackMessageUiModel.PointOutsideAttack)

            is AttackDetailsPresentationNotification.PointsRemovedByTimeChange ->
                AttackDetailsEventUiModel.Message(
                    AttackMessageUiModel.PointsRemovedByTimeChange(timesUndoOf(notification.undo))
                )

            is AttackDetailsPresentationNotification.TimesChanged ->
                AttackDetailsEventUiModel.Message(
                    AttackMessageUiModel.TimesChanged(timesUndoOf(notification.undo))
                )

            is AttackDetailsPresentationNotification.PointRemoved ->
                AttackDetailsEventUiModel.Message(
                    AttackMessageUiModel.PointRemoved(
                        notification.attackId,
                        pointOf(notification.point)
                    )
                )

            is AttackDetailsPresentationNotification.IntakeRemoved ->
                AttackDetailsEventUiModel.Message(
                    AttackMessageUiModel.IntakeRemoved(
                        notification.attackId,
                        attackIntakeUiMapper.toUi(notification.intake)
                    )
                )

            AttackDetailsPresentationNotification.FirstMaximumRecorded ->
                AttackDetailsEventUiModel.FirstMaximumRecorded
            AttackDetailsPresentationNotification.TagLimitReached ->
                AttackDetailsEventUiModel.Message(AttackMessageUiModel.TagLimitReached)

            AttackDetailsPresentationNotification.AttacksMerged ->
                AttackDetailsEventUiModel.Message(AttackMessageUiModel.AttacksMerged)

            AttackDetailsPresentationNotification.Undone ->
                AttackDetailsEventUiModel.Message(AttackMessageUiModel.Undone)
            AttackDetailsPresentationNotification.UndoNotPossible ->
                AttackDetailsEventUiModel.Message(AttackMessageUiModel.UndoNotPossible)

            AttackDetailsPresentationNotification.Saved -> AttackDetailsEventUiModel.Saved

            AttackDetailsPresentationNotification.StorageFull ->
                AttackDetailsEventUiModel.Message(AttackMessageUiModel.StorageFull)

            AttackDetailsPresentationNotification.SomethingWentWrong ->
                AttackDetailsEventUiModel.Message(AttackMessageUiModel.SomethingWentWrong)
        }
        return UiNotification { attackDetailsEventPresenter.show(event) }
    }

    private fun reasonOf(reason: TimeRejectionPresentationModel): TimeErrorReasonUiModel = when (
        reason
    ) {
        TimeRejectionPresentationModel.InFuture -> TimeErrorReasonUiModel.InFuture
        TimeRejectionPresentationModel.EndBeforeStart -> TimeErrorReasonUiModel.EndBeforeStart
        is TimeRejectionPresentationModel.Overlaps -> TimeErrorReasonUiModel.Overlaps(
            attacks = reason.attacks.map(attackRangeUiMapper::toUi),
            requestedStartEpochMillis = reason.requestedStart.toEpochMilli(),
            requestedEndEpochMillis = reason.requestedEnd?.toEpochMilli(),
            mergeable = reason.mergeable
        )
    }

    private fun timesUndoOf(undo: TimesUndoPresentationModel) = TimesUndoUiModel(
        attackId = undo.attackId,
        startEpochMillis = undo.start.toEpochMilli(),
        endEpochMillis = undo.end?.toEpochMilli(),
        removedPoints = undo.removedPoints.map(::pointOf)
    )

    private fun pointOf(point: IntensityPointPresentationModel) =
        IntensityPointUiModel(point.at.toEpochMilli(), point.value)
}
