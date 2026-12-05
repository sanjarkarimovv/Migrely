package com.migrely.app.attack.domain.usecase

import com.migrely.app.attack.domain.model.AllDayChangeDomainModel
import com.migrely.app.attack.domain.model.AttackDetailsDomainModel
import com.migrely.app.attack.domain.model.AttackDetailsLookupResultDomainModel
import com.migrely.app.attack.domain.model.AttackRangeDomainModel
import com.migrely.app.attack.domain.model.ChangeAllDayRequestDomainModel
import com.migrely.app.attack.domain.model.ChangeAllDayResultDomainModel
import com.migrely.app.attack.domain.model.CurrentTimeDomainModel
import com.migrely.app.attack.domain.model.FIXTURE_NOW
import com.migrely.app.attack.domain.model.FIXTURE_ZONE
import com.migrely.app.attack.domain.model.IntensityPointDomainModel
import com.migrely.app.attack.domain.model.OverlapLookupResultDomainModel
import com.migrely.app.attack.domain.model.WriteResultDomainModel
import com.migrely.app.attack.domain.model.attackDetails
import com.migrely.app.attack.domain.repository.FindOverlappingAttacksRepository
import com.migrely.app.attack.domain.repository.GetAttackDetailsRepository
import com.migrely.app.attack.domain.repository.GetCurrentTimeRepository
import com.migrely.app.attack.domain.repository.UpdateAttackTimesRepository
import com.migrely.app.coroutine.CoroutineContextProvider
import java.time.Instant
import java.time.LocalDate
import java.time.LocalDateTime
import java.time.ZoneId
import org.junit.Assert.assertEquals
import org.junit.Before
import org.junit.Test
import org.mockito.kotlin.any
import org.mockito.kotlin.anyOrNull
import org.mockito.kotlin.given
import org.mockito.kotlin.mock
import org.mockito.kotlin.never
import org.mockito.kotlin.verify

/** A local time in Tashkent, where FIXTURE_NOW is 20:00 on 23 October. */
private fun local(text: String): Instant =
    LocalDateTime.parse(text).atZone(FIXTURE_ZONE).toInstant()

private val TIMED_START = local("2026-10-20T14:00")
private val TIMED_END = local("2026-10-20T18:00")
private val WHOLE_20_START = local("2026-10-20T00:00")
private val WHOLE_20_END = local("2026-10-20T23:59")

class ChangeAllDayUseCaseTest {
    private lateinit var classUnderTest: ChangeAllDayUseCase
    private val getAttackDetailsRepository: GetAttackDetailsRepository = mock()
    private val getCurrentTimeRepository: GetCurrentTimeRepository = mock()
    private val findOverlappingAttacksRepository: FindOverlappingAttacksRepository = mock()
    private val updateAttackTimesRepository: UpdateAttackTimesRepository = mock()

    @Before
    fun setUp() {
        classUnderTest = ChangeAllDayUseCase(
            getAttackDetailsRepository,
            getCurrentTimeRepository,
            findOverlappingAttacksRepository,
            updateAttackTimesRepository,
            CoroutineContextProvider.Default
        )
        given(getCurrentTimeRepository.currentTime())
            .willReturn(CurrentTimeDomainModel(FIXTURE_NOW, FIXTURE_ZONE))
        given(findOverlappingAttacksRepository.overlappingAttacks(anyOrNull(), any(), any()))
            .willReturn(OverlapLookupResultDomainModel.None)
        given(updateAttackTimesRepository.updateAttackTimes(any(), any(), anyOrNull(), any()))
            .willReturn(WriteResultDomainModel.Written)
    }

    private fun givenAttack(attack: AttackDetailsDomainModel) {
        given(getAttackDetailsRepository.attackDetails("a"))
            .willReturn(AttackDetailsLookupResultDomainModel.Found(attack))
    }

    private fun timed(points: List<IntensityPointDomainModel> = emptyList()) =
        attackDetails(start = TIMED_START, end = TIMED_END, intensityPoints = points)

    private fun allDay20(points: List<IntensityPointDomainModel> = emptyList()) =
        attackDetails(start = WHOLE_20_START, end = WHOLE_20_END, intensityPoints = points)

    private fun change(change: AllDayChangeDomainModel) =
        classUnderTest.executeInBackground(ChangeAllDayRequestDomainModel("a", change))

    private fun verifyNothingWritten() = verify(
        updateAttackTimesRepository,
        never()
    ).updateAttackTimes(any(), any(), anyOrNull(), any())

    @Test
    fun `Given a timed attack when turning on then its whole start date, old times to undo`() {
        val kept = IntensityPointDomainModel(local("2026-10-20T17:30"), 6)
        givenAttack(timed(listOf(kept)))

        val actual = change(AllDayChangeDomainModel.TurnOn)

        assertEquals(
            ChangeAllDayResultDomainModel.Changed(TIMED_START, TIMED_END, emptyList()),
            actual
        )
        verify(updateAttackTimesRepository)
            .updateAttackTimes("a", WHOLE_20_START, WHOLE_20_END, emptyList())
    }

    @Test
    fun `Given an attack past midnight when turning on then entries on the next day are removed`() {
        val kept = IntensityPointDomainModel(local("2026-10-20T23:00"), 5)
        val removed = IntensityPointDomainModel(local("2026-10-21T01:00"), 7)
        givenAttack(
            attackDetails(
                start = local("2026-10-20T22:00"),
                end = local("2026-10-21T02:00"),
                intensityPoints = listOf(kept, removed)
            )
        )

        val actual = change(AllDayChangeDomainModel.TurnOn)

        assertEquals(
            ChangeAllDayResultDomainModel.Changed(
                local("2026-10-20T22:00"),
                local("2026-10-21T02:00"),
                listOf(removed)
            ),
            actual
        )
        verify(updateAttackTimesRepository)
            .updateAttackTimes("a", WHOLE_20_START, WHOLE_20_END, listOf(removed))
    }

    @Test
    fun `Given an all-day attack when turning off then that date's usual times`() {
        // 17:20 on 24 October in Tashkent: the usual times of 20 October are 15:20 to 17:20 (BRD D30).
        given(getCurrentTimeRepository.currentTime())
            .willReturn(CurrentTimeDomainModel(local("2026-10-24T17:20:30"), FIXTURE_ZONE))
        givenAttack(allDay20())

        val actual = change(AllDayChangeDomainModel.TurnOff)

        assertEquals(
            ChangeAllDayResultDomainModel.Changed(WHOLE_20_START, WHOLE_20_END, emptyList()),
            actual
        )
        verify(updateAttackTimesRepository).updateAttackTimes(
            "a",
            local("2026-10-20T15:20"),
            local("2026-10-20T17:20"),
            emptyList()
        )
    }

    @Test
    fun `Given usual times that would pass midnight when turning off then both move back`() {
        // 01:10 on 24 October: the usual start of 20 October is 23:10, whose 2 h would end on 21 October. Both move
        // back so the end is 23:59 of 20 October and the 2 h stay (product-manager, change 69 review).
        given(getCurrentTimeRepository.currentTime())
            .willReturn(CurrentTimeDomainModel(local("2026-10-24T01:10:00"), FIXTURE_ZONE))
        givenAttack(allDay20())

        val actual = change(AllDayChangeDomainModel.TurnOff)

        assertEquals(
            ChangeAllDayResultDomainModel.Changed(WHOLE_20_START, WHOLE_20_END, emptyList()),
            actual
        )
        verify(updateAttackTimesRepository).updateAttackTimes(
            "a",
            local("2026-10-20T21:59"),
            local("2026-10-20T23:59"),
            emptyList()
        )
    }

    @Test
    fun `Given entries outside the usual times when turning off then they are removed for undo`() {
        val removed = IntensityPointDomainModel(local("2026-10-20T09:00"), 8)
        givenAttack(allDay20(listOf(removed)))

        val actual = change(AllDayChangeDomainModel.TurnOff)

        // FIXTURE_NOW is 20:00, so the usual times are 18:00 to 20:00.
        assertEquals(
            ChangeAllDayResultDomainModel.Changed(WHOLE_20_START, WHOLE_20_END, listOf(removed)),
            actual
        )
        verify(updateAttackTimesRepository).updateAttackTimes(
            "a",
            local("2026-10-20T18:00"),
            local("2026-10-20T20:00"),
            listOf(removed)
        )
    }

    @Test
    fun `Given an all-day attack when moving it to another date then that whole date`() {
        givenAttack(allDay20())

        val actual = change(AllDayChangeDomainModel.MoveTo(LocalDate.parse("2026-10-18")))

        assertEquals(
            ChangeAllDayResultDomainModel.Changed(WHOLE_20_START, WHOLE_20_END, emptyList()),
            actual
        )
        verify(updateAttackTimesRepository).updateAttackTimes(
            "a",
            local("2026-10-18T00:00"),
            local("2026-10-18T23:59"),
            emptyList()
        )
    }

    @Test
    fun `Given an all-day attack when picking its own date again then nothing changes`() {
        givenAttack(allDay20())

        val actual = change(AllDayChangeDomainModel.MoveTo(LocalDate.parse("2026-10-20")))

        assertEquals(ChangeAllDayResultDomainModel.Unchanged, actual)
        verifyNothingWritten()
    }

    @Test
    fun `Given an all-day attack when turning on again then nothing changes`() {
        givenAttack(allDay20())

        assertEquals(
            ChangeAllDayResultDomainModel.Unchanged,
            change(AllDayChangeDomainModel.TurnOn)
        )
        verifyNothingWritten()
    }

    @Test
    fun `Given a timed attack when turning off again then nothing changes`() {
        givenAttack(timed())

        assertEquals(
            ChangeAllDayResultDomainModel.Unchanged,
            change(AllDayChangeDomainModel.TurnOff)
        )
        verifyNothingWritten()
    }

    @Test
    fun `Given an attack in progress when turning on then nothing changes`() {
        givenAttack(attackDetails(start = TIMED_START, end = null))

        assertEquals(
            ChangeAllDayResultDomainModel.Unchanged,
            change(AllDayChangeDomainModel.TurnOn)
        )
        verifyNothingWritten()
    }

    @Test
    fun `Given an attack that started today when turning on then not yet and nothing is written`() {
        givenAttack(
            attackDetails(start = local("2026-10-23T14:00"), end = local("2026-10-23T16:00"))
        )

        assertEquals(ChangeAllDayResultDomainModel.NotYet, change(AllDayChangeDomainModel.TurnOn))
        verifyNothingWritten()
    }

    @Test
    fun `Given an all-day attack when moving it to today then not yet and nothing is written`() {
        givenAttack(allDay20())

        assertEquals(
            ChangeAllDayResultDomainModel.NotYet,
            change(AllDayChangeDomainModel.MoveTo(LocalDate.parse("2026-10-23")))
        )
        verifyNothingWritten()
    }

    @Test
    fun `Given another attack that day when moving there then it is named, with no merge`() {
        givenAttack(allDay20())
        val other = attackDetails("b", local("2026-10-18T10:00"), local("2026-10-18T12:00"))
        given(
            findOverlappingAttacksRepository.overlappingAttacks(
                "a",
                local("2026-10-18T00:00"),
                local("2026-10-18T23:59")
            )
        ).willReturn(OverlapLookupResultDomainModel.Found(listOf(other)))

        val actual = change(AllDayChangeDomainModel.MoveTo(LocalDate.parse("2026-10-18")))

        assertEquals(
            ChangeAllDayResultDomainModel.Overlaps(
                requested = AttackRangeDomainModel(
                    local("2026-10-18T00:00"),
                    local("2026-10-18T23:59")
                ),
                attacks = listOf(other.range),
                // A merge would keep the old date and every day in between (change 69 review, option (a)).
                mergeable = false
            ),
            actual
        )
        verifyNothingWritten()
    }

    @Test
    fun `Given another attack that day when turning on then it is named for merging`() {
        givenAttack(timed())
        val other = attackDetails("b", local("2026-10-20T08:00"), local("2026-10-20T09:00"))
        given(
            findOverlappingAttacksRepository.overlappingAttacks("a", WHOLE_20_START, WHOLE_20_END)
        ).willReturn(OverlapLookupResultDomainModel.Found(listOf(other)))

        val actual = change(AllDayChangeDomainModel.TurnOn)

        assertEquals(
            ChangeAllDayResultDomainModel.Overlaps(
                requested = AttackRangeDomainModel(WHOLE_20_START, WHOLE_20_END),
                attacks = listOf(other.range),
                mergeable = true
            ),
            actual
        )
    }

    @Test
    fun `Given Tashkent's attack and a phone in Berlin when turning on then Tashkent's day`() {
        given(getCurrentTimeRepository.currentTime())
            .willReturn(CurrentTimeDomainModel(FIXTURE_NOW, ZoneId.of("Europe/Berlin")))
        givenAttack(timed())

        change(AllDayChangeDomainModel.TurnOn)

        verify(updateAttackTimesRepository)
            .updateAttackTimes("a", WHOLE_20_START, WHOLE_20_END, emptyList())
    }

    @Test
    fun `Given storage is full when turning on then storage full`() {
        givenAttack(timed())
        given(updateAttackTimesRepository.updateAttackTimes(any(), any(), anyOrNull(), any()))
            .willReturn(WriteResultDomainModel.StorageFull)

        assertEquals(
            ChangeAllDayResultDomainModel.StorageFull,
            change(AllDayChangeDomainModel.TurnOn)
        )
    }

    @Test
    fun `Given the write fails when turning on then failed`() {
        givenAttack(timed())
        given(updateAttackTimesRepository.updateAttackTimes(any(), any(), anyOrNull(), any()))
            .willReturn(WriteResultDomainModel.Failed)

        assertEquals(ChangeAllDayResultDomainModel.Failed, change(AllDayChangeDomainModel.TurnOn))
    }

    @Test
    fun `Given the overlap lookup fails when turning on then failed and nothing is written`() {
        givenAttack(timed())
        given(findOverlappingAttacksRepository.overlappingAttacks(anyOrNull(), any(), any()))
            .willReturn(OverlapLookupResultDomainModel.Failed)

        assertEquals(ChangeAllDayResultDomainModel.Failed, change(AllDayChangeDomainModel.TurnOn))
        verifyNothingWritten()
    }

    @Test
    fun `Given the attack is gone when turning on then not found`() {
        given(getAttackDetailsRepository.attackDetails("a"))
            .willReturn(AttackDetailsLookupResultDomainModel.NotFound)

        assertEquals(
            ChangeAllDayResultDomainModel.NotFound,
            change(AllDayChangeDomainModel.TurnOn)
        )
    }

    @Test
    fun `Given the attack cannot be read when turning on then failed`() {
        given(getAttackDetailsRepository.attackDetails("a"))
            .willReturn(AttackDetailsLookupResultDomainModel.Failed)

        assertEquals(ChangeAllDayResultDomainModel.Failed, change(AllDayChangeDomainModel.TurnOn))
    }

    @Test
    fun `Given an attack ending seconds into the day when turning on then named, not snapped`() {
        // Snapping would store 00:00:30 to 23:59, which is not all day (change 69 review finding 2).
        givenAttack(timed())
        val other = attackDetails(
            "b",
            WHOLE_20_START.minusSeconds(3_600),
            WHOLE_20_START.plusSeconds(30)
        )
        given(
            findOverlappingAttacksRepository.overlappingAttacks("a", WHOLE_20_START, WHOLE_20_END)
        ).willReturn(OverlapLookupResultDomainModel.Found(listOf(other)))

        val actual = change(AllDayChangeDomainModel.TurnOn)

        assertEquals(
            ChangeAllDayResultDomainModel.Overlaps(
                requested = AttackRangeDomainModel(WHOLE_20_START, WHOLE_20_END),
                attacks = listOf(other.range)
            ),
            actual
        )
        verifyNothingWritten()
    }
}
