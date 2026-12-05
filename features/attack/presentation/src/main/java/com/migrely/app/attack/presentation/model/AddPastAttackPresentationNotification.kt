package com.migrely.app.attack.presentation.model

import com.migrely.app.architecture.presentation.notification.PresentationNotification
import java.time.Instant

sealed interface AddPastAttackPresentationNotification : PresentationNotification {
    /** Shown inline under [field] (BRD EC-ATK-03). */
    data class InFuture(val field: TimeFieldPresentationModel) :
        AddPastAttackPresentationNotification

    /** Shown inline under the end (BRD EC-ATK-04). */
    data object EndBeforeStart : AddPastAttackPresentationNotification

    /**
     * Nothing was stored; the card names [attacks], oldest first (BRD EC-ATK-05, EC-ATK-15). "Merge them" sends back
     * [requestedStart] and [requestedEnd], the refused times, which for "All day" the screen never picked (D308).
     */
    data class Overlaps(
        val attacks: List<AttackRangePresentationModel>,
        val requestedStart: Instant,
        val requestedEnd: Instant
    ) : AddPastAttackPresentationNotification

    /** "All day" was turned off: the usual times of its date take over (BRD D26, D30, D308). */
    data class UsualTimes(val start: Instant, val end: Instant) :
        AddPastAttackPresentationNotification

    data object StorageFull : AddPastAttackPresentationNotification

    data object SomethingWentWrong : AddPastAttackPresentationNotification
}
