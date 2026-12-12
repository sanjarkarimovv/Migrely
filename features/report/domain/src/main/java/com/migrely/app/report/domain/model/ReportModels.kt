package com.migrely.app.report.domain.model

import com.migrely.app.attackdays.domain.AllDay
import java.time.Instant
import java.time.LocalDate
import java.time.YearMonth
import java.time.ZoneId

/** The period a report covers (BRD REP-F1, D81, D168). */
sealed interface ReportPeriodDomainModel {
    /** The last [months] months, today included. */
    data class LastMonths(val months: Int) : ReportPeriodDomainModel

    /** A chosen range; a part after today is left out. */
    data class Range(val from: LocalDate, val to: LocalDate) : ReportPeriodDomainModel

    /** From the day of the last doctor visit, [from], to today (EC-REP-04). */
    data class SinceLastVisit(val from: LocalDate) : ReportPeriodDomainModel

    /** Nothing chosen yet: since the last visit when it was within 24 months, otherwise 3 months (design D4). */
    data object Default : ReportPeriodDomainModel
}

data class ReportDatesDomainModel(val from: LocalDate, val to: LocalDate)

data class CurrentTimeDomainModel(val instant: Instant, val zone: ZoneId)

/**
 * [includeCredit] is the credit switch as it was at the tap on "Create report" (BRD REP-F5, D186, EC-REP-13), and
 * [language] the PDF language the screen showed then, picked or not, saved or not (D309 (1), EC-REP-23).
 */
data class CreateReportRequestDomainModel(
    val period: ReportPeriodDomainModel,
    val includeNotes: Boolean,
    val includeCredit: Boolean,
    val language: ReportLanguageDomainModel
)

/** The languages a PDF can be made in, the app's six (BRD D309 (1)). */
enum class ReportLanguageDomainModel {
    English,
    German,
    Spanish,
    Portuguese,
    French,
    Uzbek
}

/**
 * The PDF language: [picked] on the report screen, saved or kept for this process when it could not be saved, or else
 * the [app]'s language, which it then follows (BRD D309 (1), EC-REP-15, EC-REP-23).
 */
data class ReportLanguageChoiceDomainModel(
    val picked: ReportLanguageDomainModel?,
    val app: ReportLanguageDomainModel
) {
    val language: ReportLanguageDomainModel get() = picked ?: app
}

/** How saving the PDF language went (BRD EC-REP-23). */
enum class ReportLanguageWriteResultDomainModel {
    Saved,
    Failed
}

/**
 * Every record a report may use. Built-in tags stay typed, so the PDF names them in its own language; the person's own
 * tags and medications arrive as typed, since the report only lists them (BRD D309 (3)).
 */
data class ReportRecordsDomainModel(
    val attacks: List<ReportAttackDomainModel>,
    val intakes: List<ReportIntakeDomainModel>,
    val painFreeDates: Set<LocalDate>,
    val visitDates: Set<LocalDate> = emptySet()
)

data class ReportAttackDomainModel(
    val start: Instant,
    val zone: ZoneId,
    val end: Instant?,
    val peakIntensity: Int?,
    val functionalImpact: Int?,
    val note: String?,
    val locations: List<ReportTagDomainModel>,
    val symptoms: List<ReportTagDomainModel>,
    val triggers: List<ReportTagDomainModel>,
    val medications: List<String>,
    /** The zone as stored, when this phone does not know it and [zone] fell back to UTC; empty otherwise. */
    val unknownZoneName: String = ""
) {
    /**
     * The whole of one date in the zone it was logged in (BRD D308): the row shows "all day" in place of times. Never
     * for a zone this phone does not know, whose times are only shown in UTC.
     */
    val isAllDay: Boolean get() = unknownZoneName.isEmpty() && AllDay.isAllDay(start, end, zone)
}

/** A place of pain, a symptom or a trigger: one the app offers, or one the person typed (BRD D309 (3)). */
sealed interface ReportTagDomainModel {
    data class BuiltIn(val tag: ReportBuiltInTagDomainModel) : ReportTagDomainModel

    /** Never translated: it stays as the person wrote it. */
    data class Typed(val name: String) : ReportTagDomainModel
}

/** The app's own places of pain, symptoms and triggers. */
enum class ReportBuiltInTagDomainModel {
    LeftSide,
    RightSide,
    BothSides,
    Forehead,
    BackOfHead,
    AroundEyes,
    WholeHead,
    Aura,
    Nausea,
    Vomiting,
    LightSensitivity,
    SoundSensitivity,
    SmellSensitivity,
    Dizziness,
    NeckPain,
    Stress,
    TooLittleSleep,
    TooMuchSleep,
    SkippedMeal,
    Dehydration,
    Alcohol,
    Caffeine,
    Period,
    Weather,
    BrightLightOrScreens,
    Smell,
    PhysicalEffort,
    Travel
}

data class ReportIntakeDomainModel(
    val medicationName: String,
    val kind: ReportMedicationKindDomainModel,
    val category: ReportMedicationCategoryDomainModel?,
    val takenAt: Instant,
    val zone: ZoneId,
    val effect: ReportEffectDomainModel?
)

enum class ReportMedicationKindDomainModel {
    Acute,
    Preventive
}

/** Null on an intake means "Not sure", which counts as combination or other for overuse (BRD D45). */
enum class ReportMedicationCategoryDomainModel {
    SimplePainkiller,
    Triptan,
    CombinationOrOther
}

enum class ReportEffectDomainModel {
    NotAtAll,
    ALittle,
    ALot,
    Completely
}

enum class ReportPainLevelDomainModel {
    Mild,
    Moderate,
    Severe
}

/** A day of the heat map, light to dark (BRD D82). */
enum class ReportDayLevelDomainModel {
    Outside,
    Nothing,
    Clear,
    Mild,
    Moderate,
    Severe
}

/** What the report says (BRD REP-F2, D82). [notes] is empty unless the user chose to include them. */
data class ReportDomainModel(
    val dates: ReportDatesDomainModel,
    val madeOn: LocalDate,
    val summary: ReportSummaryDomainModel,
    /** A row for each calendar month the period touches, oldest first; empty when it touches one (D315). */
    val monthRows: List<ReportMonthRowDomainModel>,
    val months: List<ReportMonthDomainModel>,
    val attacks: List<ReportAttackDomainModel>,
    val medications: List<ReportMedicationDomainModel>,
    val notes: List<ReportNoteDomainModel>,
    /** Whether the last page names Migrely (BRD REP-F5, D186). */
    val includeCredit: Boolean,
    /** Every fixed word, date and number of the PDF is in it (BRD D309 (2), (3)). */
    val language: ReportLanguageDomainModel
)

/**
 * The first page. A month's average is the count times 30 over the period's days (D83). [overuseSpans] are the 30-day
 * spans, back from the period's last day, in which some category reached its limit, as home's card counts them (D45);
 * [chronic] is a calendar month the period touches with 15 or more migraine days, as History counts it.
 */
data class ReportSummaryDomainModel(
    val days: Int,
    val migraineDays: Int,
    val migraineDaysPerMonth: Double,
    val attacksStarted: Int,
    val attackMedicationDays: Int,
    val attackMedicationDaysPerMonth: Double,
    val overuseSpans: List<ReportDatesDomainModel>,
    val bedRestAttacks: Int,
    val averagePeak: ReportPainLevelDomainModel?,
    val chronic: Boolean
)

/**
 * A calendar month the period touches (BRD D315): [dates] are the period's dates in it, so a month the period covers in
 * part has its first or last dates cut. [counts] are its share of the summary's totals.
 */
data class ReportMonthRowDomainModel(
    val month: YearMonth,
    val dates: ReportDatesDomainModel,
    val counts: ReportMonthCountsDomainModel
) {
    /** The month's days in the report. */
    val daysInReport: Int get() = (dates.to.toEpochDay() - dates.from.toEpochDay() + 1).toInt()

    /** Whether the period covers the month from its first day to its last. */
    val isWholeMonth: Boolean
        get() = dates.from == month.atDay(1) && dates.to == month.atEndOfMonth()
}

/** A month's counts, or that nothing at all was logged in its days of the period (BRD D81, D315 (4)). */
sealed interface ReportMonthCountsDomainModel {
    /** No attack, no intake of any kind and no pain-free mark: no record is not the same as no migraine. */
    data object NothingLogged : ReportMonthCountsDomainModel

    /** Migraine days and days with attack medication, by the summary's rules (D45, D57, D83). */
    data class Counted(val migraineDays: Int, val medicationDays: Int) :
        ReportMonthCountsDomainModel
}

/** One month of the heat map: a level for each of its dates. */
data class ReportMonthDomainModel(val month: YearMonth, val levels: List<ReportDayLevelDomainModel>)

/** [helped] counts the answers "A lot" and "Completely" among the [answered] ones. */
data class ReportMedicationDomainModel(
    val name: String,
    val kind: ReportMedicationKindDomainModel,
    val category: ReportMedicationCategoryDomainModel?,
    val intakes: Int,
    val daysUsed: Int,
    val answered: Int,
    val helped: Int
)

/**
 * A migraine's note. [attackIndex] is the position of that migraine in [ReportDomainModel.attacks], so a report that
 * lists only the latest migraines keeps only their notes (BRD EC-REP-02, D84).
 */
data class ReportNoteDomainModel(val date: LocalDate, val note: String, val attackIndex: Int)

sealed interface ReportRecordsResultDomainModel {
    data class Loaded(val records: ReportRecordsDomainModel) : ReportRecordsResultDomainModel

    data object Failed : ReportRecordsResultDomainModel
}

sealed interface ReportOptionsDomainModel {
    /**
     * [anythingLogged] is false when the period holds no attack, intake or pain-free mark (BRD EC-REP-01). [period] is
     * the one asked for, with [ReportPeriodDomainModel.Default] made concrete, and [lastVisit] is the last doctor visit
     * when "Since last visit" is offered (EC-REP-04). [creditShown] is the stored credit switch (REP-F5, D186), and
     * [language] the PDF language (D309 (1)).
     */
    data class Ready(
        val dates: ReportDatesDomainModel,
        val anythingLogged: Boolean,
        val period: ReportPeriodDomainModel,
        val lastVisit: LocalDate?,
        val creditShown: Boolean,
        val language: ReportLanguageChoiceDomainModel
    ) : ReportOptionsDomainModel

    /** The records cannot be read; the credit switch and the PDF language, preferences, still can (EC-REP-12). */
    data class Failed(val creditShown: Boolean, val language: ReportLanguageChoiceDomainModel) :
        ReportOptionsDomainModel
}

sealed interface ReportWriteResultDomainModel {
    /** [uri] is a content URI another app may be given to read the file. */
    data class Written(val uri: String) : ReportWriteResultDomainModel

    data object StorageFull : ReportWriteResultDomainModel

    data object Failed : ReportWriteResultDomainModel
}

sealed interface CreateReportResultDomainModel {
    data class Created(val uri: String) : CreateReportResultDomainModel

    data object NothingLogged : CreateReportResultDomainModel

    data object StorageFull : CreateReportResultDomainModel

    data object Failed : CreateReportResultDomainModel
}

/** How saving the credit switch went (BRD EC-REP-12). */
enum class ReportCreditWriteResultDomainModel {
    Saved,
    Failed
}
