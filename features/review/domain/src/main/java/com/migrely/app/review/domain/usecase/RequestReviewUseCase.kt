package com.migrely.app.review.domain.usecase

import com.migrely.app.architecture.domain.usecase.BackgroundExecutingUseCase
import com.migrely.app.coroutine.CoroutineContextProvider
import com.migrely.app.review.domain.model.ReviewFlowResultDomainModel
import com.migrely.app.review.domain.repository.GetCurrentTimeRepository
import com.migrely.app.review.domain.repository.LaunchReviewFlowRepository
import com.migrely.app.review.domain.repository.MarkReviewRequestedRepository

/**
 * Opens the flow Google Play prepared and, when it completes, counts the request with the time it ended (BRD D131).
 * Just before opening, it checks the calm rules again: no attack started, no paywall, safety card or notice appeared,
 * no migraine ended in the last 24 hours and it has not turned 22:00 while Google Play prepared (BRD D130, D188, D306,
 * design D3); then nothing opens or counts. A flow Google Play cannot run counts as nothing. Answers whether it
 * completed.
 */
class RequestReviewUseCase(
    private val reviewCalmRules: ReviewCalmRules,
    private val launchReviewFlowRepository: LaunchReviewFlowRepository,
    private val markReviewRequestedRepository: MarkReviewRequestedRepository,
    private val getCurrentTimeRepository: GetCurrentTimeRepository,
    coroutineContextProvider: CoroutineContextProvider
) : BackgroundExecutingUseCase<Unit, Boolean>(coroutineContextProvider) {
    override fun executeInBackground(request: Unit): Boolean {
        if (!reviewCalmRules.stillCalm()) return false
        val completed = launchReviewFlowRepository.launchReviewFlow() ==
            ReviewFlowResultDomainModel.Completed
        if (completed) {
            markReviewRequestedRepository.markReviewRequested(getCurrentTimeRepository.now())
        }
        return completed
    }
}
