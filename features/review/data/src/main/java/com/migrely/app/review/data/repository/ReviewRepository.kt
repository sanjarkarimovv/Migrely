package com.migrely.app.review.data.repository

import com.migrely.app.datasource.appinfo.datasource.AppInfoDataSource
import com.migrely.app.datasource.attack.datasource.AttackDataSource
import com.migrely.app.datasource.clock.datasource.ClockDataSource
import com.migrely.app.datasource.entry.datasource.EntrySavesDataSource
import com.migrely.app.datasource.exception.DataException
import com.migrely.app.datasource.preferences.datasource.PreferencesDataSource
import com.migrely.app.datasource.preferences.datasource.UnsavedMarksDataSource
import com.migrely.app.datasource.review.datasource.ReviewDataSource
import com.migrely.app.datasource.session.datasource.SessionSavesDataSource
import com.migrely.app.review.data.mapper.ReviewFlowDomainMapper
import com.migrely.app.review.domain.model.LastSafetyCardDomainModel
import com.migrely.app.review.domain.model.LatestMigraineEndDomainModel
import com.migrely.app.review.domain.model.ReviewFlowResultDomainModel
import com.migrely.app.review.domain.model.ReviewMarksDomainModel
import com.migrely.app.review.domain.repository.GetAttackInProgressRepository
import com.migrely.app.review.domain.repository.GetCurrentTimeRepository
import com.migrely.app.review.domain.repository.GetEntryDaysRepository
import com.migrely.app.review.domain.repository.GetLastPaywallShownRepository
import com.migrely.app.review.domain.repository.GetLastSafetyCardShownRepository
import com.migrely.app.review.domain.repository.GetLatestMigraineEndRepository
import com.migrely.app.review.domain.repository.GetPreviousExitRepository
import com.migrely.app.review.domain.repository.GetReviewMarksRepository
import com.migrely.app.review.domain.repository.GetSessionSavedRepository
import com.migrely.app.review.domain.repository.GetTimeZoneRepository
import com.migrely.app.review.domain.repository.LaunchReviewFlowRepository
import com.migrely.app.review.domain.repository.MarkReviewRequestedRepository
import com.migrely.app.review.domain.repository.PrepareReviewFlowRepository
import java.time.Instant
import java.time.ZoneId

/**
 * The review feature's repositories (change add-in-app-review design D3). A read that fails is null,
 * which the rules take as no; a mark that cannot be written is dropped, so at worst the app asks once
 * more.
 */
@Suppress("LongParameterList")
class ReviewRepository(
    private val attackDataSource: AttackDataSource,
    private val entrySavesDataSource: EntrySavesDataSource,
    private val sessionSavesDataSource: SessionSavesDataSource,
    private val preferencesDataSource: PreferencesDataSource,
    private val unsavedMarksDataSource: UnsavedMarksDataSource,
    private val appInfoDataSource: AppInfoDataSource,
    private val clockDataSource: ClockDataSource,
    private val reviewDataSource: ReviewDataSource,
    private val reviewFlowDomainMapper: ReviewFlowDomainMapper
) : GetLatestMigraineEndRepository,
    GetEntryDaysRepository,
    GetSessionSavedRepository,
    GetTimeZoneRepository,
    GetAttackInProgressRepository,
    GetLastPaywallShownRepository,
    GetLastSafetyCardShownRepository,
    GetPreviousExitRepository,
    GetReviewMarksRepository,
    GetCurrentTimeRepository,
    PrepareReviewFlowRepository,
    LaunchReviewFlowRepository,
    MarkReviewRequestedRepository {
    /** One in its Undo window is not read (BRD D23, D306, EC-REV-23). */
    override fun latestMigraineEnd(): LatestMigraineEndDomainModel = try {
        attackDataSource.latestEnd()
            ?.let(LatestMigraineEndDomainModel::EndedAt)
            ?: LatestMigraineEndDomainModel.None
    } catch (_: DataException) {
        LatestMigraineEndDomainModel.Unknown
    }

    /**
     * Walks back from the latest save, one date at a time: the next save read is the latest before the start of the
     * date just counted, so at most [upTo] reads, however long the diary (BRD D306, design D1).
     */
    override fun entryDays(zone: ZoneId, upTo: Int): Int? = try {
        var days = 0
        var before: Instant? = null
        while (days < upTo) {
            val saved = entrySavesDataSource.latestSaveBefore(before) ?: break
            days++
            before = saved.atZone(zone).toLocalDate().atStartOfDay(zone).toInstant()
        }
        days
    } catch (_: DataException) {
        null
    }

    override fun savedThisSession(): Boolean = sessionSavesDataSource.savedThisSession()

    override fun zone(): ZoneId = clockDataSource.zone()

    override fun attackInProgress(): Boolean? = try {
        attackDataSource.inProgress() != null
    } catch (_: DataException) {
        null
    }

    /** Stored or, if its write failed, kept for this process (#278, BRD D197). */
    override fun lastPaywallShown(): Instant? = listOfNotNull(
        preferencesDataSource.lastPaywallShownMillis(),
        unsavedMarksDataSource.lastPaywallShownMillis()
    ).maxOrNull()?.let(Instant::ofEpochMilli)

    /**
     * The later of the stored mark and one this process could not save (#278, D197). A mark that cannot be read is
     * [LastSafetyCardDomainModel.Unknown], which the rules take as recent (D188).
     */
    override fun lastSafetyCardShown(): LastSafetyCardDomainModel = try {
        listOfNotNull(
            preferencesDataSource.safetyCardLastShownMillis(),
            unsavedMarksDataSource.lastSafetyCardShownMillis()
        ).maxOrNull()
            ?.let { LastSafetyCardDomainModel.ShownAt(Instant.ofEpochMilli(it)) }
            ?: LastSafetyCardDomainModel.Never
    } catch (_: DataException) {
        LastSafetyCardDomainModel.Unknown
    }

    override fun previousExitCrashed(): Boolean = appInfoDataSource.previousExitCrashed()

    /** The stored requests and the ones this process could not save (#278, BRD D197). */
    override fun reviewMarks(): ReviewMarksDomainModel {
        val requests = preferencesDataSource.reviewRequests()
        val unsaved = unsavedMarksDataSource.reviewRequestsMillis()
        return ReviewMarksDomainModel(
            requests = requests.count + unsaved.size,
            lastRequested = (listOfNotNull(requests.lastMillis) + unsaved).maxOrNull()
                ?.let(Instant::ofEpochMilli)
        )
    }

    override fun now(): Instant = clockDataSource.now()

    override fun prepareReviewFlow(): Boolean = reviewDataSource.prepareReviewFlow()

    override fun launchReviewFlow(): ReviewFlowResultDomainModel =
        reviewFlowDomainMapper.toDomain(reviewDataSource.launchReviewFlow())

    override fun markReviewRequested(at: Instant) {
        try {
            preferencesDataSource.markReviewRequested(at.toEpochMilli())
        } catch (_: DataException) {
            // Kept for this process, so Home does not ask again on every load while the storage is full (#278, D197).
            unsavedMarksDataSource.keepReviewRequested(at.toEpochMilli())
        }
    }
}
