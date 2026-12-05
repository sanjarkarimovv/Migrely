package com.migrely.app.attack.ui.model

/** What the add screen's notifications ask it to show: a problem with the times, a message, or new times. */
sealed interface AddPastAttackEventUiModel {
    data class Problem(val problem: PastAttackProblemUiModel) : AddPastAttackEventUiModel

    data class Message(val message: AttackMessageUiModel) : AddPastAttackEventUiModel

    /** "All day" went off: the usual times of its date take over (BRD D30, D308). */
    data class UsualTimes(val startEpochMillis: Long, val endEpochMillis: Long) :
        AddPastAttackEventUiModel
}
