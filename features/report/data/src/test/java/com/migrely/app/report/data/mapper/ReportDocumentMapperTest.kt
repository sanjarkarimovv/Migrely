package com.migrely.app.report.data.mapper

import com.migrely.app.datasource.report.model.ReportBlockDataModel
import com.migrely.app.datasource.report.model.ReportDayLevelDataModel
import com.migrely.app.datasource.report.model.ReportPaperDataModel
import com.migrely.app.report.data.strings.EnglishReportStrings
import com.migrely.app.report.data.strings.ReportStrings
import com.migrely.app.report.data.strings.ReportText
import com.migrely.app.report.domain.model.ReportAttackDomainModel
import com.migrely.app.report.domain.model.ReportBuiltInTagDomainModel
import com.migrely.app.report.domain.model.ReportDatesDomainModel
import com.migrely.app.report.domain.model.ReportDayLevelDomainModel
import com.migrely.app.report.domain.model.ReportDomainModel
import com.migrely.app.report.domain.model.ReportLanguageDomainModel
import com.migrely.app.report.domain.model.ReportMedicationCategoryDomainModel
import com.migrely.app.report.domain.model.ReportMedicationDomainModel
import com.migrely.app.report.domain.model.ReportMedicationKindDomainModel
import com.migrely.app.report.domain.model.ReportMonthCountsDomainModel
import com.migrely.app.report.domain.model.ReportMonthDomainModel
import com.migrely.app.report.domain.model.ReportMonthRowDomainModel
import com.migrely.app.report.domain.model.ReportNoteDomainModel
import com.migrely.app.report.domain.model.ReportPainLevelDomainModel
import com.migrely.app.report.domain.model.ReportSummaryDomainModel
import com.migrely.app.report.domain.model.ReportTagDomainModel
import java.time.Instant
import java.time.LocalDate
import java.time.YearMonth
import java.time.ZoneId
import java.time.ZoneOffset
import java.time.chrono.IsoChronology
import java.time.format.DateTimeFormatterBuilder
import java.time.format.FormatStyle
import java.util.Locale
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Assert.assertSame
import org.junit.Assert.assertTrue
import org.junit.Test

private val TASHKENT: ZoneId = ZoneId.of("Asia/Tashkent")
private val SUMMARY = ReportSummaryDomainModel(
    days = 92,
    migraineDays = 18,
    migraineDaysPerMonth = 5.9,
    attacksStarted = 4,
    attackMedicationDays = 9,
    attackMedicationDaysPerMonth = 2.9,
    overuseSpans = listOf(
        ReportDatesDomainModel(LocalDate.of(2026, 7, 28), LocalDate.of(2026, 8, 26))
    ),
    bedRestAttacks = 2,
    averagePeak = ReportPainLevelDomainModel.Moderate,
    chronic = false
)

private fun monthRow(month: Int, from: Int, to: Int, counts: ReportMonthCountsDomainModel) =
    ReportMonthRowDomainModel(
        YearMonth.of(2026, month),
        ReportDatesDomainModel(LocalDate.of(2026, month, from), LocalDate.of(2026, month, to)),
        counts
    )

/** The spec's 3-month report made on 11 December 2026: 12 September to 11 December (D315). */
private val MONTH_ROWS = listOf(
    monthRow(9, 12, 30, ReportMonthCountsDomainModel.Counted(4, 3)),
    monthRow(10, 1, 31, ReportMonthCountsDomainModel.Counted(9, 7)),
    monthRow(11, 1, 30, ReportMonthCountsDomainModel.NothingLogged),
    monthRow(12, 1, 11, ReportMonthCountsDomainModel.Counted(2, 2))
)

private fun attack(zone: ZoneId, end: Instant?) = ReportAttackDomainModel(
    start = Instant.parse("2026-10-20T04:00:00Z"),
    zone = zone,
    end = end,
    peakIntensity = 7,
    functionalImpact = 3,
    note = null,
    locations = listOf(ReportTagDomainModel.BuiltIn(ReportBuiltInTagDomainModel.LeftSide)),
    symptoms = listOf(
        ReportTagDomainModel.BuiltIn(ReportBuiltInTagDomainModel.Nausea),
        ReportTagDomainModel.Typed("Ko‘ngil aynishi")
    ),
    triggers = listOf(ReportTagDomainModel.BuiltIn(ReportBuiltInTagDomainModel.Stress)),
    medications = listOf("Ibuprofen 400 mg")
)

private fun report(
    medications: List<ReportMedicationDomainModel> = emptyList(),
    notes: List<ReportNoteDomainModel> = emptyList(),
    attacks: List<ReportAttackDomainModel> =
        listOf(attack(TASHKENT, Instant.parse("2026-10-20T06:15:00Z"))),
    includeCredit: Boolean = true,
    monthRows: List<ReportMonthRowDomainModel> = emptyList()
) = ReportDomainModel(
    dates = ReportDatesDomainModel(LocalDate.of(2026, 7, 26), LocalDate.of(2026, 10, 25)),
    madeOn = LocalDate.of(2026, 10, 25),
    summary = SUMMARY,
    monthRows = monthRows,
    months = listOf(
        ReportMonthDomainModel(
            YearMonth.of(2026, 10),
            List(31) {
                ReportDayLevelDomainModel.Severe
            }
        )
    ),
    attacks = attacks,
    medications = medications,
    notes = notes,
    includeCredit = includeCredit,
    language = ReportLanguageDomainModel.English
)

/**
 * What Android's DateFormat.getBestDateTimePattern gives in English: Java's medium date is the same pattern ("d MMM y"
 * in en-GB, "MMM d, y" in en-US).
 */
private fun bestPattern(locale: Locale, skeleton: String): String = when (skeleton) {
    "Hm" -> "HH:mm"
    "hm" -> "h:mm a"
    "yMMMd" -> DateTimeFormatterBuilder.getLocalizedDateTimePattern(
        FormatStyle.MEDIUM,
        null,
        IsoChronology.INSTANCE,
        locale
    )
    else -> "MMMM y"
}

class ReportDocumentMapperTest {
    private var locale: Locale = Locale.UK
    private var is24Hour = true
    private val intervals = mutableListOf<Pair<LocalDate, LocalDate>>()
    private val classUnderTest = ReportDocumentMapper(
        ReportDateTimeFormatter(
            is24HourFormat = { is24Hour },
            bestDateTimePattern = ::bestPattern,
            dateInterval = { from, to, _ ->
                intervals += from to to
                "${from.dayOfMonth}to${to.dayOfMonth}${from.month}"
            }
        )
    )

    private fun document(
        report: ReportDomainModel,
        paper: ReportPaperDataModel = ReportPaperDataModel.A4
    ) = classUnderTest.toData(report, paper, TASHKENT, EnglishReportStrings(locale))

    private fun blocks(report: ReportDomainModel) = document(report).blocks

    @Test
    fun `When mapping then the file, paper, footer and page limit`() {
        val document = document(report(), ReportPaperDataModel.Letter)

        assertEquals("migrely-report-2026-10-25.pdf", document.fileName)
        assertEquals(ReportPaperDataModel.Letter, document.paper)
        assertEquals("Patient-entered data. Not a diagnosis.", document.footer)
        assertEquals("Page 2 of 5", document.pageLabel.format(2, 5))
        assertEquals(50, document.maxPages)
    }

    @Test
    fun `Given the credit switch on then the final approved credit line, word for word`() {
        val document = document(report())

        // The text medical-reviewer and legal passed (design "Final copy"); a change goes back to them first.
        assertEquals(
            "Made with Migrely, a personal migraine diary app. Not a medical device. migrely.health",
            document.credit
        )
    }

    @Test
    fun `Given the credit switch off then no credit line, and the disclaimer stays`() {
        val document = document(report(includeCredit = false))

        assertEquals(null, document.credit)
        assertEquals("Patient-entered data. Not a diagnosis.", document.footer)
    }

    @Test
    fun `When mapping the summary then the overuse label names the threshold, not a limit`() {
        val facts = blocks(report()).filterIsInstance<ReportBlockDataModel.Facts>().single().facts

        assertEquals(
            "30-day spans reaching an ICHD-3 8.2 medication-day threshold",
            facts[3].label
        )
        assertEquals(
            emptyList<String>(),
            facts.map { it.label }.filter { it.contains("limit", ignoreCase = true) }
        )
    }

    @Test
    fun `When mapping the summary then the doctor's numbers, read in words`() {
        val facts = blocks(report()).filterIsInstance<ReportBlockDataModel.Facts>().single().facts

        assertEquals(
            listOf(
                "5.9 (18 days in all)",
                "4",
                "2.9 (9 days in all)",
                "28 Jul 2026 to 26 Aug 2026",
                "2",
                "Moderate",
                "No"
            ),
            facts.map { it.value }
        )
        assertTrue(
            (blocks(report())[1] as ReportBlockDataModel.Paragraph).text
                .startsWith("26 Jul 2026 to 25 Oct 2026 (92 days).")
        )
    }

    @Test
    fun `When mapping an attack then its time in its own zone, named when not the phone's`() {
        val tables = blocks(
            report(
                attacks = listOf(
                    attack(ZoneId.of("Asia/Tokyo"), null),
                    attack(TASHKENT, Instant.parse("2026-10-20T06:15:00Z"))
                )
            )
        ).filterIsInstance<ReportBlockDataModel.Table>()

        val rows = tables.first().rows
        assertEquals(
            listOf("20 Oct 2026, 13:00 (Asia/Tokyo)", "In progress", "7 · Severe", "Bed rest"),
            rows[0].take(4)
        )
        assertEquals(
            listOf(
                "20 Oct 2026, 09:00",
                "2 h 15 min",
                "7 · Severe",
                "Bed rest",
                "Left side",
                "Nausea, Ko‘ngil aynishi",
                "Stress",
                // A dose's number and unit stay on one line (store polish).
                "Ibuprofen 400${Char(0x00A0)}mg"
            ),
            rows[1]
        )
        assertTrue(
            tables.first().shortenedNote!!.format(
                10,
                900
            ).startsWith("Showing the latest 10 of 900")
        )
    }

    @Test
    fun `Given no medications and no notes then a line instead, and no notes section`() {
        val blocks = blocks(report())

        assertTrue(
            blocks.contains(
                ReportBlockDataModel.Paragraph("No medication was logged in this period.")
            )
        )
        assertTrue(blocks.none { it == ReportBlockDataModel.Heading("Notes") })
        assertEquals(
            ReportDayLevelDataModel.Severe,
            blocks.filterIsInstance<ReportBlockDataModel.HeatMap>().single()
                .months.single().levels.first()
        )
    }

    @Test
    fun `Given a phone in the UK then the calendar's weeks start on Monday`() {
        val heatMap = blocks(report()).filterIsInstance<ReportBlockDataModel.HeatMap>().single()

        assertEquals(listOf("M", "T", "W", "T", "F", "S", "S"), heatMap.weekdays)
        // 1 October 2026 is a Thursday.
        assertEquals(3, heatMap.months.single().leadingEmptyDays)
    }

    @Test
    fun `Given a phone in the US then the calendar's weeks start on Sunday, as the app's do`() {
        locale = Locale.US

        val heatMap = blocks(report()).filterIsInstance<ReportBlockDataModel.HeatMap>().single()

        assertEquals(listOf("S", "M", "T", "W", "T", "F", "S"), heatMap.weekdays)
        assertEquals(4, heatMap.months.single().leadingEmptyDays)
    }

    @Test
    fun `Given medications and notes then their tables`() {
        val tables = blocks(
            report(
                medications = listOf(
                    ReportMedicationDomainModel(
                        "Ibuprofen",
                        ReportMedicationKindDomainModel.Acute,
                        ReportMedicationCategoryDomainModel.SimplePainkiller,
                        3,
                        2,
                        3,
                        2
                    ),
                    ReportMedicationDomainModel(
                        "Topiramate",
                        ReportMedicationKindDomainModel.Preventive,
                        null,
                        1,
                        1,
                        0,
                        0
                    )
                ),
                notes = listOf(
                    ReportNoteDomainModel(LocalDate.of(2026, 10, 7), "Stress at work", 0)
                )
            )
        ).filterIsInstance<ReportBlockDataModel.Table>()

        assertEquals(
            listOf(
                listOf("Ibuprofen", "Simple painkiller", "3", "2", "2 of 3 answers"),
                listOf("Topiramate", "Preventive", "1", "1", "Not asked")
            ),
            tables[1].rows
        )
        assertEquals(listOf(listOf("7 Oct 2026", "Stress at work")), tables[2].rows)
    }

    @Test
    fun `Given notes then they follow the migraines table, each with its migraine's row`() {
        val tables = blocks(
            report(
                attacks = List(3) { attack(TASHKENT, Instant.parse("2026-10-20T06:15:00Z")) },
                notes = listOf(
                    ReportNoteDomainModel(LocalDate.of(2026, 10, 20), "Stress at work", 0),
                    ReportNoteDomainModel(LocalDate.of(2026, 10, 20), "Little sleep", 2)
                )
            )
        ).filterIsInstance<ReportBlockDataModel.Table>()
        val migraines = tables.first()
        val follows = tables.last().follows!!

        // The writer finds the table by identity, so it is the one in the blocks (D84).
        assertSame(migraines, follows.table)
        assertEquals(listOf(0, 2), follows.owners)
        assertEquals(
            "Notes from the latest 165 migraines.",
            String.format(Locale.ENGLISH, follows.shortenedNote, 165)
        )
        assertNull(tables.last().shortenedNote)
    }

    @Test
    fun `Given a period under four weeks then totals, not a month's average`() {
        val short = report().copy(summary = SUMMARY.copy(days = 10))

        val facts = blocks(short).filterIsInstance<ReportBlockDataModel.Facts>().single().facts

        assertEquals("Migraine days" to "18 days in all", facts[0].label to facts[0].value)
        assertEquals(
            "Days with attack medication" to "9 days in all",
            facts[2].label to facts[2].value
        )
    }

    @Test
    fun `Given no migraine in the period then a line instead of an empty table`() {
        val blocks = blocks(report(attacks = emptyList()))

        assertTrue(
            blocks.contains(
                ReportBlockDataModel.Paragraph("No migraine was logged in this period.")
            )
        )
        assertTrue(
            blocks.none {
                it is ReportBlockDataModel.Table &&
                    it.columns.first().title == "Start"
            }
        )
    }

    @Test
    fun `When mapping migraines then Peak has room for its level beside the number`() {
        val table = blocks(report()).filterIsInstance<ReportBlockDataModel.Table>().first()

        // Peak's 1.2 of 10.2 is 60.6 pt of A4's 515; "4 · Moderate" takes about 48 pt at 8.5 pt in Roboto.
        assertEquals(
            listOf(
                "Start" to 1.5f,
                "Duration" to 1f,
                "Peak" to 1.2f,
                "Impact" to 1f,
                "Where it hurts" to 1.3f,
                "Symptoms" to 1.4f,
                "Triggers" to 1.4f,
                "Medications" to 1.4f
            ),
            table.columns.map { it.title to it.weight }
        )
    }

    @Test
    fun `Given a 12-hour phone in the US then the migraine's time as the app shows it`() {
        locale = Locale.US
        is24Hour = false

        val rows = blocks(report()).filterIsInstance<ReportBlockDataModel.Table>().first().rows

        // The US date is the US form since 1.7.0, as the app prints it (ux 170-language section 2).
        assertEquals("Oct 20, 2026, 9:00\u00A0AM", rows.single().first())
    }

    @Test
    fun `Given a migraine that began before the period then its row says so`() {
        val before = attack(TASHKENT, null).copy(start = Instant.parse("2026-07-25T18:00:00Z"))

        val rows = blocks(
            report(attacks = listOf(before))
        ).filterIsInstance<ReportBlockDataModel.Table>().first().rows

        assertEquals("25 Jul 2026, 23:00, began before the period", rows.single().first())
    }

    @Test
    fun `Given a zone this phone does not know then the row names it as stored, in UTC`() {
        val unknown = attack(ZoneOffset.UTC, null).copy(unknownZoneName = "Mars/Olympus")

        val rows = blocks(
            report(attacks = listOf(unknown))
        ).filterIsInstance<ReportBlockDataModel.Table>().first().rows

        assertEquals("20 Oct 2026, 04:00 (Mars/Olympus, shown in UTC)", rows.single().first())
    }

    @Test
    fun `Given an all-day migraine then its row shows its date, all day, and All day`() {
        // 20 October 00:00 to 23:59 in Tashkent (BRD D308, EC-ATK-31), beside a timed one.
        val allDay = attack(TASHKENT, Instant.parse("2026-10-20T18:59:00Z"))
            .copy(start = Instant.parse("2026-10-19T19:00:00Z"))
        val timed = attack(TASHKENT, Instant.parse("2026-10-20T07:00:00Z"))

        val rows = blocks(
            report(attacks = listOf(allDay, timed))
        ).filterIsInstance<ReportBlockDataModel.Table>().first().rows

        assertEquals(listOf("20 Oct 2026, all day", "All day", "7 · Severe"), rows[0].take(3))
        assertEquals(listOf("20 Oct 2026, 09:00", "3 h 0 min"), rows[1].take(2))
    }

    @Test
    fun `Given 00_00 to 23_59 in a zone this phone does not know then times in UTC, not all day`() {
        val unknown = attack(ZoneOffset.UTC, Instant.parse("2026-10-20T23:59:00Z"))
            .copy(start = Instant.parse("2026-10-20T00:00:00Z"), unknownZoneName = "Mars/Olympus")

        val rows = blocks(
            report(attacks = listOf(unknown))
        ).filterIsInstance<ReportBlockDataModel.Table>().first().rows

        assertEquals(
            listOf("20 Oct 2026, 00:00 (Mars/Olympus, shown in UTC)", "23 h 59 min"),
            rows.single().take(2)
        )
    }

    @Test
    fun `Given a total of 0 then the zero line, not the plural, in every language (ux 170)`() {
        val strings = object : ReportStrings by EnglishReportStrings(Locale.UK) {
            override fun text(text: ReportText, vararg arguments: Any): String = if (text ==
                ReportText.DaysInAllZero
            ) {
                "ZERO"
            } else {
                EnglishReportStrings().text(text, *arguments)
            }
        }
        val quiet = report().copy(
            summary = SUMMARY.copy(
                migraineDays = 0,
                migraineDaysPerMonth = 0.0,
                attackMedicationDays = 0
            )
        )

        val facts = classUnderTest.toData(quiet, ReportPaperDataModel.A4, TASHKENT, strings).blocks
            .filterIsInstance<ReportBlockDataModel.Facts>().single().facts

        assertEquals(listOf("0.0 (ZERO)", "2.9 (ZERO)"), listOf(facts[0].value, facts[2].value))
    }

    @Test
    fun `Given one day, or one answer, then the singular`() {
        val one = report(
            medications = listOf(
                ReportMedicationDomainModel(
                    "Ibuprofen",
                    ReportMedicationKindDomainModel.Acute,
                    ReportMedicationCategoryDomainModel.Triptan,
                    1,
                    1,
                    1,
                    1
                )
            )
        ).copy(summary = SUMMARY.copy(days = 1, migraineDays = 1))
        val blocks = blocks(one)

        assertTrue((blocks[1] as ReportBlockDataModel.Paragraph).text.contains("(1 day)."))
        assertEquals(
            "1 day in all",
            blocks.filterIsInstance<ReportBlockDataModel.Facts>().single().facts[0].value
        )
        assertEquals(
            "1 of 1 answer",
            blocks.filterIsInstance<ReportBlockDataModel.Table>()[1].rows.single().last()
        )
    }

    @Test
    fun `Given a report locale with a decimal comma then averages use it, with one decimal`() {
        locale = Locale.GERMANY

        val facts = blocks(report()).filterIsInstance<ReportBlockDataModel.Facts>().single().facts

        assertEquals("5,9 (18 days in all)", facts[0].value)
        assertEquals("2,9 (9 days in all)", facts[2].value)
    }

    @Test
    fun `Given months then Month by month after the summary and before the calendar (D315)`() {
        val blocks = blocks(report(monthRows = MONTH_ROWS))

        assertEquals(
            listOf(
                "Title",
                "Paragraph",
                "Heading",
                "Facts",
                "Heading",
                "Table",
                "Heading",
                "HeatMap"
            ),
            blocks.take(8).map { it::class.simpleName }
        )
        assertEquals(ReportBlockDataModel.Heading("Month by month"), blocks[4])
        assertEquals(ReportBlockDataModel.Heading("Calendar"), blocks[6])
    }

    @Test
    fun `Given months then four columns by ux's weights, never shortened`() {
        val table = blocks(report(monthRows = MONTH_ROWS))[5] as ReportBlockDataModel.Table

        assertEquals(
            listOf(
                "Month" to 1.2f,
                "Days in this report" to 1f,
                "Migraine days" to 1f,
                "Days with attack medication" to 1.4f
            ),
            table.columns.map { it.title to it.weight }
        )
        assertNull(table.shortenedNote)
        assertNull(table.follows)
    }

    /** Whole months keep the calendar's title; a month in part names its dates; no record is "Nothing logged". */
    @Test
    fun `Given months then each row's month, days and counts, a range for a month in part`() {
        val table = blocks(report(monthRows = MONTH_ROWS))[5] as ReportBlockDataModel.Table

        assertEquals(
            listOf(
                listOf("12to30SEPTEMBER", "19", "4", "3"),
                listOf("October 2026", "31", "9", "7"),
                listOf("November 2026", "30", "Nothing logged", "Nothing logged"),
                listOf("1to11DECEMBER", "11", "2", "2")
            ),
            table.rows
        )
        assertEquals(
            listOf(
                LocalDate.of(2026, 9, 12) to LocalDate.of(2026, 9, 30),
                LocalDate.of(2026, 12, 1) to LocalDate.of(2026, 12, 11)
            ),
            intervals
        )
    }

    @Test
    fun `Given one day of each month then a range of that one day each (EC-REP-38)`() {
        val rows = listOf(
            monthRow(11, 30, 30, ReportMonthCountsDomainModel.Counted(0, 0)),
            monthRow(12, 1, 1, ReportMonthCountsDomainModel.Counted(1, 0))
        )

        val table = blocks(report(monthRows = rows))[5] as ReportBlockDataModel.Table

        assertEquals(listOf("30to30NOVEMBER", "1to1DECEMBER"), table.rows.map { it.first() })
        assertEquals(listOf("1", "1"), table.rows.map { it[1] })
    }

    @Test
    fun `Given one month then no Month by month, and the calendar follows the summary`() {
        val blocks = blocks(report())

        assertEquals(ReportBlockDataModel.Heading("Calendar"), blocks[4])
        assertTrue(blocks.none { it == ReportBlockDataModel.Heading("Month by month") })
        assertEquals(emptyList<Pair<LocalDate, LocalDate>>(), intervals)
    }

    @Test
    fun `Given German or French then the counts are the locale's integers`() {
        listOf(Locale.GERMANY, Locale.FRANCE).forEach {
            locale = it

            val table = blocks(report(monthRows = MONTH_ROWS))[5] as ReportBlockDataModel.Table

            assertEquals(listOf("31", "9", "7"), table.rows[1].drop(1))
            assertEquals(listOf("11", "2", "2"), table.rows[3].drop(1))
        }
    }
}
