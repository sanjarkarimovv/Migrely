package com.migrely.app.attack.domain.model

import java.time.Instant

sealed interface CreatePastAttackResultDomainModel {
    data class Created(val attackId: String) : CreatePastAttackResultDomainModel

    data class InFuture(val field: TimeFieldDomainModel) : CreatePastAttackResultDomainModel

    data object EndBeforeStart : CreatePastAttackResultDomainModel

    /**
     * Nothing was stored: the times from [requestedStart] to [requestedEnd] overlap [attacks], oldest first (BRD
     * EC-ATK-05, EC-ATK-15). "Merge them" sends them back; for an all-day migraine the screen never picked them (D308).
     */
    data class Overlaps(
        val requestedStart: Instant,
        val requestedEnd: Instant,
        val attacks: List<AttackRangeDomainModel>
    ) : CreatePastAttackResultDomainModel

    data object StorageFull : CreatePastAttackResultDomainModel

    data object Failed : CreatePastAttackResultDomainModel
}
