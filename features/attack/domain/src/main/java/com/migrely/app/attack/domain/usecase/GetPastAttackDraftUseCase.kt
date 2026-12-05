package com.migrely.app.attack.domain.usecase

import com.migrely.app.architecture.domain.usecase.BackgroundExecutingUseCase
import com.migrely.app.attack.domain.model.PastAttackDraftDomainModel
import com.migrely.app.attack.domain.repository.GetCurrentTimeRepository
import com.migrely.app.coroutine.CoroutineContextProvider
import java.time.LocalDate

/**
 * The times a new past attack starts with, in the device's zone (BRD D26, D30, [UsualPastTimes]). The request is the
 * day chosen in History, or null. The draft also says how late an all-day migraine may be: yesterday (BRD D308 (3)).
 */
class GetPastAttackDraftUseCase(
    private val getCurrentTimeRepository: GetCurrentTimeRepository,
    coroutineContextProvider: CoroutineContextProvider
) : BackgroundExecutingUseCase<LocalDate?, PastAttackDraftDomainModel>(coroutineContextProvider) {
    override fun executeInBackground(request: LocalDate?): PastAttackDraftDomainModel {
        val now = getCurrentTimeRepository.currentTime()
        val times = UsualPastTimes.of(request, now.instant, now.zone)
        return PastAttackDraftDomainModel(
            start = times.start,
            end = times.endInclusive,
            zone = now.zone,
            latestAllDayDate = now.instant.atZone(now.zone).toLocalDate().minusDays(1)
        )
    }
}
