package com.migrely.app.attack.domain.usecase

import com.migrely.app.architecture.domain.usecase.BackgroundExecutingUseCase
import com.migrely.app.attack.domain.model.AttackDetailsDomainModel
import com.migrely.app.attack.domain.model.AttackRangeDomainModel
import com.migrely.app.attack.domain.model.CreatePastAttackRequestDomainModel
import com.migrely.app.attack.domain.model.CreatePastAttackResultDomainModel
import com.migrely.app.attack.domain.model.CurrentTimeDomainModel
import com.migrely.app.attack.domain.model.OverlapLookupResultDomainModel
import com.migrely.app.attack.domain.model.StorePastAttackResultDomainModel
import com.migrely.app.attack.domain.model.TimeFieldDomainModel
import com.migrely.app.attack.domain.repository.FindOverlappingAttacksRepository
import com.migrely.app.attack.domain.repository.GetCurrentTimeRepository
import com.migrely.app.attack.domain.repository.StorePastAttackRepository
import com.migrely.app.attack.domain.usecase.AttackTimesPlacer.Placement
import com.migrely.app.attackdays.domain.AllDay
import com.migrely.app.coroutine.CoroutineContextProvider
import java.time.Instant

/**
 * Adds an attack that has already ended (BRD ATK-F3), in the device's zone. A start after now, an end more than
 * [CLOCK_TOLERANCE] after now and an end not after the start are refused (EC-ATK-03, EC-ATK-04, QA #89). An all-day
 * migraine is the whole of a date before today (BRD D308 (1), (3)). Overlapping attacks are named, not stored (EC-ATK-05,
 * EC-ATK-15); merging them is [MergeAttacksUseCase].
 */
class CreatePastAttackUseCase(
    private val getCurrentTimeRepository: GetCurrentTimeRepository,
    findOverlappingAttacksRepository: FindOverlappingAttacksRepository,
    private val storePastAttackRepository: StorePastAttackRepository,
    coroutineContextProvider: CoroutineContextProvider
) : BackgroundExecutingUseCase<
    CreatePastAttackRequestDomainModel,
    CreatePastAttackResultDomainModel
    >(coroutineContextProvider) {
    private val placer = AttackTimesPlacer(findOverlappingAttacksRepository)

    override fun executeInBackground(
        request: CreatePastAttackRequestDomainModel
    ): CreatePastAttackResultDomainModel {
        val now = getCurrentTimeRepository.currentTime()
        // Today is not over, even in its last minutes that the clock tolerance would let through (BRD D308 (3)).
        val times = requestedTimes(request, now)
            ?: return CreatePastAttackResultDomainModel.InFuture(TimeFieldDomainModel.End)
        val start = times.start
        val requestedEnd = times.endInclusive
        val requested = AttackRangeDomainModel(start, requestedEnd)
        val latestAllowed = now.instant.plus(CLOCK_TOLERANCE)
        when {
            start.isAfter(now.instant) ->
                return CreatePastAttackResultDomainModel.InFuture(TimeFieldDomainModel.Start)

            requestedEnd.isAfter(latestAllowed) ->
                return CreatePastAttackResultDomainModel.InFuture(TimeFieldDomainModel.End)

            !requestedEnd.isAfter(start) ->
                return CreatePastAttackResultDomainModel.EndBeforeStart
        }
        val snaps = request is CreatePastAttackRequestDomainModel.Timed
        val placed = when (val placement = placer.place(null, requested, now.instant, snaps)) {
            is Placement.Free -> placement.times
            is Placement.Overlapping -> return overlaps(times, placement.attacks)
            Placement.EndNotAfterStart -> return CreatePastAttackResultDomainModel.EndBeforeStart
            Placement.Failed -> return CreatePastAttackResultDomainModel.Failed
        }
        val end = placed.end ?: requestedEnd
        return when (
            val stored = storePastAttackRepository.storePastAttack(placed.start, now.zone, end)
        ) {
            is StorePastAttackResultDomainModel.Stored ->
                CreatePastAttackResultDomainModel.Created(stored.attackId)

            // Another attack was written in between, for example by a second tap (EC-ATK-17).
            StorePastAttackResultDomainModel.Overlapping -> overlapsNow(times, placed, now.instant)
            StorePastAttackResultDomainModel.StorageFull ->
                CreatePastAttackResultDomainModel.StorageFull

            StorePastAttackResultDomainModel.Failed -> CreatePastAttackResultDomainModel.Failed
        }
    }

    /** The times asked for, or null for an all-day date that is not over yet. */
    private fun requestedTimes(
        request: CreatePastAttackRequestDomainModel,
        now: CurrentTimeDomainModel
    ): ClosedRange<Instant>? = when (request) {
        is CreatePastAttackRequestDomainModel.Timed -> request.start..request.end
        is CreatePastAttackRequestDomainModel.AllDay ->
            if (request.date.isBefore(now.instant.atZone(now.zone).toLocalDate())) {
                AllDay.range(request.date, now.zone)
            } else {
                null
            }
    }

    private fun overlapsNow(
        requested: ClosedRange<Instant>,
        times: AttackRangeDomainModel,
        now: Instant
    ) = when (val lookup = placer.lookUp(null, times, now)) {
        is OverlapLookupResultDomainModel.Found -> overlaps(requested, lookup.attacks)
        OverlapLookupResultDomainModel.None,
        OverlapLookupResultDomainModel.Failed -> CreatePastAttackResultDomainModel.Failed
    }

    private fun overlaps(requested: ClosedRange<Instant>, attacks: List<AttackDetailsDomainModel>) =
        CreatePastAttackResultDomainModel.Overlaps(
            requestedStart = requested.start,
            requestedEnd = requested.endInclusive,
            attacks = attacks.map(AttackDetailsDomainModel::range)
        )
}
