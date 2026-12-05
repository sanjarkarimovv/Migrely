package com.migrely.app.attack.presentation.mapper

import com.migrely.app.attack.domain.model.AllDaySwitchDomainModel
import com.migrely.app.attack.domain.model.AttackRangeDomainModel
import com.migrely.app.attack.domain.model.PastAttackDraftDomainModel
import com.migrely.app.attack.presentation.model.AllDaySwitchPresentationModel
import com.migrely.app.attack.presentation.model.AttackRangePresentationModel
import com.migrely.app.attack.presentation.model.PastAttackDraftPresentationModel
import org.junit.Assert.assertEquals
import org.junit.Test
import java.time.Instant
import java.time.LocalDate
import java.time.ZoneId

private val START: Instant = Instant.parse("2026-10-23T09:00:00Z")
private val END: Instant = Instant.parse("2026-10-23T11:00:00Z")

class RangeAndDraftPresentationMapperTest {
    @Test
    fun `An ended range keeps both times`() {
        assertEquals(
            AttackRangePresentationModel(START, END),
            AttackRangePresentationMapper().toPresentation(AttackRangeDomainModel(START, END))
        )
    }

    @Test
    fun `A range in progress keeps an empty end`() {
        assertEquals(
            AttackRangePresentationModel(START, null),
            AttackRangePresentationMapper().toPresentation(AttackRangeDomainModel(START, null))
        )
    }

    @Test
    fun `A draft keeps its times, zone and latest all-day date`() {
        val zone = ZoneId.of("Asia/Tashkent")

        assertEquals(
            PastAttackDraftPresentationModel(START, END, zone, LocalDate.parse("2026-10-22")),
            PastAttackDraftPresentationMapper().toPresentation(
                PastAttackDraftDomainModel(START, END, zone, LocalDate.parse("2026-10-22"))
            )
        )
    }

    @Test
    fun `The all-day switch keeps its state, date and latest date`() {
        val date = LocalDate.parse("2026-10-20")
        val latest = LocalDate.parse("2026-10-22")
        val mapper = AllDaySwitchPresentationMapper()

        assertEquals(
            listOf(
                AllDaySwitchPresentationModel.NotOffered,
                AllDaySwitchPresentationModel.NotYet,
                AllDaySwitchPresentationModel.Off,
                AllDaySwitchPresentationModel.On(date, latest)
            ),
            listOf(
                AllDaySwitchDomainModel.NotOffered,
                AllDaySwitchDomainModel.NotYet,
                AllDaySwitchDomainModel.Off,
                AllDaySwitchDomainModel.On(date, latest)
            ).map(mapper::toPresentation)
        )
    }
}
