package com.migrely.app.review.domain.usecase

import com.migrely.app.coroutine.CoroutineContextProvider
import com.migrely.app.review.domain.model.LastSafetyCardDomainModel
import com.migrely.app.review.domain.model.LatestMigraineEndDomainModel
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
import java.time.Duration
import java.time.Instant
import java.time.LocalDateTime
import java.time.ZoneId
import java.time.ZoneOffset
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test
import org.mockito.kotlin.any
import org.mockito.kotlin.doReturn
import org.mockito.kotlin.given
import org.mockito.kotlin.mock
import org.mockito.kotlin.verifyNoInteractions

// 18:00 in the default zone, UTC: inside the 07:00 to 22:00 window.
private val NOW: Instant = Instant.parse("2026-11-20T18:00:00Z")
private val UTC: ZoneId = ZoneOffset.UTC
private val TASHKENT: ZoneId = ZoneId.of("Asia/Tashkent")
private val BERLIN: ZoneId = ZoneId.of("Europe/Berlin")
private val ENDED_3_DAYS_AGO =
    LatestMigraineEndDomainModel.EndedAt(NOW.minus(Duration.ofDays(3)))

class ShouldRequestReviewUseCaseTest {
    private val getLatestMigraineEndRepository: GetLatestMigraineEndRepository = mock {
        on { latestMigraineEnd() } doReturn ENDED_3_DAYS_AGO
    }
    private val getEntryDaysRepository: GetEntryDaysRepository = mock {
        on { entryDays(any(), any()) } doReturn 0
    }
    private val getLastPaywallShownRepository: GetLastPaywallShownRepository = mock {
        on { lastPaywallShown() } doReturn null
    }
    private val getLastSafetyCardShownRepository: GetLastSafetyCardShownRepository = mock {
        on { lastSafetyCardShown() } doReturn LastSafetyCardDomainModel.Never
    }
    private val getPreviousExitRepository: GetPreviousExitRepository = mock {
        on { previousExitCrashed() } doReturn false
    }
    private val getReviewMarksRepository: GetReviewMarksRepository = mock {
        on { reviewMarks() } doReturn ReviewMarksDomainModel(0, null)
    }
    private val getAttackInProgressRepository: GetAttackInProgressRepository = mock {
        on { attackInProgress() } doReturn false
    }
    private val getSessionSavedRepository: GetSessionSavedRepository = mock {
        on { savedThisSession() } doReturn false
    }
    private val getCurrentTimeRepository: GetCurrentTimeRepository = mock {
        on { now() } doReturn NOW
    }
    private val getTimeZoneRepository: GetTimeZoneRepository = mock {
        on { zone() } doReturn UTC
    }
    private val classUnderTest = ShouldRequestReviewUseCase(
        ReviewCalmRules(
            getLastPaywallShownRepository,
            getLastSafetyCardShownRepository,
            getLatestMigraineEndRepository,
            getAttackInProgressRepository,
            getCurrentTimeRepository,
            getTimeZoneRepository
        ),
        getEntryDaysRepository,
        getPreviousExitRepository,
        getReviewMarksRepository,
        getSessionSavedRepository,
        getTimeZoneRepository,
        CoroutineContextProvider.Default
    )

    private fun asks() = classUnderTest.executeInBackground(Unit)

    private fun at(time: Instant) = given(getCurrentTimeRepository.now()).willReturn(time)

    private fun local(text: String, zone: ZoneId): Instant =
        LocalDateTime.parse(text).atZone(zone).toInstant()

    private fun latestEnd(at: Instant) = given(getLatestMigraineEndRepository.latestMigraineEnd())
        .willReturn(LatestMigraineEndDomainModel.EndedAt(at))

    private fun noMigraine() = given(getLatestMigraineEndRepository.latestMigraineEnd())
        .willReturn(LatestMigraineEndDomainModel.None)

    private fun entryDays(days: Int?) =
        given(getEntryDaysRepository.entryDays(any(), any())).willReturn(days)

    // Trigger A (D306)

    @Test
    fun `Given 1 ended migraine, 3 days ago, and nothing else in the way then the app asks`() {
        assertTrue(asks())
    }

    @Test
    fun `Given 1 ended migraine then the days with entries are not even read`() {
        asks()

        verifyNoInteractions(getEntryDaysRepository)
    }

    @Test
    fun `Given no migraine and entries on 2 days then the app does not ask`() {
        noMigraine()
        entryDays(2)

        assertFalse(asks())
    }

    @Test
    fun `Given the only migraine is deleted or in its Undo window then no (EC-REV-23)`() {
        noMigraine()

        assertFalse(asks())
    }

    @Test
    fun `Given the migraines cannot be read then the app does not ask (EC-REV-23)`() {
        given(getLatestMigraineEndRepository.latestMigraineEnd())
            .willReturn(LatestMigraineEndDomainModel.Unknown)
        entryDays(3)

        assertFalse(asks())
    }

    // Trigger B (D306, EC-REV-17, EC-REV-18)

    @Test
    fun `Given no migraine and entries on 3 days then the app asks (EC-REV-17)`() {
        noMigraine()
        entryDays(3)

        assertTrue(asks())
    }

    @Test
    fun `Given 3 past days marked in one sitting, counted as 1, then no (EC-REV-18)`() {
        noMigraine()
        entryDays(1)

        assertFalse(asks())
    }

    @Test
    fun `Given entries of one of 3 days deleted, leaving 2, then no (EC-REV-23)`() {
        noMigraine()
        entryDays(2)

        assertFalse(asks())
    }

    @Test
    fun `Given the entries cannot be read and no migraine then the app does not ask (EC-REV-23)`() {
        noMigraine()
        entryDays(null)

        assertFalse(asks())
    }

    @Test
    fun `The days with entries are counted in the phone's current zone, up to 3`() {
        noMigraine()
        given(getTimeZoneRepository.zone()).willReturn(BERLIN)
        given(getEntryDaysRepository.entryDays(BERLIN, 3)).willReturn(3)

        assertTrue(asks())
    }

    // The 24 hours after a migraine's end (EC-REV-15, EC-REV-16, EC-REV-20)

    @Test
    fun `Given the latest migraine ended just under 24 hours ago then no (EC-REV-15)`() {
        latestEnd(NOW.minus(Duration.ofHours(24)).plusSeconds(1))

        assertFalse(asks())
    }

    @Test
    fun `Given the latest migraine ended exactly 24 hours ago then the app asks`() {
        latestEnd(NOW.minus(Duration.ofHours(24)))

        assertTrue(asks())
    }

    @Test
    fun `Given a past migraine added that ended 2 hours ago then no (EC-REV-16)`() {
        latestEnd(NOW.minus(Duration.ofHours(2)))

        assertFalse(asks())
    }

    @Test
    fun `Given entries on 3 days but a migraine ended an hour ago then the app does not ask`() {
        latestEnd(NOW.minus(Duration.ofHours(1)))
        entryDays(3)

        assertFalse(asks())
    }

    @Test
    fun `Given the latest end is after now, as when the clock moved back, then no (EC-REV-20)`() {
        latestEnd(NOW.plus(Duration.ofHours(1)))

        assertFalse(asks())
    }

    @Test
    fun `Given the clock moved back then it asks 24 hours after the end it passes`() {
        val end = NOW.plus(Duration.ofHours(1))
        latestEnd(end)
        at(end.plus(Duration.ofHours(24)).minusSeconds(1))
        assertFalse(asks())

        at(end.plus(Duration.ofHours(24)))
        assertTrue(asks())
    }

    @Test
    fun `Given a migraine ended at 23_00 then it is asked only from 07_00 two days later`() {
        latestEnd(local("2026-11-20T23:00", UTC))

        at(local("2026-11-21T21:59", UTC))
        assertFalse("within the 24 hours", asks())
        at(local("2026-11-21T23:00", UTC))
        assertFalse("24 hours later, but night", asks())
        at(local("2026-11-22T07:00", UTC))
        assertTrue(asks())
    }

    @Test
    fun `Given a migraine ended before the clocks went forward then the 24 hours are real hours`() {
        given(getTimeZoneRepository.zone()).willReturn(BERLIN)
        // Berlin moves from 02:00 to 03:00 on 2026-03-29: 10:00 on the 29th is only 23 hours
        // after 10:00 on the 28th.
        latestEnd(local("2026-03-28T10:00", BERLIN))

        at(local("2026-03-29T10:00", BERLIN))
        assertFalse(asks())
        at(local("2026-03-29T11:00", BERLIN))
        assertTrue(asks())
    }

    // The night window (EC-REV-20)

    @Test
    fun `Given 21_59 local time then the app asks`() {
        at(local("2026-11-20T21:59:59", UTC))

        assertTrue(asks())
    }

    @Test
    fun `Given 22_00 local time then the app does not ask`() {
        at(local("2026-11-20T22:00", UTC))

        assertFalse(asks())
    }

    @Test
    fun `Given 06_59 local time then the app does not ask`() {
        at(local("2026-11-21T06:59:59", UTC))

        assertFalse(asks())
    }

    @Test
    fun `Given 07_00 local time then the app asks`() {
        at(local("2026-11-21T07:00", UTC))

        assertTrue(asks())
    }

    @Test
    fun `Given the phone moved to a zone where it is 23_00 then the app does not ask`() {
        // 18:00 UTC is 23:00 in Tashkent.
        given(getTimeZoneRepository.zone()).willReturn(TASHKENT)

        assertFalse(asks())
    }

    @Test
    fun `Given the clocks went forward then 07_00 is local wall time`() {
        given(getTimeZoneRepository.zone()).willReturn(BERLIN)
        latestEnd(local("2026-03-25T10:00", BERLIN))

        at(local("2026-03-29T06:59", BERLIN))
        assertFalse(asks())
        at(local("2026-03-29T07:00", BERLIN))
        assertTrue(asks())
    }

    @Test
    fun `Given night then neither the migraines nor the attack in progress are read`() {
        at(local("2026-11-20T23:00", UTC))

        asks()

        verifyNoInteractions(
            getLatestMigraineEndRepository,
            getEntryDaysRepository,
            getAttackInProgressRepository
        )
    }

    // The session (EC-REV-15, EC-REV-19, EC-REV-22)

    @Test
    fun `Given something was saved, restored or imported this session then the app does not ask`() {
        given(getSessionSavedRepository.savedThisSession()).willReturn(true)

        assertFalse(asks())
    }

    @Test
    fun `Given a save this session then the migraines are not even read`() {
        given(getSessionSavedRepository.savedThisSession()).willReturn(true)

        asks()

        verifyNoInteractions(getLatestMigraineEndRepository, getEntryDaysRepository)
    }

    @Test
    fun `Given an update from 1_5_0 with an ended migraine then it asks (EC-REV-24)`() {
        given(getReviewMarksRepository.reviewMarks())
            .willReturn(ReviewMarksDomainModel(1, NOW.minus(Duration.ofDays(200))))

        assertTrue(asks())
    }

    // Rules kept from D130 and D188

    @Test
    fun `Given an attack in progress then the app does not ask`() {
        given(getAttackInProgressRepository.attackInProgress()).willReturn(true)

        assertFalse(asks())
    }

    @Test
    fun `Given whether an attack is in progress cannot be told then the app does not ask`() {
        given(getAttackInProgressRepository.attackInProgress()).willReturn(null)

        assertFalse(asks())
    }

    @Test
    fun `Given a paywall showed itself just under 3 days ago then the app does not ask`() {
        given(getLastPaywallShownRepository.lastPaywallShown())
            .willReturn(NOW.minus(Duration.ofDays(3)).plusSeconds(1))

        assertFalse(asks())
    }

    @Test
    fun `Given a paywall showed itself 3 days ago then the app asks`() {
        given(getLastPaywallShownRepository.lastPaywallShown())
            .willReturn(NOW.minus(Duration.ofDays(3)))

        assertTrue(asks())
    }

    @Test
    fun `Given the previous run ended with a crash or an ANR then the app does not ask`() {
        given(getPreviousExitRepository.previousExitCrashed()).willReturn(true)

        assertFalse(asks())
    }

    @Test
    fun `Given the last request was just under 120 days ago then the app does not ask`() {
        given(getReviewMarksRepository.reviewMarks()).willReturn(
            ReviewMarksDomainModel(1, NOW.minus(Duration.ofDays(120)).plusSeconds(1))
        )

        assertFalse(asks())
    }

    @Test
    fun `Given the last of 2 requests was 120 days ago then the app asks again`() {
        given(getReviewMarksRepository.reviewMarks())
            .willReturn(ReviewMarksDomainModel(2, NOW.minus(Duration.ofDays(120))))

        assertTrue(asks())
    }

    @Test
    fun `Given 3 requests already, however long ago, then the app never asks again`() {
        given(getReviewMarksRepository.reviewMarks())
            .willReturn(ReviewMarksDomainModel(3, NOW.minus(Duration.ofDays(900))))

        assertFalse(asks())
    }

    @Test
    fun `Given a count without a time then only the count limits the app`() {
        given(getReviewMarksRepository.reviewMarks()).willReturn(ReviewMarksDomainModel(1, null))

        assertTrue(asks())
    }

    @Test
    fun `Given an earlier rule says no then the attack in progress is not read`() {
        noMigraine()

        asks()

        verifyNoInteractions(getAttackInProgressRepository)
    }

    @Test
    fun `Given the requests are used up then the migraines are not even read`() {
        given(getReviewMarksRepository.reviewMarks()).willReturn(ReviewMarksDomainModel(3, null))

        asks()

        verifyNoInteractions(getLatestMigraineEndRepository, getEntryDaysRepository)
    }

    @Test
    fun `Given the last request is dated after now, as when the clock moved back, then no`() {
        given(getReviewMarksRepository.reviewMarks())
            .willReturn(ReviewMarksDomainModel(1, NOW.plus(Duration.ofDays(1))))

        assertFalse(asks())
    }

    @Test
    fun `Given a paywall dated after now then the app does not ask`() {
        given(getLastPaywallShownRepository.lastPaywallShown()).willReturn(NOW.plusSeconds(60))

        assertFalse(asks())
    }

    private fun safetyCardShown(at: Instant) = given(
        getLastSafetyCardShownRepository.lastSafetyCardShown()
    ).willReturn(LastSafetyCardDomainModel.ShownAt(at))

    @Test
    fun `Given a safety card or the 15-day notice under 3 days ago then no (EC-REV-21)`() {
        safetyCardShown(NOW.minus(Duration.ofDays(3)).plusSeconds(1))

        assertFalse(asks())
    }

    @Test
    fun `Given a safety card appeared an hour ago then the app does not ask`() {
        safetyCardShown(NOW.minus(Duration.ofHours(1)))

        assertFalse(asks())
    }

    @Test
    fun `Given a safety card appeared exactly 3 days ago then the app asks`() {
        safetyCardShown(NOW.minus(Duration.ofDays(3)))

        assertTrue(asks())
    }

    @Test
    fun `Given a safety card dated after now, as when the clock moved back, then no`() {
        safetyCardShown(NOW.plusSeconds(60))

        assertFalse(asks())
    }

    @Test
    fun `Given the safety card mark cannot be read then it counts as recent`() {
        given(getLastSafetyCardShownRepository.lastSafetyCardShown())
            .willReturn(LastSafetyCardDomainModel.Unknown)

        assertFalse(asks())
    }

    @Test
    fun `Given a recent safety card then neither the previous run nor the migraines are read`() {
        safetyCardShown(NOW.minus(Duration.ofHours(1)))

        asks()

        verifyNoInteractions(getPreviousExitRepository, getLatestMigraineEndRepository)
    }

    @Test
    fun `Given a paywall showed itself recently then the safety card mark is not read`() {
        given(getLastPaywallShownRepository.lastPaywallShown()).willReturn(NOW)

        asks()

        verifyNoInteractions(getLastSafetyCardShownRepository)
    }

    @Test
    fun `Given Premium, which no rule reads, then the same rules apply (EC-REV-12)`() {
        // No repository here tells Premium from free: the rules are the same.
        assertTrue(asks())
    }
}
