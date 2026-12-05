package com.migrely.app.history.presentation.mapper

import com.migrely.app.history.domain.model.HistoryAttackDomainModel
import com.migrely.app.history.domain.model.HistoryDayDomainModel
import com.migrely.app.history.domain.model.HistoryMonthDomainModel
import com.migrely.app.history.domain.model.MonthStatsDomainModel
import com.migrely.app.history.presentation.mapper.MonthStatsPresentationMapper
import com.migrely.app.history.presentation.mapper.PainLevelPresentationMapper
import com.migrely.app.history.presentation.model.DaySkyPresentationModel
import com.migrely.app.history.presentation.model.HistoryAttackPresentationModel
import com.migrely.app.history.presentation.model.PeakPresentationModel
import java.time.Instant
import java.time.LocalDate
import java.time.YearMonth
import java.time.ZoneId
import org.junit.Assert.assertEquals
import org.junit.Test
import org.junit.runner.RunWith
import org.junit.runners.Parameterized

private val ZONE: ZoneId = ZoneId.of("Asia/Tashkent")
private val START: Instant = Instant.parse("2026-10-14T05:00:00Z")
private val END: Instant = Instant.parse("2026-10-14T06:00:00Z")
private val TODAY: LocalDate = LocalDate.parse("2026-10-23")
private val OCTOBER: YearMonth = YearMonth.of(2026, 10)

private fun attack(peak: Int?, end: Instant? = END) =
    HistoryAttackDomainModel("a", START, ZONE, end, peak)

private val classUnderTest = HistoryMonthPresentationMapper(
    HistoryAttackPresentationMapper(),
    IntensityLevelPresentationMapper(PainLevelPresentationMapper()),
    MonthStatsPresentationMapper(PainLevelPresentationMapper())
)

private fun month(
    days: List<HistoryDayDomainModel> = emptyList(),
    attacks: List<HistoryAttackDomainModel> = emptyList(),
    shown: YearMonth = OCTOBER,
    earliest: YearMonth = YearMonth.of(2026, 8),
    periodTracking: Boolean = true
) = HistoryMonthDomainModel(
    shown,
    TODAY,
    earliest,
    true,
    days,
    attacks,
    MonthStatsDomainModel(0, 0, 0, null, 0, chronic = false, progress = null),
    periodTracking = periodTracking
)

@RunWith(Parameterized::class)
class HistoryMonthPresentationMapperDayTest(
    private val date: String,
    private val attacks: List<HistoryAttackDomainModel>,
    private val expectedSky: DaySkyPresentationModel,
    private val expectedPeak: PeakPresentationModel?
) {
    companion object {
        @JvmStatic
        @Parameterized.Parameters(name = "{0} {1} -> {2}, {3}")
        fun data(): Collection<Array<Any?>> = listOf(
            arrayOf("2026-10-06", emptyList<Any>(), DaySkyPresentationModel.NothingLogged, null),
            arrayOf("2026-10-23", emptyList<Any>(), DaySkyPresentationModel.NothingLogged, null),
            arrayOf("2026-10-25", emptyList<Any>(), DaySkyPresentationModel.Future, null),
            arrayOf(
                "2026-10-14",
                listOf(attack(3)),
                DaySkyPresentationModel.Hazy,
                PeakPresentationModel.Mild
            ),
            arrayOf(
                "2026-10-14",
                listOf(attack(6)),
                DaySkyPresentationModel.Cloudy,
                PeakPresentationModel.Moderate
            ),
            arrayOf(
                "2026-10-14",
                listOf(attack(3), attack(8)),
                DaySkyPresentationModel.Storm,
                PeakPresentationModel.Severe
            ),
            arrayOf(
                "2026-10-14",
                listOf(attack(null)),
                DaySkyPresentationModel.Cloudy,
                PeakPresentationModel.NotRecorded
            ),
            arrayOf(
                "2026-10-14",
                listOf(attack(2), attack(null)),
                DaySkyPresentationModel.Cloudy,
                PeakPresentationModel.Mild
            ),
            arrayOf(
                "2026-10-14",
                listOf(attack(9), attack(null)),
                DaySkyPresentationModel.Storm,
                PeakPresentationModel.Severe
            ),
            arrayOf(
                "2026-10-23",
                listOf(attack(9), attack(4, end = null)),
                DaySkyPresentationModel.Rain,
                PeakPresentationModel.Severe
            ),
            // An attack logged in a zone ahead of the device can touch a day the device has not reached (design risks).
            arrayOf(
                "2026-10-24",
                listOf(attack(5)),
                DaySkyPresentationModel.Cloudy,
                PeakPresentationModel.Moderate
            )
        )
    }

    @Test
    fun `When mapping a day then sky and peak follow the data`() {
        val day = HistoryDayDomainModel(LocalDate.parse(date), attacks)

        val actual = classUnderTest.toPresentation(month(days = listOf(day))).days.single()

        assertEquals(expectedSky, actual.sky)
        assertEquals(expectedPeak, actual.peak)
        assertEquals(attacks.size, actual.attacks.size)
    }
}

class HistoryMonthPresentationMapperTest {
    private fun mappedDay(day: HistoryDayDomainModel) =
        classUnderTest.toPresentation(month(days = listOf(day))).days.single()

    @Test
    fun `Given a past day with attack medication only when mapping then logged without a sky`() {
        val actual = mappedDay(
            HistoryDayDomainModel(
                LocalDate.parse("2026-10-20"),
                emptyList(),
                attackMedication = true
            )
        )

        assertEquals(DaySkyPresentationModel.MedicationOnly, actual.sky)
        assertEquals(null, actual.peak)
        assertEquals(true, actual.attackMedication)
    }

    @Test
    fun `Given today with attack medication only when mapping then logged without a sky`() {
        val actual = mappedDay(
            HistoryDayDomainModel(TODAY, emptyList(), attackMedication = true)
        )

        assertEquals(DaySkyPresentationModel.MedicationOnly, actual.sky)
    }

    @Test
    fun `Given attack medication on a migraine day when mapping then the attack's sky`() {
        val actual = mappedDay(
            HistoryDayDomainModel(
                LocalDate.parse("2026-10-14"),
                listOf(attack(8)),
                attackMedication = true
            )
        )

        assertEquals(DaySkyPresentationModel.Storm, actual.sky)
        assertEquals(true, actual.attackMedication)
    }

    @Test
    fun `Given attack medication on a pain-free day when mapping then the clear sky stays`() {
        // The mark is the user's word (BRD D100).
        val actual = mappedDay(
            HistoryDayDomainModel(
                LocalDate.parse("2026-10-06"),
                emptyList(),
                painFree = true,
                attackMedication = true
            )
        )

        assertEquals(DaySkyPresentationModel.Clear, actual.sky)
        assertEquals(true, actual.attackMedication)
    }

    @Test
    fun `Given attack medication on a future day when mapping then still future`() {
        val actual = mappedDay(
            HistoryDayDomainModel(
                LocalDate.parse("2026-10-25"),
                emptyList(),
                attackMedication = true
            )
        )

        assertEquals(DaySkyPresentationModel.Future, actual.sky)
    }

    @Test
    fun `Given a pain-free period day when mapping then a clear sky with both marks`() {
        val day = HistoryDayDomainModel(
            LocalDate.parse("2026-10-06"),
            emptyList(),
            period = true,
            painFree = true
        )

        val actual = classUnderTest.toPresentation(month(days = listOf(day))).days.single()

        assertEquals(DaySkyPresentationModel.Clear, actual.sky)
        assertEquals(
            Triple(true, true, true),
            Triple(actual.period, actual.painFree, actual.painFreeAllowed)
        )
    }

    @Test
    fun `Given a period day with a storm when mapping then the storm, and pain-free not allowed`() {
        val day = HistoryDayDomainModel(
            LocalDate.parse("2026-10-14"),
            listOf(attack(9)),
            period = true
        )

        val actual = classUnderTest.toPresentation(month(days = listOf(day))).days.single()

        assertEquals(DaySkyPresentationModel.Storm, actual.sky)
        assertEquals(
            Triple(true, false, false),
            Triple(actual.period, actual.painFree, actual.painFreeAllowed)
        )
    }

    @Test
    fun `Given a month between the first and the current when mapping then both arrows`() {
        val actual = classUnderTest.toPresentation(month(shown = YearMonth.of(2026, 9)))

        assertEquals(true, actual.hasPreviousMonth)
        assertEquals(true, actual.hasNextMonth)
    }

    @Test
    fun `Given the first month when mapping then no previous month`() {
        val actual = classUnderTest.toPresentation(month(shown = YearMonth.of(2026, 8)))

        assertEquals(false, actual.hasPreviousMonth)
    }

    @Test
    fun `Given the current month when mapping then no next month`() {
        val actual = classUnderTest.toPresentation(month(shown = OCTOBER))

        assertEquals(false, actual.hasNextMonth)
        assertEquals(TODAY, actual.today)
    }

    @Test
    fun `When mapping then the month's attacks keep their order and fields`() {
        val first = HistoryAttackDomainModel("new", END, ZONE, null, null)
        val second = HistoryAttackDomainModel("old", START, ZONE, END, 7)

        val actual = classUnderTest.toPresentation(month(attacks = listOf(first, second)))

        assertEquals(
            listOf(
                HistoryAttackPresentationModel("new", END, ZONE, null, null),
                HistoryAttackPresentationModel("old", START, ZONE, END, 7)
            ),
            actual.attacks
        )
    }

    @Test
    fun `Given an all-day migraine when mapping then it says all day, in its own zone`() {
        // 23 October 00:00 to 23:59 in Tashkent (BRD D308).
        val tashkent = java.time.ZoneId.of("Asia/Tashkent")
        val dayStart = java.time.Instant.parse("2026-10-22T19:00:00Z")
        val allDay = HistoryAttackDomainModel(
            "a",
            dayStart,
            tashkent,
            java.time.Instant.parse("2026-10-23T18:59:00Z"),
            6
        )
        // The same times read in Berlin are not a whole day there, so the zone it was logged in decides.
        val elsewhere = allDay.copy(id = "b", startZone = java.time.ZoneId.of("Europe/Berlin"))

        val actual = classUnderTest.toPresentation(month(attacks = listOf(allDay, elsewhere)))

        assertEquals(listOf(true, false), actual.attacks.map { it.allDay })
    }

    @Test
    fun `Given Track periods is off when mapping then only a marked day offers Period`() {
        val marked =
            HistoryDayDomainModel(LocalDate.parse("2026-10-12"), emptyList(), period = true)
        val unmarked = HistoryDayDomainModel(LocalDate.parse("2026-10-13"), emptyList())

        val off = classUnderTest.toPresentation(
            month(days = listOf(marked, unmarked), periodTracking = false)
        ).days
        val on = classUnderTest.toPresentation(
            month(days = listOf(unmarked), periodTracking = true)
        ).days

        assertEquals(listOf(true, false), off.map { it.periodOffered })
        assertEquals(listOf(true), on.map { it.periodOffered })
    }
}
