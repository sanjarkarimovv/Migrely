package com.migrely.app.review.domain.usecase

import com.migrely.app.architecture.domain.usecase.BackgroundExecutingUseCase
import com.migrely.app.coroutine.CoroutineContextProvider
import com.migrely.app.review.domain.model.LatestMigraineEndDomainModel
import com.migrely.app.review.domain.repository.GetEntryDaysRepository
import com.migrely.app.review.domain.repository.GetPreviousExitRepository
import com.migrely.app.review.domain.repository.GetReviewMarksRepository
import com.migrely.app.review.domain.repository.GetSessionSavedRepository
import com.migrely.app.review.domain.repository.GetTimeZoneRepository
import java.time.Duration
import java.time.Instant

/** The fewest dates with saved entries that ask without an ended migraine (BRD D306, EC-REV-17). */
internal const val TRIGGER_ENTRY_DAYS = 3

/** The least time between two requests (BRD D130). */
internal val REQUEST_GAP: Duration = Duration.ofDays(120)

/** The most requests ever made on one install, restored ones included (BRD D130, EC-REV-10). */
internal const val MAX_REQUESTS = 3

/**
 * Whether the app asks for a rating now (BRD §14.4, D130, D188, D306). Only when all hold, read in this order, the
 * cheap ones first (review M-1):
 * - it asked fewer than [MAX_REQUESTS] times, the last at least [REQUEST_GAP] ago;
 * - no paywall in the last 3 days, and no safety card or "15 or more days" notice in the last 3 days;
 * - it is 07:00 to before 22:00 on the phone's clock;
 * - nothing was saved, restored or imported since the app came to the foreground;
 * - the app's previous run did not end with a crash or an ANR;
 * - no migraine ended in the last 24 hours, and one has ended (trigger A), or entries were saved on
 *   [TRIGGER_ENTRY_DAYS] different dates (trigger B, read only without A);
 * - no attack is in progress. Asked last, so an attack started meanwhile is seen.
 *
 * Whatever cannot be read counts as no, and so does a mark dated after now.
 */
class ShouldRequestReviewUseCase(
    private val reviewCalmRules: ReviewCalmRules,
    private val getEntryDaysRepository: GetEntryDaysRepository,
    private val getPreviousExitRepository: GetPreviousExitRepository,
    private val getReviewMarksRepository: GetReviewMarksRepository,
    private val getSessionSavedRepository: GetSessionSavedRepository,
    private val getTimeZoneRepository: GetTimeZoneRepository,
    coroutineContextProvider: CoroutineContextProvider
) : BackgroundExecutingUseCase<Unit, Boolean>(coroutineContextProvider) {
    override fun executeInBackground(request: Unit): Boolean {
        val now = reviewCalmRules.now()
        return requestAllowed(now) &&
            reviewCalmRules.quietAfterPaywallAndSafetyCards(now) &&
            reviewCalmRules.daytime(now) &&
            !getSessionSavedRepository.savedThisSession() &&
            !getPreviousExitRepository.previousExitCrashed() &&
            triggeredAndCalm(now) &&
            reviewCalmRules.noAttackInProgress()
    }

    private fun triggeredAndCalm(now: Instant): Boolean {
        val end = reviewCalmRules.latestMigraineEnd()
        return reviewCalmRules.longSinceMigraineEnd(end, now) &&
            (end is LatestMigraineEndDomainModel.EndedAt || enoughEntryDays())
    }

    private fun enoughEntryDays(): Boolean =
        (getEntryDaysRepository.entryDays(getTimeZoneRepository.zone(), TRIGGER_ENTRY_DAYS) ?: 0) >=
            TRIGGER_ENTRY_DAYS

    private fun requestAllowed(now: Instant): Boolean {
        val marks = getReviewMarksRepository.reviewMarks()
        val last = marks.lastRequested
        return marks.requests < MAX_REQUESTS &&
            (last == null || Duration.between(last, now) >= REQUEST_GAP)
    }
}
