package com.migrely.app.attack.domain.usecase

import com.migrely.app.attack.domain.model.AttackDetailsDomainModel
import com.migrely.app.attack.domain.model.AttackRangeDomainModel
import com.migrely.app.attack.domain.model.IntensityPointDomainModel
import com.migrely.app.attack.domain.model.TimeFieldDomainModel
import com.migrely.app.attack.domain.model.WriteResultDomainModel
import com.migrely.app.attack.domain.repository.FindOverlappingAttacksRepository
import com.migrely.app.attack.domain.repository.UpdateAttackTimesRepository
import com.migrely.app.attack.domain.usecase.AttackTimesPlacer.Placement
import java.time.Instant

/**
 * Gives a stored attack new times (BRD EC-ATK-03, EC-ATK-04): a start after now, an end beyond the clock tolerance or
 * an end not after the start is refused. Times may not overlap other attacks, which are named (EC-ATK-05, EC-ATK-15);
 * an overlap under a minute snaps (EC-ATK-18). Pain entries left outside the new times are removed in the same write
 * and returned, so the change can be undone (EC-ATK-09). Shared by a time edit and the "All day" switch (BRD D308).
 */
internal class AttackTimesWriter(
    findOverlappingAttacksRepository: FindOverlappingAttacksRepository,
    private val updateAttackTimesRepository: UpdateAttackTimesRepository
) {
    private val placer = AttackTimesPlacer(findOverlappingAttacksRepository)

    /** [end] is null only for an attack in progress; [snaps] is false for a whole day ([AttackTimesPlacer]). */
    fun write(
        attack: AttackDetailsDomainModel,
        start: Instant,
        end: Instant?,
        now: Instant,
        snaps: Boolean = true
    ): Outcome {
        val latestAllowed = now.plus(CLOCK_TOLERANCE)
        when {
            // The tolerance is for ends only: an attack cannot have started later than now (QA #89).
            start.isAfter(now) -> return Outcome.InFuture(TimeFieldDomainModel.Start)
            end != null && end.isAfter(latestAllowed) ->
                return Outcome.InFuture(TimeFieldDomainModel.End)

            end != null && !end.isAfter(start) -> return Outcome.EndBeforeStart
        }
        val times = when (
            val placement = placer.place(attack.id, AttackRangeDomainModel(start, end), now, snaps)
        ) {
            is Placement.Free -> placement.times
            is Placement.Overlapping ->
                return Outcome.Overlaps(placement.attacks.map(AttackDetailsDomainModel::range))

            Placement.EndNotAfterStart -> return Outcome.EndBeforeStart
            Placement.Failed -> return Outcome.Failed
        }
        val placedEnd = times.end
        val removedPoints = attack.intensityPoints.filter { point ->
            point.at.isBefore(times.start) || (placedEnd != null && point.at.isAfter(placedEnd))
        }
        return when (
            updateAttackTimesRepository.updateAttackTimes(
                attack.id,
                times.start,
                placedEnd,
                removedPoints
            )
        ) {
            WriteResultDomainModel.Written -> Outcome.Written(removedPoints)
            WriteResultDomainModel.StorageFull -> Outcome.StorageFull
            WriteResultDomainModel.Failed -> Outcome.Failed
        }
    }

    sealed interface Outcome {
        /** Stored; [removedPoints] were left outside the new times. */
        data class Written(val removedPoints: List<IntensityPointDomainModel>) : Outcome

        data class InFuture(val field: TimeFieldDomainModel) : Outcome

        data object EndBeforeStart : Outcome

        /** The times overlap [attacks], oldest first. */
        data class Overlaps(val attacks: List<AttackRangeDomainModel>) : Outcome

        data object StorageFull : Outcome

        data object Failed : Outcome
    }
}
