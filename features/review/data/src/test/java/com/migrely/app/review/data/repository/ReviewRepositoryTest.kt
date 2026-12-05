package com.migrely.app.review.data.repository

import com.migrely.app.datasource.appinfo.datasource.AppInfoDataSource
import com.migrely.app.datasource.attack.datasource.AttackDataSource
import com.migrely.app.datasource.attack.model.AttackDataModel
import com.migrely.app.datasource.clock.datasource.ClockDataSource
import com.migrely.app.datasource.entry.datasource.EntrySavesDataSource
import com.migrely.app.datasource.exception.DatabaseDataException
import com.migrely.app.datasource.exception.FileDataException
import com.migrely.app.datasource.preferences.datasource.PreferencesDataSource
import com.migrely.app.datasource.preferences.model.PaywallTriggerDataModel
import com.migrely.app.datasource.preferences.model.ReviewRequestsDataModel
import com.migrely.app.datasource.review.datasource.ReviewDataSource
import com.migrely.app.datasource.review.model.ReviewFlowDataModel
import com.migrely.app.datasource.session.datasource.SessionSavesDataSource
import com.migrely.app.review.data.mapper.ReviewFlowDomainMapper
import com.migrely.app.review.domain.model.LastSafetyCardDomainModel
import com.migrely.app.review.domain.model.LatestMigraineEndDomainModel
import com.migrely.app.review.domain.model.ReviewFlowResultDomainModel
import com.migrely.app.review.domain.model.ReviewMarksDomainModel
import java.time.Instant
import java.time.LocalDateTime
import java.time.ZoneId
import java.time.ZoneOffset
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test
import org.mockito.kotlin.doReturn
import org.mockito.kotlin.doThrow
import org.mockito.kotlin.given
import org.mockito.kotlin.mock
import org.mockito.kotlin.verify

private val NOW: Instant = Instant.parse("2026-11-20T18:00:00Z")
private val BERLIN: ZoneId = ZoneId.of("Europe/Berlin")

private fun local(text: String, zone: ZoneId): Instant =
    LocalDateTime.parse(text).atZone(zone).toInstant()

/** Save times as the database keeps them; answers like the query, and counts its reads. */
private class FakeEntrySavesDataSource(vararg saves: Instant) : EntrySavesDataSource {
    private val saves = saves.toList()
    var reads = 0

    override fun latestSaveBefore(before: Instant?): Instant? {
        reads++
        return saves.filter { before == null || it < before }.maxOrNull()
    }
}

class ReviewRepositoryTest {
    private val attackDataSource: AttackDataSource = mock()
    private var entrySavesDataSource: EntrySavesDataSource = FakeEntrySavesDataSource()
    private val sessionSavesDataSource: SessionSavesDataSource = mock()
    private val preferencesDataSource: PreferencesDataSource = mock()
    private val unsavedMarksDataSource = FakeUnsavedMarksDataSource()
    private val appInfoDataSource: AppInfoDataSource = mock()
    private val clockDataSource: ClockDataSource = mock { on { now() } doReturn NOW }
    private val reviewDataSource: ReviewDataSource = mock()
    private val classUnderTest get() = ReviewRepository(
        attackDataSource,
        entrySavesDataSource,
        sessionSavesDataSource,
        preferencesDataSource,
        unsavedMarksDataSource,
        appInfoDataSource,
        clockDataSource,
        reviewDataSource,
        ReviewFlowDomainMapper()
    )

    @Test
    fun `Given a migraine ended then its end, and none when none ended`() {
        given(attackDataSource.latestEnd()).willReturn(NOW)
        assertEquals(LatestMigraineEndDomainModel.EndedAt(NOW), classUnderTest.latestMigraineEnd())

        given(attackDataSource.latestEnd()).willReturn(null)
        assertEquals(LatestMigraineEndDomainModel.None, classUnderTest.latestMigraineEnd())
    }

    @Test
    fun `Given storage fails then the latest end and the attack in progress are unknown`() {
        given(attackDataSource.latestEnd()).willThrow(DatabaseDataException())
        given(attackDataSource.inProgress()).willThrow(DatabaseDataException())

        assertEquals(LatestMigraineEndDomainModel.Unknown, classUnderTest.latestMigraineEnd())
        assertNull(classUnderTest.attackInProgress())
    }

    @Test
    fun `Given saves on 3 dates then 3 days`() {
        entrySavesDataSource = FakeEntrySavesDataSource(
            local("2026-11-18T09:00", ZoneOffset.UTC),
            local("2026-11-19T23:59", ZoneOffset.UTC),
            local("2026-11-20T00:00", ZoneOffset.UTC)
        )

        assertEquals(3, classUnderTest.entryDays(ZoneOffset.UTC, 3))
    }

    @Test
    fun `Given 3 marks saved in one sitting then 1 day (EC-REV-18)`() {
        entrySavesDataSource = FakeEntrySavesDataSource(
            local("2026-11-20T10:00:00", ZoneOffset.UTC),
            local("2026-11-20T10:00:05", ZoneOffset.UTC),
            local("2026-11-20T10:00:09", ZoneOffset.UTC)
        )

        assertEquals(1, classUnderTest.entryDays(ZoneOffset.UTC, 3))
    }

    @Test
    fun `Given saves on many dates then it stops at 3, after 3 reads`() {
        val fake = FakeEntrySavesDataSource(
            *Array(40) { NOW.minusSeconds(86_400L * it) }
        )
        entrySavesDataSource = fake

        assertEquals(3, classUnderTest.entryDays(ZoneOffset.UTC, 3))
        assertEquals(3, fake.reads)
    }

    @Test
    fun `Given no save then 0 days`() {
        assertEquals(0, classUnderTest.entryDays(ZoneOffset.UTC, 3))
    }

    @Test
    fun `The dates are the current zone's, so a zone change can join or split them`() {
        // 23:30 and 00:30 UTC are one Berlin date: 00:30 and 01:30 on the 20th.
        entrySavesDataSource = FakeEntrySavesDataSource(
            local("2026-11-19T23:30", ZoneOffset.UTC),
            local("2026-11-20T00:30", ZoneOffset.UTC)
        )

        assertEquals(2, classUnderTest.entryDays(ZoneOffset.UTC, 3))
        assertEquals(1, classUnderTest.entryDays(BERLIN, 3))
    }

    @Test
    fun `Given the day the clocks went forward then its saves are one date`() {
        // Berlin's 29 March 2026 is 23 hours long.
        entrySavesDataSource = FakeEntrySavesDataSource(
            local("2026-03-29T00:30", BERLIN),
            local("2026-03-29T23:30", BERLIN),
            local("2026-03-28T23:30", BERLIN)
        )

        assertEquals(2, classUnderTest.entryDays(BERLIN, 3))
    }

    @Test
    fun `Given a save dated after now, as when the clock moved back, then its date still counts`() {
        entrySavesDataSource = FakeEntrySavesDataSource(NOW.plusSeconds(86_400L * 3), NOW)

        assertEquals(2, classUnderTest.entryDays(ZoneOffset.UTC, 3))
    }

    @Test
    fun `Given the saves cannot be read then the days are unknown`() {
        entrySavesDataSource = mock {
            on { latestSaveBefore(null) } doThrow DatabaseDataException()
        }

        assertNull(classUnderTest.entryDays(ZoneOffset.UTC, 3))
    }

    @Test
    fun `When asking about this session's saves then the session datasource answers`() {
        assertFalse(classUnderTest.savedThisSession())

        given(sessionSavesDataSource.savedThisSession()).willReturn(true)

        assertTrue(classUnderTest.savedThisSession())
    }

    @Test
    fun `When asking the zone then the clock's`() {
        given(clockDataSource.zone()).willReturn(BERLIN)

        assertEquals(BERLIN, classUnderTest.zone())
    }

    @Test
    fun `When asking about an attack in progress then whether one is going on`() {
        assertEquals(false, classUnderTest.attackInProgress())

        val attack = mock<AttackDataModel>()
        given(attackDataSource.inProgress()).willReturn(attack)

        assertEquals(true, classUnderTest.attackInProgress())
    }

    @Test
    fun `When reading the marks then the paywall's time and the requests, as instants`() {
        given(preferencesDataSource.lastPaywallShownMillis()).willReturn(NOW.toEpochMilli())
        given(preferencesDataSource.reviewRequests())
            .willReturn(ReviewRequestsDataModel(2, NOW.toEpochMilli()))

        assertEquals(NOW, classUnderTest.lastPaywallShown())
        assertEquals(ReviewMarksDomainModel(2, NOW), classUnderTest.reviewMarks())
    }

    @Test
    fun `Given nothing recorded then no paywall time and no request`() {
        given(preferencesDataSource.lastPaywallShownMillis()).willReturn(null)
        given(preferencesDataSource.reviewRequests()).willReturn(ReviewRequestsDataModel(0, null))

        assertNull(classUnderTest.lastPaywallShown())
        assertEquals(ReviewMarksDomainModel(0, null), classUnderTest.reviewMarks())
    }

    @Test
    fun `Given a safety card appeared then its time, and none when it never did`() {
        given(preferencesDataSource.safetyCardLastShownMillis()).willReturn(NOW.toEpochMilli())
        assertEquals(LastSafetyCardDomainModel.ShownAt(NOW), classUnderTest.lastSafetyCardShown())

        given(preferencesDataSource.safetyCardLastShownMillis()).willReturn(null)
        assertEquals(LastSafetyCardDomainModel.Never, classUnderTest.lastSafetyCardShown())
    }

    @Test
    fun `Given the safety card mark cannot be read then it is unknown, not never`() {
        given(preferencesDataSource.safetyCardLastShownMillis())
            .willThrow(FileDataException("Not read"))

        assertEquals(LastSafetyCardDomainModel.Unknown, classUnderTest.lastSafetyCardShown())
    }

    @Test
    fun `When asking how the previous run ended then the app info answers`() {
        given(appInfoDataSource.previousExitCrashed()).willReturn(true)
        assertTrue(classUnderTest.previousExitCrashed())

        given(appInfoDataSource.previousExitCrashed()).willReturn(false)
        assertFalse(classUnderTest.previousExitCrashed())
    }

    @Test
    fun `When preparing the flow then whether Google Play prepared it`() {
        given(reviewDataSource.prepareReviewFlow()).willReturn(true)
        assertTrue(classUnderTest.prepareReviewFlow())

        given(reviewDataSource.prepareReviewFlow()).willReturn(false)
        assertFalse(classUnderTest.prepareReviewFlow())
    }

    @Test
    fun `When launching the flow then Google Play's answer, for the domain`() {
        given(reviewDataSource.launchReviewFlow()).willReturn(ReviewFlowDataModel.Completed)
        assertEquals(ReviewFlowResultDomainModel.Completed, classUnderTest.launchReviewFlow())

        given(reviewDataSource.launchReviewFlow()).willReturn(ReviewFlowDataModel.Unavailable)
        assertEquals(ReviewFlowResultDomainModel.Unavailable, classUnderTest.launchReviewFlow())
    }

    @Test
    fun `When marking a request then its time in milliseconds, and a failed write is dropped`() {
        classUnderTest.markReviewRequested(NOW)
        verify(preferencesDataSource).markReviewRequested(NOW.toEpochMilli())

        given(preferencesDataSource.markReviewRequested(NOW.toEpochMilli()))
            .willThrow(FileDataException("Preferences not saved"))
        classUnderTest.markReviewRequested(NOW)
    }

    @Test
    fun `When asking the time then the clock's`() {
        assertEquals(NOW, classUnderTest.now())
    }

    @Test
    fun `Given a rating request is not saved then it counts, so no Home load asks again`() {
        given(preferencesDataSource.reviewRequests()).willReturn(ReviewRequestsDataModel(1, 5L))
        given(preferencesDataSource.markReviewRequested(NOW.toEpochMilli()))
            .willThrow(FileDataException("Preferences not saved"))

        classUnderTest.markReviewRequested(NOW)

        assertEquals(
            ReviewMarksDomainModel(requests = 2, lastRequested = NOW),
            classUnderTest.reviewMarks()
        )
    }

    @Test
    fun `Given a paywall mark was not saved then the rating waits as for a stored one`() {
        given(preferencesDataSource.lastPaywallShownMillis()).willReturn(null)
        unsavedMarksDataSource.keepPaywallShown(
            PaywallTriggerDataModel.FifthMigraine,
            NOW.toEpochMilli()
        )

        assertEquals(NOW, classUnderTest.lastPaywallShown())
    }

    @Test
    fun `Given an unsaved rating request when the app starts again then only stored ones count`() {
        given(preferencesDataSource.reviewRequests()).willReturn(ReviewRequestsDataModel(1, 5L))
        given(preferencesDataSource.markReviewRequested(NOW.toEpochMilli()))
            .willThrow(FileDataException("Preferences not saved"))
        classUnderTest.markReviewRequested(NOW)

        val restarted = ReviewRepository(
            attackDataSource,
            entrySavesDataSource,
            sessionSavesDataSource,
            preferencesDataSource,
            FakeUnsavedMarksDataSource(),
            appInfoDataSource,
            clockDataSource,
            reviewDataSource,
            ReviewFlowDomainMapper()
        )

        assertEquals(
            ReviewMarksDomainModel(requests = 1, lastRequested = Instant.ofEpochMilli(5L)),
            restarted.reviewMarks()
        )
    }

    @Test
    fun `Given a safety-card mark was not saved then the rating waits as for a stored one`() {
        given(preferencesDataSource.safetyCardLastShownMillis()).willReturn(5L)
        unsavedMarksDataSource.keepSafetyCardShown(NOW.toEpochMilli())

        assertEquals(LastSafetyCardDomainModel.ShownAt(NOW), classUnderTest.lastSafetyCardShown())
    }

    @Test
    fun `Given only an unsaved safety-card mark then it is the last one shown`() {
        given(preferencesDataSource.safetyCardLastShownMillis()).willReturn(null)
        unsavedMarksDataSource.keepSafetyCardShown(NOW.toEpochMilli())

        assertEquals(LastSafetyCardDomainModel.ShownAt(NOW), classUnderTest.lastSafetyCardShown())
    }

    @Test
    fun `Given a stored safety-card mark later than an unsaved one then the stored one counts`() {
        given(preferencesDataSource.safetyCardLastShownMillis()).willReturn(NOW.toEpochMilli())
        unsavedMarksDataSource.keepSafetyCardShown(NOW.minusSeconds(3_600).toEpochMilli())

        assertEquals(LastSafetyCardDomainModel.ShownAt(NOW), classUnderTest.lastSafetyCardShown())
    }
}
