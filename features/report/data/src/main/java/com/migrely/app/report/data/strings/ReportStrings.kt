package com.migrely.app.report.data.strings

import com.migrely.app.report.domain.model.ReportBuiltInTagDomainModel
import java.util.Locale

/**
 * The fixed words of one PDF in its language (BRD D309 (3), (4), design D2), read by `:app` from the app's resources
 * in [locale], the report's locale (D1), which also formats its dates, times and numbers. A [text] with no arguments is
 * the string as stored, so a format the writer fills later, like the page label, stays a format.
 */
interface ReportStrings {
    val locale: Locale

    fun text(text: ReportText, vararg arguments: Any): String

    /** The plural form of [count] for [quantity], filled with [arguments]. */
    fun count(count: ReportCount, quantity: Int, vararg arguments: Any): String

    /** A built-in symptom, trigger or place of pain, by the name the app shows for it. */
    fun tag(tag: ReportBuiltInTagDomainModel): String
}

/** Makes the words of a PDF in a language, by its tag ("en", "de", "es", "pt", "fr" or "uz"). */
fun interface ReportStringsFactory {
    fun create(languageTag: String): ReportStrings
}

/** Every fixed text of the PDF that is not a plural; each is a `pdf_` string resource. */
enum class ReportText {
    Title,
    Footer,
    Page,
    Credit,
    Period,
    HeadingSummary,
    MigraineDays,
    MigraineDaysMonth,
    DaysInAllZero,
    AverageWithTotal,
    MigrainesStarted,
    MedicationDays,
    MedicationDaysMonth,
    IchdSpans,
    Span,
    None,
    BedRest,
    AveragePeak,
    PeakNotLogged,
    FifteenDays,
    Yes,
    No,
    HeadingMonths,
    ColumnMonth,
    ColumnDaysInReport,
    HeadingCalendar,
    LegendNothing,
    LegendPainFree,
    LegendMild,
    LegendModerate,
    LegendSevere,
    HeadingMigraines,
    NoMigraines,
    ColumnStart,
    ColumnDuration,
    ColumnPeak,
    ColumnImpact,
    ColumnWhere,
    ColumnSymptoms,
    ColumnTriggers,
    ColumnMedications,
    StartCell,
    AllDayStart,
    AllDayDuration,
    BeganBefore,
    ZoneUnknown,
    InProgress,
    Minutes,
    HoursMinutes,
    PeakCell,
    LevelMild,
    LevelModerate,
    LevelSevere,
    ImpactNone,
    ImpactLessActive,
    ImpactHadToStop,
    ImpactBedRest,
    HeadingMedications,
    NoMedications,
    ColumnMedication,
    ColumnType,
    ColumnIntakes,
    ColumnDaysUsed,
    ColumnHelped,
    NotAsked,
    TypePreventive,
    TypeSimple,
    TypeTriptan,
    TypeCombination,
    TypeAcuteNotSure,
    HeadingNotes,
    ColumnDate,
    ColumnNote,
    Shortened,
    NotesShortened
}

/** The PDF's plurals; each is a `pdf_` plurals resource. */
enum class ReportCount {
    Days,
    DaysInAll,
    Answers
}
