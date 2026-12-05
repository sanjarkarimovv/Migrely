package com.migrely.app.review.domain.usecase

import com.migrely.app.review.domain.model.LastSafetyCardDomainModel
import com.migrely.app.review.domain.model.LatestMigraineEndDomainModel
import com.migrely.app.review.domain.repository.GetAttackInProgressRepository
import com.migrely.app.review.domain.repository.GetCurrentTimeRepository
import com.migrely.app.review.domain.repository.GetLastPaywallShownRepository
import com.migrely.app.review.domain.repository.GetLastSafetyCardShownRepository
import com.migrely.app.review.domain.repository.GetLatestMigraineEndRepository
import com.migrely.app.review.domain.repository.GetTimeZoneRepository
import java.time.Duration
import java.time.Instant
import java.time.LocalTime

/** The least time between a paywall that showed itself and a request, so they never follow each other (BRD D130). */
internal val PAYWALL_GAP: Duration = Duration.ofDays(3)

/** The least time between a safety card or the "15 or more days" notice appearing and a request (BRD D188, D306). */
internal val SAFETY_CARD_GAP: Duration = Duration.ofDays(3)

/** The least time between a migraine's logged end and a request, in real hours (BRD D306, EC-REV-15, EC-REV-16). */
internal val MIGRAINE_END_GAP: Duration = Duration.ofHours(24)

/** The local times a request may start: from [ASK_FROM] included to [ASK_UNTIL] excluded (BRD D306, EC-REV-20). */
internal val ASK_FROM: LocalTime = LocalTime.of(7, 0)
internal val ASK_UNTIL: LocalTime = LocalTime.of(22, 0)

/**
 * The calm rules a request is checked against both when home settles and again just before Google Play's flow opens
 * (BRD D130, D188, D306, design D3). A mark dated after now, as a clock moved back leaves it, counts as recent until the
 * clock passes it, and whatever cannot be read counts as no.
 */
@Suppress("LongParameterList")
class ReviewCalmRules(
    private val getLastPaywallShownRepository: GetLastPaywallShownRepository,
    private val getLastSafetyCardShownRepository: GetLastSafetyCardShownRepository,
    private val getLatestMigraineEndRepository: GetLatestMigraineEndRepository,
    private val getAttackInProgressRepository: GetAttackInProgressRepository,
    private val getCurrentTimeRepository: GetCurrentTimeRepository,
    private val getTimeZoneRepository: GetTimeZoneRepository
) {
    fun now(): Instant = getCurrentTimeRepository.now()

    /** No paywall showed itself, and no safety card or notice appeared, in the last 3 days. Paywall first: cheaper. */
    fun quietAfterPaywallAndSafetyCards(now: Instant): Boolean =
        longSince(getLastPaywallShownRepository.lastPaywallShown(), now, PAYWALL_GAP) &&
            longSinceSafetyCard(getLastSafetyCardShownRepository.lastSafetyCardShown(), now)

    /** 07:00 to before 22:00 on the phone's clock, in its current zone (EC-REV-20). */
    fun daytime(now: Instant): Boolean {
        val time = now.atZone(getTimeZoneRepository.zone()).toLocalTime()
        return !time.isBefore(ASK_FROM) && time.isBefore(ASK_UNTIL)
    }

    fun latestMigraineEnd(): LatestMigraineEndDomainModel =
        getLatestMigraineEndRepository.latestMigraineEnd()

    /** No migraine ended in the last 24 hours, and the migraines could be read (EC-REV-15, EC-REV-16, EC-REV-23). */
    fun longSinceMigraineEnd(end: LatestMigraineEndDomainModel, now: Instant): Boolean =
        when (end) {
            LatestMigraineEndDomainModel.None -> true
            is LatestMigraineEndDomainModel.EndedAt -> longSince(end.at, now, MIGRAINE_END_GAP)
            LatestMigraineEndDomainModel.Unknown -> false
        }

    /** Read last, so an attack started meanwhile is seen (EC-REV-01). */
    fun noAttackInProgress(): Boolean = getAttackInProgressRepository.attackInProgress() == false

    /** Every rule above, for the check just before the flow opens (design D3). */
    fun stillCalm(): Boolean {
        val now = now()
        return quietAfterPaywallAndSafetyCards(now) &&
            daytime(now) &&
            longSinceMigraineEnd(latestMigraineEnd(), now) &&
            noAttackInProgress()
    }

    private fun longSince(at: Instant?, now: Instant, gap: Duration): Boolean =
        at == null || Duration.between(at, now) >= gap

    private fun longSinceSafetyCard(last: LastSafetyCardDomainModel, now: Instant): Boolean =
        when (last) {
            LastSafetyCardDomainModel.Never -> true
            is LastSafetyCardDomainModel.ShownAt -> longSince(last.at, now, SAFETY_CARD_GAP)
            LastSafetyCardDomainModel.Unknown -> false
        }
}
