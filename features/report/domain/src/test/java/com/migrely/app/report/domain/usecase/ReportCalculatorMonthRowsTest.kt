package com.migrely.app.report.domain.usecase

import com.migrely.app.report.domain.model.ReportAttackDomainModel
import com.migrely.app.report.domain.model.ReportDatesDomainModel
import com.migrely.app.report.domain.model.ReportIntakeDomainModel
import com.migrely.app.report.domain.model.ReportMedicationCategoryDomainModel
import com.migrely.app.report.domain.model.ReportMedicationKindDomainModel
import com.migrely.app.report.domain.model.ReportMonthCountsDomainModel
import com.migrely.app.report.domain.model.ReportMonthCountsDomainModel.Counted
import com.migrely.app.report.domain.model.ReportMonthCountsDomainModel.NothingLogged
import com.migrely.app.report.domain.model.ReportMonthRowDomainModel
import com.migrely.app.report.domain.model.ReportPeriodDomainModel
import com.migrely.app.report.domain.model.ReportRecordsDomainModel
import java.time.Instant
import java.time.LocalDate
import java.time.LocalDateTime
import java.time.YearMonth
import java.time.ZoneId
import kotlin.random.Random
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

private val TASHKENT: ZoneId = ZoneId.of("Asia/Tashkent")
private val NEW_YORK: ZoneId = ZoneId.of("America/New_York")
private val BERLIN: ZoneId = ZoneId.of("Europe/Berlin")

/** 11 December 2026 at noon in Tashkent, the day the spec's 3-month report is made. */
private val TODAY: LocalDate = LocalDate.of(2026, 12, 11)
private val NOW: Instant = TODAY.atTime(12, 0).atZone(TASHKENT).toInstant()

/** 12 September to 11 December 2026. */
private val THREE_MONTHS = ReportPeriodDomainModel.LastMonths(3).datesOn(TODAY)

private fun at(text: String, zone: ZoneId = TASHKENT): Instant =
    LocalDateTime.parse(text).atZone(zone).toInstant()

private fun day(month: Int, day: Int): LocalDate = LocalDate.of(2026, month, day)

private fun dates(from: LocalDate, to: LocalDate) = ReportDatesDomainModel(from, to)

private fun attack(start: String, end: String? = null, zone: ZoneId = TASHKENT) =
    ReportAttackDomainModel(
        start = at(start, zone),
        zone = zone,
        end = end?.let { at(it, zone) },
        peakIntensity = 5,
        functionalImpact = null,
        note = null,
        locations = emptyList(),
        symptoms = emptyList(),
        triggers = emptyList(),
        medications = emptyList()
    )

private fun twoHours(start: String) =
    attack(start, LocalDateTime.parse(start).plusHours(2).toString())

private fun intake(
    taken: String,
    zone: ZoneId = TASHKENT,
    kind: ReportMedicationKindDomainModel = ReportMedicationKindDomainModel.Acute,
    category: ReportMedicationCategoryDomainModel? =
        ReportMedicationCategoryDomainModel.SimplePainkiller
) = ReportIntakeDomainModel("Ibuprofen", kind, category, at(taken, zone), zone, null)

private fun records(
    attacks: List<ReportAttackDomainModel> = emptyList(),
    intakes: List<ReportIntakeDomainModel> = emptyList(),
    painFree: Set<LocalDate> = emptySet()
) = ReportRecordsDomainModel(attacks, intakes, painFree)

private fun List<ReportMonthRowDomainModel>.of(month: Int) =
    single { it.month == YearMonth.of(2026, month) }

private fun ReportMonthCountsDomainModel.counted() = this as Counted

/** The month table's rows (BRD D315, EC-REP-26…38): the period's dates in each month, by the summary's rules. */
class ReportCalculatorMonthRowsTest {
    private val classUnderTest = ReportCalculator(THREE_MONTHS, NOW)

    @Test
    fun `Given three months to 11 December then four rows, oldest first, with their days`() {
        val rows = classUnderTest.monthRows(records(painFree = setOf(TODAY)))

        assertEquals(
            listOf(9, 10, 11, 12).map { YearMonth.of(2026, it) },
            rows.map(ReportMonthRowDomainModel::month)
        )
        assertEquals(listOf(19, 31, 30, 11), rows.map(ReportMonthRowDomainModel::daysInReport))
        assertEquals(
            listOf(
                dates(day(9, 12), day(9, 30)),
                dates(day(10, 1), day(10, 31)),
                dates(day(11, 1), day(11, 30)),
                dates(day(12, 1), TODAY)
            ),
            rows.map(ReportMonthRowDomainModel::dates)
        )
        assertEquals(listOf(false, true, true, false), rows.map { it.isWholeMonth })
    }

    @Test
    fun `Given a period inside one month then no rows (EC-REP-26)`() {
        val november = ReportCalculator(dates(day(11, 3), day(11, 20)), NOW)

        assertEquals(
            emptyList<ReportMonthRowDomainModel>(),
            november.monthRows(records(listOf(twoHours("2026-11-05T09:00"))))
        )
    }

    @Test
    fun `Given 25 November to 5 December then 6 days and 5 days`() {
        val short = ReportCalculator(dates(day(11, 25), day(12, 5)), NOW)

        val rows = short.monthRows(records())

        assertEquals(listOf(6, 5), rows.map(ReportMonthRowDomainModel::daysInReport))
        assertEquals(listOf(false, false), rows.map { it.isWholeMonth })
    }

    @Test
    fun `Given one day of each month then one day each (EC-REP-38)`() {
        val rows = ReportCalculator(dates(day(11, 30), day(12, 1)), NOW).monthRows(records())

        assertEquals(
            listOf(dates(day(11, 30), day(11, 30)), dates(day(12, 1), day(12, 1))),
            rows.map(ReportMonthRowDomainModel::dates)
        )
        assertEquals(listOf(1, 1), rows.map(ReportMonthRowDomainModel::daysInReport))
    }

    @Test
    fun `Given a migraine across the month change then a day in each month (EC-REP-28)`() {
        val rows = classUnderTest.monthRows(
            records(listOf(attack("2026-09-30T22:00", "2026-10-01T03:00")))
        )

        assertEquals(Counted(1, 0), rows.of(9).counts)
        assertEquals(Counted(1, 0), rows.of(10).counts)
    }

    @Test
    fun `Given a migraine that began before the period then only its days in it (EC-REP-28)`() {
        val rows = classUnderTest.monthRows(
            records(listOf(attack("2026-09-10T09:00", "2026-09-13T09:00")))
        )

        assertEquals(Counted(2, 0), rows.of(9).counts)
    }

    @Test
    fun `Given a migraine in progress since yesterday then yesterday and today (EC-REP-28)`() {
        val first = LocalDate.of(2026, 12, 1)
        val calculator = ReportCalculator(
            ReportPeriodDomainModel.LastMonths(3).datesOn(first),
            first.atTime(12, 0).atZone(TASHKENT).toInstant()
        )

        val rows = calculator.monthRows(records(listOf(attack("2026-11-30T20:00"))))

        assertEquals(Counted(1, 0), rows.of(11).counts)
        assertEquals(Counted(1, 0), rows.of(12).counts)
        assertEquals(dates(first, first), rows.of(12).dates)
    }

    @Test
    fun `Given an all-day migraine on 31 October then October only (EC-REP-28)`() {
        val allDay = attack("2026-10-31T00:00", "2026-10-31T23:59")

        val rows = classUnderTest.monthRows(records(listOf(allDay)))

        assertTrue(allDay.isAllDay)
        assertEquals(Counted(1, 0), rows.of(10).counts)
        assertEquals(NothingLogged, rows.of(11).counts)
    }

    @Test
    fun `Given an intake at 23_30 in New York on 31 October then October (EC-REP-30)`() {
        val rows = classUnderTest.monthRows(
            records(intakes = listOf(intake("2026-10-31T23:30", NEW_YORK)))
        )

        assertEquals(Counted(0, 1), rows.of(10).counts)
        assertEquals(NothingLogged, rows.of(11).counts)
    }

    @Test
    fun `Given two intakes in Berlin on the day the clocks went back then one date (EC-REP-30)`() {
        val rows = classUnderTest.monthRows(
            records(
                intakes = listOf(
                    intake("2026-10-25T01:30", BERLIN),
                    intake("2026-10-25T23:30", BERLIN)
                )
            )
        )

        assertEquals(Counted(0, 1), rows.of(10).counts)
    }

    @Test
    fun `Given preventives on 30 dates and a not-sure acute on 3 then 3 (EC-REP-30)`() {
        val preventive = (1..30).map {
            intake(
                "2026-11-%02dT08:00".format(it),
                kind = ReportMedicationKindDomainModel.Preventive,
                category = null
            )
        }
        val notSure = (1..3).map { intake("2026-11-%02dT20:00".format(it), category = null) }

        val rows = classUnderTest.monthRows(records(intakes = preventive + notSure))

        assertEquals(Counted(0, 3), rows.of(11).counts)
    }

    @Test
    fun `Given October whole in the period then its row is History's October (EC-REP-27)`() {
        val attacks = listOf(
            attack("2026-09-30T22:00", "2026-10-01T03:00"),
            twoHours("2026-10-14T09:00"),
            twoHours("2026-10-14T18:00"),
            attack("2026-10-31T22:00", "2026-11-01T02:00")
        )
        val intakes = listOf(intake("2026-10-14T10:00"), intake("2026-10-31T23:00"))

        val october = classUnderTest.monthRows(records(attacks, intakes)).of(10)

        // History's month: every date of October any migraine touched, every acute intake's date in October.
        assertEquals(Counted(3, 2), october.counts)
    }

    @Test
    fun `Given nothing in October's days of the period then nothing logged (EC-REP-29)`() {
        val rows = classUnderTest.monthRows(
            records(
                listOf(twoHours("2026-09-20T09:00")),
                painFree = setOf(day(9, 1))
            )
        )

        assertEquals(NothingLogged, rows.of(10).counts)
        assertEquals(NothingLogged, rows.of(11).counts)
        assertEquals(Counted(1, 0), rows.of(9).counts)
    }

    @Test
    fun `Given a pain-free mark before the period then September is nothing logged`() {
        val rows = classUnderTest.monthRows(records(painFree = setOf(day(9, 1), TODAY)))

        assertEquals(NothingLogged, rows.of(9).counts)
        assertEquals(Counted(0, 0), rows.of(12).counts)
    }

    @Test
    fun `Given only a pain-free mark, or only a preventive, then 0 and 0 (EC-REP-29)`() {
        val rows = classUnderTest.monthRows(
            records(
                painFree = setOf(day(10, 3)),
                intakes = listOf(
                    intake(
                        "2026-11-03T08:00",
                        kind = ReportMedicationKindDomainModel.Preventive,
                        category = null
                    )
                )
            )
        )

        assertEquals(Counted(0, 0), rows.of(10).counts)
        assertEquals(Counted(0, 0), rows.of(11).counts)
    }

    @Test
    fun `Given only attack medication on 4 and 5 October then 0 and 2 (EC-REP-29)`() {
        val rows = classUnderTest.monthRows(
            records(intakes = listOf(intake("2026-10-04T09:00"), intake("2026-10-05T09:00")))
        )

        assertEquals(Counted(0, 2), rows.of(10).counts)
    }

    @Test
    fun `Given 16 migraine days in September and 6 in the period then 6 in 11 days (EC-REP-34)`() {
        val calculator = ReportCalculator(dates(day(9, 20), TODAY), NOW)
        val september = (1..10).map { twoHours("2026-09-%02dT09:00".format(it)) } +
            (20..25).map { twoHours("2026-09-%02dT09:00".format(it)) }
        val records = records(september)

        val row = calculator.monthRows(records).of(9)

        assertEquals(dates(day(9, 20), day(9, 30)), row.dates)
        assertEquals(11, row.daysInReport)
        assertEquals(Counted(6, 0), row.counts)
        assertTrue(calculator.summary(records).chronic)
    }

    @Test
    fun `Given a sharp change then only the counts (EC-REP-33)`() {
        val attacks = (12..14).map { twoHours("2026-09-%02dT09:00".format(it)) } +
            (1..12).map { twoHours("2026-10-%02dT09:00".format(it)) }

        val rows = classUnderTest.monthRows(records(attacks))

        assertEquals(listOf(3, 12), listOf(9, 10).map { rows.of(it).counts.counted().migraineDays })
    }

    /** The rows add up to the summary's totals, whatever the records (EC-REP-28, EC-REP-30). */
    @Test
    fun `Given random records then the rows add up to the summary's totals`() {
        val random = Random(20261212)
        val zones = listOf(TASHKENT, NEW_YORK, BERLIN, ZoneId.of("Pacific/Kiritimati"))
        val origin = LocalDateTime.of(2026, 5, 1, 0, 0)
        repeat(200) { round ->
            val zone = zones[round % zones.size]
            fun moment() = origin.plusMinutes(random.nextLong(0, 60L * 24 * 240)).toString()
            val attacks = List(random.nextInt(0, 40)) {
                val start = moment()
                val end = if (random.nextInt(10) == 0) {
                    null
                } else {
                    LocalDateTime.parse(start).plusMinutes(random.nextLong(30, 60L * 80)).toString()
                }
                attack(start, end, zone)
            }
            val intakes = List(random.nextInt(0, 40)) {
                intake(
                    moment(),
                    zones.random(random),
                    ReportMedicationKindDomainModel.entries.random(random),
                    ReportMedicationCategoryDomainModel.entries.random(random)
                )
            }
            val from = day(6, 1).plusDays(random.nextLong(0, 120))
            val period = dates(from, from.plusDays(random.nextLong(0, 120)))
            val calculator = ReportCalculator(period, NOW)
            val records = records(attacks, intakes)

            val summary = calculator.summary(records)
            val rows = calculator.monthRows(records)

            val counted = rows.map { it.counts }.filterIsInstance<Counted>()
            if (rows.isNotEmpty()) {
                assertEquals("$round", summary.migraineDays, counted.sumOf { it.migraineDays })
                assertEquals(
                    "$round",
                    summary.attackMedicationDays,
                    counted.sumOf { it.medicationDays }
                )
                assertEquals("$round", summary.days, rows.sumOf { it.daysInReport })
            } else {
                assertFalse("$round", YearMonth.from(period.from) != YearMonth.from(period.to))
            }
        }
    }
}
