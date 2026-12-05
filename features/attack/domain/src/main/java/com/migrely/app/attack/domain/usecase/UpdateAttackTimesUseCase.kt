package com.migrely.app.attack.domain.usecase

import com.migrely.app.architecture.domain.usecase.BackgroundExecutingUseCase
import com.migrely.app.attack.domain.model.AttackDetailsLookupResultDomainModel
import com.migrely.app.attack.domain.model.UpdateAttackTimesRequestDomainModel
import com.migrely.app.attack.domain.model.UpdateAttackTimesResultDomainModel
import com.migrely.app.attack.domain.repository.FindOverlappingAttacksRepository
import com.migrely.app.attack.domain.repository.GetAttackDetailsRepository
import com.migrely.app.attack.domain.repository.GetCurrentTimeRepository
import com.migrely.app.attack.domain.repository.UpdateAttackTimesRepository
import com.migrely.app.attack.domain.usecase.AttackTimesWriter.Outcome
import com.migrely.app.coroutine.CoroutineContextProvider

/**
 * Sets an attack's start and end by the rules of [AttackTimesWriter]. The end of an attack in progress stays empty.
 * Overlapping attacks are named so they can be merged with [MergeAttacksUseCase].
 */
class UpdateAttackTimesUseCase(
    private val getAttackDetailsRepository: GetAttackDetailsRepository,
    private val getCurrentTimeRepository: GetCurrentTimeRepository,
    findOverlappingAttacksRepository: FindOverlappingAttacksRepository,
    updateAttackTimesRepository: UpdateAttackTimesRepository,
    coroutineContextProvider: CoroutineContextProvider
) : BackgroundExecutingUseCase<
    UpdateAttackTimesRequestDomainModel,
    UpdateAttackTimesResultDomainModel
    >(coroutineContextProvider) {
    private val writer =
        AttackTimesWriter(findOverlappingAttacksRepository, updateAttackTimesRepository)

    override fun executeInBackground(
        request: UpdateAttackTimesRequestDomainModel
    ): UpdateAttackTimesResultDomainModel {
        val attack = when (
            val lookup = getAttackDetailsRepository.attackDetails(
                request.attackId
            )
        ) {
            is AttackDetailsLookupResultDomainModel.Found -> lookup.details
            AttackDetailsLookupResultDomainModel.NotFound ->
                return UpdateAttackTimesResultDomainModel.NotFound
            AttackDetailsLookupResultDomainModel.Failed ->
                return UpdateAttackTimesResultDomainModel.Failed
        }
        val now = getCurrentTimeRepository.currentTime().instant
        val end = if (attack.isInProgress) null else request.end ?: attack.end
        return when (val outcome = writer.write(attack, request.start, end, now)) {
            is Outcome.Written -> UpdateAttackTimesResultDomainModel.Updated(
                previousStart = attack.start,
                previousEnd = attack.end,
                removedPoints = outcome.removedPoints
            )

            is Outcome.InFuture -> UpdateAttackTimesResultDomainModel.InFuture(outcome.field)
            Outcome.EndBeforeStart -> UpdateAttackTimesResultDomainModel.EndBeforeStart
            is Outcome.Overlaps -> UpdateAttackTimesResultDomainModel.Overlaps(outcome.attacks)
            Outcome.StorageFull -> UpdateAttackTimesResultDomainModel.StorageFull
            Outcome.Failed -> UpdateAttackTimesResultDomainModel.Failed
        }
    }
}
