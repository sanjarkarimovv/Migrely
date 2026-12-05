package com.migrely.app.attack.domain.model

import java.time.Instant

sealed interface ChangeAllDayResultDomainModel {
    /**
     * Stored. The real times are overwritten, so [previousStart], [previousEnd] and [removedPoints], the pain entries
     * left outside the new times (EC-ATK-09), allow an undo (BRD D308 (9), EC-ATK-35).
     */
    data class Changed(
        val previousStart: Instant,
        val previousEnd: Instant?,
        val removedPoints: List<IntensityPointDomainModel>
    ) : ChangeAllDayResultDomainModel

    /** The attack already is what was asked, or is in progress: nothing was written (EC-ATK-37). */
    data object Unchanged : ChangeAllDayResultDomainModel

    /** The date is today or later, which is not over yet (BRD D308 (3), EC-ATK-26). */
    data object NotYet : ChangeAllDayResultDomainModel

    /**
     * Nothing was stored: the [requested] times overlap [attacks], oldest first (EC-ATK-28, EC-ATK-37). [mergeable] is
     * false for a new date, which is only changed again: a merge would keep the old date and every day in between
     * (lead decision on change 69 review, option (a)).
     */
    data class Overlaps(
        val requested: AttackRangeDomainModel,
        val attacks: List<AttackRangeDomainModel>,
        val mergeable: Boolean = true
    ) : ChangeAllDayResultDomainModel

    data object NotFound : ChangeAllDayResultDomainModel

    data object StorageFull : ChangeAllDayResultDomainModel

    data object Failed : ChangeAllDayResultDomainModel
}
