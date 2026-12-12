package com.migrely.app.report.data.mapper

import com.migrely.app.datasource.report.model.ReportBlockDataModel
import com.migrely.app.datasource.report.model.ReportColumnDataModel
import com.migrely.app.datasource.report.model.ReportDayLevelDataModel
import com.migrely.app.datasource.report.model.ReportDocumentDataModel
import com.migrely.app.datasource.report.model.ReportFactDataModel
import com.migrely.app.datasource.report.model.ReportFollowedTableDataModel
import com.migrely.app.datasource.report.model.ReportHeatMonthDataModel
import com.migrely.app.datasource.report.model.ReportLegendDataModel
import com.migrely.app.datasource.report.model.ReportPaperDataModel
import com.migrely.app.report.data.strings.ReportCount
import com.migrely.app.report.data.strings.ReportStrings
import com.migrely.app.report.data.strings.ReportText
import com.migrely.app.report.domain.model.ReportAttackDomainModel
import com.migrely.app.report.domain.model.ReportDayLevelDomainModel
import com.migrely.app.report.domain.model.ReportDomainModel
import com.migrely.app.report.domain.model.ReportMedicationCategoryDomainModel
import com.migrely.app.report.domain.model.ReportMedicationDomainModel
import com.migrely.app.report.domain.model.ReportMedicationKindDomainModel
import com.migrely.app.report.domain.model.ReportMonthCountsDomainModel
import com.migrely.app.report.domain.model.ReportMonthRowDomainModel
import com.migrely.app.report.domain.model.ReportNoteDomainModel
import com.migrely.app.report.domain.model.ReportPainLevelDomainModel
import com.migrely.app.report.domain.model.ReportTagDomainModel
import java.text.NumberFormat
import java.time.DayOfWeek
import java.time.Duration
import java.time.LocalDate
import java.time.ZoneId
import java.util.Locale

/** At most this many pages; a longer attacks table keeps its latest rows, and the notes theirs (EC-REP-02, D84). */
const val MAXIMUM_REPORT_PAGES = 50

private const val AVERAGE_FROM_DAYS = 28
private const val MILD_UNTIL = 3
private const val MODERATE_UNTIL = 6
private const val MINUTES_PER_HOUR = 60
private const val IMPACT_NONE = 0
private const val IMPACT_LESS_ACTIVE = 1
private const val IMPACT_HAD_TO_STOP = 2
private const val IMPACT_BED_REST = 3
private const val DAYS_PER_WEEK = 7
private const val SEPARATOR = ", "

/**
 * The words of the report (BRD REP-F2, REP-F3, D82, D309). It is a document for a doctor in the report's language:
 * every fixed word comes from [ReportStrings], and its dates, times and numbers follow the report's locale; the user's
 * own words stay as typed. A time is shown in the zone it was logged in, which is named when it is not the phone's
 * [deviceZone]. Weeks and times follow the phone, as in the app (EC-TIM-05).
 */
class ReportDocumentMapper(private val reportDateTimeFormatter: ReportDateTimeFormatter) {
    fun toData(
        report: ReportDomainModel,
        paper: ReportPaperDataModel,
        deviceZone: ZoneId,
        strings: ReportStrings
    ): ReportDocumentDataModel = Writer(strings).document(report, paper, deviceZone)

    /** One report's words, with the strings and the locale it is written in. */
    private inner class Writer(private val strings: ReportStrings) {
        private val locale = strings.locale

        private fun text(text: ReportText, vararg arguments: Any) = strings.text(text, *arguments)

        private fun date(date: LocalDate) = reportDateTimeFormatter.formatDate(date, locale)

        fun document(
            report: ReportDomainModel,
            paper: ReportPaperDataModel,
            deviceZone: ZoneId
        ): ReportDocumentDataModel {
            // One table, which the notes follow, so they keep only the notes of the migraines it keeps (D84).
            val attacksTable = if (report.attacks.isEmpty()) {
                null
            } else {
                attacksTable(
                    report,
                    deviceZone
                )
            }
            return ReportDocumentDataModel(
                fileName = "migrely-report-${report.madeOn}.pdf",
                paper = paper,
                footer = text(ReportText.Footer),
                pageLabel = text(ReportText.Page),
                maxPages = MAXIMUM_REPORT_PAGES,
                credit = if (report.includeCredit) text(ReportText.Credit) else null,
                blocks =
                summary(report) + monthTable(report) + calendar(report) + attacks(attacksTable) +
                    medications(report) + notes(report, attacksTable)
            )
        }

        private fun summary(report: ReportDomainModel): List<ReportBlockDataModel> {
            val summary = report.summary
            val short = summary.days < AVERAGE_FROM_DAYS
            return listOf(
                ReportBlockDataModel.Title(text(ReportText.Title)),
                ReportBlockDataModel.Paragraph(
                    text(
                        ReportText.Period,
                        date(report.dates.from),
                        date(report.dates.to),
                        strings.count(ReportCount.Days, summary.days, summary.days),
                        date(report.madeOn)
                    )
                ),
                ReportBlockDataModel.Heading(text(ReportText.HeadingSummary)),
                ReportBlockDataModel.Facts(
                    listOf(
                        ReportFactDataModel(
                            text(
                                if (short) ReportText.MigraineDays else ReportText.MigraineDaysMonth
                            ),
                            averageOf(summary.migraineDaysPerMonth, summary.migraineDays, short)
                        ),
                        ReportFactDataModel(
                            text(ReportText.MigrainesStarted),
                            summary.attacksStarted.toString()
                        ),
                        ReportFactDataModel(
                            text(
                                if (short) {
                                    ReportText.MedicationDays
                                } else {
                                    ReportText.MedicationDaysMonth
                                }
                            ),
                            averageOf(
                                summary.attackMedicationDaysPerMonth,
                                summary.attackMedicationDays,
                                short
                            )
                        ),
                        ReportFactDataModel(
                            text(ReportText.IchdSpans),
                            summary.overuseSpans.joinToString(SEPARATOR) {
                                text(ReportText.Span, date(it.from), date(it.to))
                            }.ifEmpty { text(ReportText.None) }
                        ),
                        ReportFactDataModel(
                            text(ReportText.BedRest),
                            summary.bedRestAttacks.toString()
                        ),
                        ReportFactDataModel(
                            text(ReportText.AveragePeak),
                            summary.averagePeak?.let(::levelName) ?: text(ReportText.PeakNotLogged)
                        ),
                        ReportFactDataModel(
                            text(ReportText.FifteenDays),
                            text(if (summary.chronic) ReportText.Yes else ReportText.No)
                        )
                    )
                )
            )
        }

        /**
         * A period under four weeks gives no fair month's average, so only its total (review). A total of 0 has its
         * own words, since French and Portuguese put 0 in "one" and Brazilian Portuguese writes "0 dias" (ux).
         */
        private fun averageOf(perMonth: Double, total: Int, short: Boolean): String {
            val inAll = if (total == 0) {
                text(ReportText.DaysInAllZero)
            } else {
                strings.count(ReportCount.DaysInAll, total, total)
            }
            return if (short) inAll else text(ReportText.AverageWithTotal, decimal(perMonth), inAll)
        }

        /** One decimal in the report's locale: "2.5" in English, "2,5" in German, Spanish, Portuguese and French. */
        private fun decimal(value: Double): String = NumberFormat.getNumberInstance(locale).apply {
            minimumFractionDigits = 1
            maximumFractionDigits = 1
            isGroupingUsed = false
        }.format(value)

        /**
         * "Month by month" when the period touches two or more months (D315): numbers only, never shortened, by ux's
         * weights (M1), so every header and cell is one line in all six languages on A4 and Letter.
         */
        private fun monthTable(report: ReportDomainModel): List<ReportBlockDataModel> =
            if (report.monthRows.isEmpty()) {
                emptyList()
            } else {
                listOf(
                    ReportBlockDataModel.Heading(text(ReportText.HeadingMonths)),
                    ReportBlockDataModel.Table(
                        columns = listOf(
                            ReportColumnDataModel(text(ReportText.ColumnMonth), 1.2f),
                            ReportColumnDataModel(text(ReportText.ColumnDaysInReport), 1f),
                            ReportColumnDataModel(text(ReportText.MigraineDays), 1f),
                            ReportColumnDataModel(text(ReportText.MedicationDays), 1.4f)
                        ),
                        rows = report.monthRows.map(::row)
                    )
                )
            }

        /** A month in part names its dates, read before its count (medical D4, ux M2). */
        private fun row(row: ReportMonthRowDomainModel): List<String> {
            val month = if (row.isWholeMonth) {
                reportDateTimeFormatter.formatMonth(row.month, locale)
            } else {
                reportDateTimeFormatter.formatMonthPart(row.dates.from, row.dates.to, locale)
            }
            return listOf(month, integer(row.daysInReport)) + countsOf(row.counts)
        }

        /** No record is not the same as no migraine, so an empty month says so in both cells (D81, ux M3). */
        private fun countsOf(counts: ReportMonthCountsDomainModel): List<String> = when (counts) {
            ReportMonthCountsDomainModel.NothingLogged -> List(2) { text(ReportText.LegendNothing) }
            is ReportMonthCountsDomainModel.Counted -> listOf(
                integer(counts.migraineDays),
                integer(counts.medicationDays)
            )
        }

        private fun integer(value: Int): String =
            NumberFormat.getIntegerInstance(locale).format(value)

        private fun calendar(report: ReportDomainModel): List<ReportBlockDataModel> = listOf(
            ReportBlockDataModel.Heading(text(ReportText.HeadingCalendar)),
            heatMap(report, reportDateTimeFormatter.firstDayOfWeek(locale))
        )

        /** Weeks start on the phone's first day, as the app's month calendar does, under the language's initials. */
        private fun heatMap(report: ReportDomainModel, firstDay: DayOfWeek) =
            ReportBlockDataModel.HeatMap(
                weekdays = (0 until DAYS_PER_WEEK).map {
                    reportDateTimeFormatter.formatWeekdayInitial(firstDay.plus(it.toLong()), locale)
                },
                months = report.months.map { month ->
                    ReportHeatMonthDataModel(
                        title = reportDateTimeFormatter.formatMonth(month.month, locale),
                        leadingEmptyDays = Math.floorMod(
                            month.month.atDay(1).dayOfWeek.value - firstDay.value,
                            DAYS_PER_WEEK
                        ),
                        levels = month.levels.map(::levelOf)
                    )
                },
                legend = listOf(
                    ReportLegendDataModel(
                        ReportDayLevelDataModel.Nothing,
                        text(ReportText.LegendNothing)
                    ),
                    ReportLegendDataModel(
                        ReportDayLevelDataModel.Clear,
                        text(ReportText.LegendPainFree)
                    ),
                    ReportLegendDataModel(
                        ReportDayLevelDataModel.Mild,
                        text(ReportText.LegendMild)
                    ),
                    ReportLegendDataModel(
                        ReportDayLevelDataModel.Moderate,
                        text(ReportText.LegendModerate)
                    ),
                    ReportLegendDataModel(
                        ReportDayLevelDataModel.Severe,
                        text(ReportText.LegendSevere)
                    )
                )
            )

        private fun attacks(attacksTable: ReportBlockDataModel.Table?): List<ReportBlockDataModel> =
            listOf(
                ReportBlockDataModel.PageBreak,
                ReportBlockDataModel.Heading(text(ReportText.HeadingMigraines)),
                attacksTable ?: ReportBlockDataModel.Paragraph(text(ReportText.NoMigraines))
            )

        /**
         * Peak is wide enough for "4 · Moderate" and "Not logged" on one line on A4, taken from the three lists, which
         * wrap anyway; the other columns keep their widths. A longer header wraps between words (D309 (5)).
         */
        private fun attacksTable(report: ReportDomainModel, deviceZone: ZoneId) =
            ReportBlockDataModel.Table(
                columns = listOf(
                    ReportColumnDataModel(text(ReportText.ColumnStart), 1.5f),
                    ReportColumnDataModel(text(ReportText.ColumnDuration), 1f),
                    ReportColumnDataModel(text(ReportText.ColumnPeak), 1.2f),
                    ReportColumnDataModel(text(ReportText.ColumnImpact), 1f),
                    ReportColumnDataModel(text(ReportText.ColumnWhere), 1.3f),
                    ReportColumnDataModel(text(ReportText.ColumnSymptoms), 1.4f),
                    ReportColumnDataModel(text(ReportText.ColumnTriggers), 1.4f),
                    ReportColumnDataModel(text(ReportText.ColumnMedications), 1.4f)
                ),
                rows = report.attacks.map { row(it, deviceZone, report.dates.from) },
                shortenedNote = text(ReportText.Shortened)
            )

        private fun row(
            attack: ReportAttackDomainModel,
            deviceZone: ZoneId,
            from: LocalDate
        ): List<String> {
            val began = attack.start.atZone(attack.zone)
            // An all-day migraine shows its date and "all day" in place of times (BRD D308, EC-ATK-31).
            val time = if (attack.isAllDay) {
                text(ReportText.AllDayStart)
            } else {
                reportDateTimeFormatter.formatTime(began, locale)
            }
            // Listed for its days in the period, but not counted as started in it (walk B4).
            val start = text(ReportText.StartCell, date(began.toLocalDate()), time) +
                zoneLabel(attack, deviceZone) +
                if (began.toLocalDate().isBefore(from)) text(ReportText.BeganBefore) else ""
            val duration = if (attack.isAllDay) {
                text(ReportText.AllDayDuration)
            } else {
                attack.end?.let { durationOf(Duration.between(attack.start, it)) }
                    ?: text(ReportText.InProgress)
            }
            return listOf(
                start,
                duration,
                attack.peakIntensity?.let {
                    text(ReportText.PeakCell, it, levelName(painLevelOf(it)))
                } ?: text(ReportText.PeakNotLogged),
                attack.functionalImpact?.let(::impactOf).orEmpty(),
                attack.locations.joinToString(SEPARATOR, transform = ::tagName),
                attack.symptoms.joinToString(SEPARATOR, transform = ::tagName),
                attack.triggers.joinToString(SEPARATOR, transform = ::tagName),
                attack.medications.joinToString(SEPARATOR) { it.replace(DOSE_SPACE, DOSE_JOIN) }
            )
        }

        private fun tagName(tag: ReportTagDomainModel) = when (tag) {
            is ReportTagDomainModel.BuiltIn -> strings.tag(tag.tag)
            is ReportTagDomainModel.Typed -> tag.name
        }

        /** The zone is named when it is not the phone's; one this phone does not know is named as stored. */
        private fun zoneLabel(attack: ReportAttackDomainModel, deviceZone: ZoneId) = when {
            attack.unknownZoneName.isNotEmpty() -> text(
                ReportText.ZoneUnknown,
                attack.unknownZoneName
            )
            attack.zone != deviceZone -> " (${attack.zone.id})"
            else -> ""
        }

        private fun medications(report: ReportDomainModel): List<ReportBlockDataModel> = listOf(
            ReportBlockDataModel.Heading(text(ReportText.HeadingMedications))
        ) + if (report.medications.isEmpty()) {
            listOf(ReportBlockDataModel.Paragraph(text(ReportText.NoMedications)))
        } else {
            listOf(
                ReportBlockDataModel.Table(
                    columns = listOf(
                        ReportColumnDataModel(text(ReportText.ColumnMedication), 2f),
                        ReportColumnDataModel(text(ReportText.ColumnType), 1.6f),
                        ReportColumnDataModel(text(ReportText.ColumnIntakes), 0.8f),
                        ReportColumnDataModel(text(ReportText.ColumnDaysUsed), 0.8f),
                        ReportColumnDataModel(text(ReportText.ColumnHelped), 1.6f)
                    ),
                    rows = report.medications.map(::row)
                )
            )
        }

        private fun row(medication: ReportMedicationDomainModel) = listOf(
            medication.name,
            typeOf(medication),
            medication.intakes.toString(),
            medication.daysUsed.toString(),
            if (medication.answered == 0) {
                text(ReportText.NotAsked)
            } else {
                strings.count(
                    ReportCount.Answers,
                    medication.answered,
                    medication.helped,
                    medication.answered
                )
            }
        )

        /** Each note is its migraine's, so there are notes only when there is a migraines table. */
        private fun notes(
            report: ReportDomainModel,
            attacksTable: ReportBlockDataModel.Table?
        ): List<ReportBlockDataModel> = if (attacksTable == null || report.notes.isEmpty()) {
            emptyList()
        } else {
            listOf(
                ReportBlockDataModel.Heading(text(ReportText.HeadingNotes)),
                ReportBlockDataModel.Table(
                    columns = listOf(
                        ReportColumnDataModel(text(ReportText.ColumnDate), 1f),
                        ReportColumnDataModel(text(ReportText.ColumnNote), 5f)
                    ),
                    rows = report.notes.map { listOf(date(it.date), it.note) },
                    follows = ReportFollowedTableDataModel(
                        table = attacksTable,
                        owners = report.notes.map(ReportNoteDomainModel::attackIndex),
                        shortenedNote = text(ReportText.NotesShortened)
                    )
                )
            )
        }

        private fun typeOf(medication: ReportMedicationDomainModel) = text(
            when (medication.kind) {
                ReportMedicationKindDomainModel.Preventive -> ReportText.TypePreventive
                ReportMedicationKindDomainModel.Acute -> when (medication.category) {
                    ReportMedicationCategoryDomainModel.SimplePainkiller -> ReportText.TypeSimple
                    ReportMedicationCategoryDomainModel.Triptan -> ReportText.TypeTriptan
                    ReportMedicationCategoryDomainModel.CombinationOrOther ->
                        ReportText.TypeCombination
                    null -> ReportText.TypeAcuteNotSure
                }
            }
        )

        private fun durationOf(duration: Duration): String {
            val minutes = duration.toMinutes()
            val hours = minutes / MINUTES_PER_HOUR
            return if (hours == 0L) {
                text(ReportText.Minutes, minutes)
            } else {
                text(ReportText.HoursMinutes, hours, minutes % MINUTES_PER_HOUR)
            }
        }

        private fun levelName(level: ReportPainLevelDomainModel) = text(
            when (level) {
                ReportPainLevelDomainModel.Mild -> ReportText.LevelMild
                ReportPainLevelDomainModel.Moderate -> ReportText.LevelModerate
                ReportPainLevelDomainModel.Severe -> ReportText.LevelSevere
            }
        )

        private fun impactOf(impact: Int) = when (impact) {
            IMPACT_NONE -> text(ReportText.ImpactNone)
            IMPACT_LESS_ACTIVE -> text(ReportText.ImpactLessActive)
            IMPACT_HAD_TO_STOP -> text(ReportText.ImpactHadToStop)
            IMPACT_BED_REST -> text(ReportText.ImpactBedRest)
            else -> ""
        }
    }

    private fun painLevelOf(peak: Int) = when {
        peak <= MILD_UNTIL -> ReportPainLevelDomainModel.Mild
        peak <= MODERATE_UNTIL -> ReportPainLevelDomainModel.Moderate
        else -> ReportPainLevelDomainModel.Severe
    }

    private fun levelOf(level: ReportDayLevelDomainModel) = when (level) {
        ReportDayLevelDomainModel.Outside -> ReportDayLevelDataModel.Outside
        ReportDayLevelDomainModel.Nothing -> ReportDayLevelDataModel.Nothing
        ReportDayLevelDomainModel.Clear -> ReportDayLevelDataModel.Clear
        ReportDayLevelDomainModel.Mild -> ReportDayLevelDataModel.Mild
        ReportDayLevelDomainModel.Moderate -> ReportDayLevelDataModel.Moderate
        ReportDayLevelDomainModel.Severe -> ReportDayLevelDataModel.Severe
    }
}

/** The space between a dose's number and its unit ("50 mg"), which a line break must not split. */
private val DOSE_SPACE = Regex("(?<=\\d) (?=\\p{L})")
private val DOSE_JOIN = Char(0x00A0).toString()
