package com.migrely.app.locale

import android.content.Context
import android.content.res.Configuration
import android.content.res.Resources
import com.migrely.app.attack.ui.R as AttackR
import com.migrely.app.report.data.strings.ReportCount
import com.migrely.app.report.data.strings.ReportStrings
import com.migrely.app.report.data.strings.ReportStringsFactory
import com.migrely.app.report.data.strings.ReportText
import com.migrely.app.report.domain.model.ReportBuiltInTagDomainModel
import com.migrely.app.report.ui.R as ReportR
import java.util.Locale

/**
 * The PDF's words from the app's resources in the report's locale (BRD D309 (2), (4), design D1, D2). [appLocale] is
 * the app's formatting locale and [phoneLocale] the system's own, which [ReportLocaleResolver] turns into the report's.
 * The resources are read through a context with only that locale, so a Portuguese PDF on a US phone reads `values-pt`.
 */
class ResourceReportStringsFactory(
    private val context: Context,
    private val appLocale: () -> Locale,
    private val phoneLocale: () -> Locale,
    private val resolver: ReportLocaleResolver = ReportLocaleResolver()
) : ReportStringsFactory {
    override fun create(languageTag: String): ReportStrings {
        val locale = resolver.resolve(appLocale(), phoneLocale(), languageTag)
        val configuration = Configuration(context.resources.configuration).apply {
            setLocale(locale)
        }
        return ResourceReportStrings(
            context.createConfigurationContext(configuration).resources,
            locale
        )
    }
}

/** The `pdf_` strings and the app's own names of built-in tags, so a word never has two translations (ux section 8). */
class ResourceReportStrings(private val resources: Resources, override val locale: Locale) :
    ReportStrings {
    override fun text(text: ReportText, vararg arguments: Any): String = if (arguments.isEmpty()) {
        resources.getString(idOf(text))
    } else {
        resources.getString(idOf(text), *arguments)
    }

    override fun count(count: ReportCount, quantity: Int, vararg arguments: Any): String =
        resources.getQuantityString(idOf(count), quantity, *arguments)

    override fun tag(tag: ReportBuiltInTagDomainModel): String = resources.getString(idOf(tag))

    private fun idOf(count: ReportCount) = when (count) {
        ReportCount.Days -> ReportR.plurals.pdf_days
        ReportCount.DaysInAll -> ReportR.plurals.pdf_days_in_all
        ReportCount.Answers -> ReportR.plurals.pdf_answers
    }

    @Suppress("CyclomaticComplexMethod", "LongMethod")
    private fun idOf(text: ReportText) = when (text) {
        ReportText.Title -> ReportR.string.pdf_title
        ReportText.Footer -> ReportR.string.pdf_footer
        ReportText.Page -> ReportR.string.pdf_page
        ReportText.Credit -> ReportR.string.pdf_credit
        ReportText.Period -> ReportR.string.pdf_period
        ReportText.HeadingSummary -> ReportR.string.pdf_heading_summary
        ReportText.MigraineDays -> ReportR.string.pdf_migraine_days
        ReportText.MigraineDaysMonth -> ReportR.string.pdf_migraine_days_month
        ReportText.DaysInAllZero -> ReportR.string.pdf_days_in_all_zero
        ReportText.AverageWithTotal -> ReportR.string.pdf_average_with_total
        ReportText.MigrainesStarted -> ReportR.string.pdf_migraines_started
        ReportText.MedicationDays -> ReportR.string.pdf_medication_days
        ReportText.MedicationDaysMonth -> ReportR.string.pdf_medication_days_month
        ReportText.IchdSpans -> ReportR.string.pdf_ichd_spans
        ReportText.Span -> ReportR.string.pdf_span
        ReportText.None -> ReportR.string.pdf_none
        ReportText.BedRest -> ReportR.string.pdf_bed_rest
        ReportText.AveragePeak -> ReportR.string.pdf_average_peak
        ReportText.PeakNotLogged -> ReportR.string.pdf_peak_not_logged
        ReportText.FifteenDays -> ReportR.string.pdf_fifteen_days
        ReportText.Yes -> ReportR.string.pdf_yes
        ReportText.No -> ReportR.string.pdf_no
        ReportText.HeadingMonths -> ReportR.string.pdf_heading_months
        ReportText.ColumnMonth -> ReportR.string.pdf_col_month
        ReportText.ColumnDaysInReport -> ReportR.string.pdf_col_days_in_report
        ReportText.HeadingCalendar -> ReportR.string.pdf_heading_calendar
        ReportText.LegendNothing -> ReportR.string.pdf_legend_nothing
        ReportText.LegendPainFree -> ReportR.string.pdf_legend_pain_free
        ReportText.LegendMild -> ReportR.string.pdf_legend_mild
        ReportText.LegendModerate -> ReportR.string.pdf_legend_moderate
        ReportText.LegendSevere -> ReportR.string.pdf_legend_severe
        ReportText.HeadingMigraines -> ReportR.string.pdf_heading_migraines
        ReportText.NoMigraines -> ReportR.string.pdf_no_migraines
        ReportText.ColumnStart -> ReportR.string.pdf_col_start
        ReportText.ColumnDuration -> ReportR.string.pdf_col_duration
        ReportText.ColumnPeak -> ReportR.string.pdf_col_peak
        ReportText.ColumnImpact -> ReportR.string.pdf_col_impact
        ReportText.ColumnWhere -> ReportR.string.pdf_col_where
        ReportText.ColumnSymptoms -> ReportR.string.pdf_col_symptoms
        ReportText.ColumnTriggers -> ReportR.string.pdf_col_triggers
        ReportText.ColumnMedications -> ReportR.string.pdf_col_medications
        ReportText.StartCell -> ReportR.string.pdf_start_cell
        ReportText.AllDayStart -> ReportR.string.pdf_all_day_start
        ReportText.AllDayDuration -> ReportR.string.pdf_all_day_duration
        ReportText.BeganBefore -> ReportR.string.pdf_began_before
        ReportText.ZoneUnknown -> ReportR.string.pdf_zone_unknown
        ReportText.InProgress -> ReportR.string.pdf_in_progress
        ReportText.Minutes -> ReportR.string.pdf_minutes
        ReportText.HoursMinutes -> ReportR.string.pdf_hours_minutes
        ReportText.PeakCell -> ReportR.string.pdf_peak_cell
        ReportText.LevelMild -> ReportR.string.pdf_level_mild
        ReportText.LevelModerate -> ReportR.string.pdf_level_moderate
        ReportText.LevelSevere -> ReportR.string.pdf_level_severe
        ReportText.ImpactNone -> ReportR.string.pdf_impact_none
        ReportText.ImpactLessActive -> ReportR.string.pdf_impact_less_active
        ReportText.ImpactHadToStop -> ReportR.string.pdf_impact_had_to_stop
        ReportText.ImpactBedRest -> ReportR.string.pdf_impact_bed_rest
        ReportText.HeadingMedications -> ReportR.string.pdf_heading_medications
        ReportText.NoMedications -> ReportR.string.pdf_no_medications
        ReportText.ColumnMedication -> ReportR.string.pdf_col_medication
        ReportText.ColumnType -> ReportR.string.pdf_col_type
        ReportText.ColumnIntakes -> ReportR.string.pdf_col_intakes
        ReportText.ColumnDaysUsed -> ReportR.string.pdf_col_days_used
        ReportText.ColumnHelped -> ReportR.string.pdf_col_helped
        ReportText.NotAsked -> ReportR.string.pdf_not_asked
        ReportText.TypePreventive -> ReportR.string.pdf_type_preventive
        ReportText.TypeSimple -> ReportR.string.pdf_type_simple
        ReportText.TypeTriptan -> ReportR.string.pdf_type_triptan
        ReportText.TypeCombination -> ReportR.string.pdf_type_combination
        ReportText.TypeAcuteNotSure -> ReportR.string.pdf_type_acute_not_sure
        ReportText.HeadingNotes -> ReportR.string.pdf_heading_notes
        ReportText.ColumnDate -> ReportR.string.pdf_col_date
        ReportText.ColumnNote -> ReportR.string.pdf_col_note
        ReportText.Shortened -> ReportR.string.pdf_shortened
        ReportText.NotesShortened -> ReportR.string.pdf_notes_shortened
    }

    private fun idOf(tag: ReportBuiltInTagDomainModel) = when (tag) {
        ReportBuiltInTagDomainModel.LeftSide -> AttackR.string.location_left
        ReportBuiltInTagDomainModel.RightSide -> AttackR.string.location_right
        ReportBuiltInTagDomainModel.BothSides -> AttackR.string.location_both_sides
        ReportBuiltInTagDomainModel.Forehead -> AttackR.string.location_forehead
        ReportBuiltInTagDomainModel.BackOfHead -> AttackR.string.location_back_of_head
        ReportBuiltInTagDomainModel.AroundEyes -> AttackR.string.location_around_eyes
        ReportBuiltInTagDomainModel.WholeHead -> AttackR.string.location_whole_head
        ReportBuiltInTagDomainModel.Aura -> AttackR.string.symptom_aura
        ReportBuiltInTagDomainModel.Nausea -> AttackR.string.symptom_nausea
        ReportBuiltInTagDomainModel.Vomiting -> AttackR.string.symptom_vomiting
        ReportBuiltInTagDomainModel.LightSensitivity -> AttackR.string.symptom_light_sensitivity
        ReportBuiltInTagDomainModel.SoundSensitivity -> AttackR.string.symptom_sound_sensitivity
        ReportBuiltInTagDomainModel.SmellSensitivity -> AttackR.string.symptom_smell_sensitivity
        ReportBuiltInTagDomainModel.Dizziness -> AttackR.string.symptom_dizziness
        ReportBuiltInTagDomainModel.NeckPain -> AttackR.string.symptom_neck_pain
        ReportBuiltInTagDomainModel.Stress -> AttackR.string.trigger_stress
        ReportBuiltInTagDomainModel.TooLittleSleep -> AttackR.string.trigger_too_little_sleep
        ReportBuiltInTagDomainModel.TooMuchSleep -> AttackR.string.trigger_too_much_sleep
        ReportBuiltInTagDomainModel.SkippedMeal -> AttackR.string.trigger_skipped_meal
        ReportBuiltInTagDomainModel.Dehydration -> AttackR.string.trigger_dehydration
        ReportBuiltInTagDomainModel.Alcohol -> AttackR.string.trigger_alcohol
        ReportBuiltInTagDomainModel.Caffeine -> AttackR.string.trigger_caffeine
        ReportBuiltInTagDomainModel.Period -> AttackR.string.trigger_period
        ReportBuiltInTagDomainModel.Weather -> AttackR.string.trigger_weather
        ReportBuiltInTagDomainModel.BrightLightOrScreens ->
            AttackR.string.trigger_bright_light_or_screens
        ReportBuiltInTagDomainModel.Smell -> AttackR.string.trigger_smell
        ReportBuiltInTagDomainModel.PhysicalEffort -> AttackR.string.trigger_physical_effort
        ReportBuiltInTagDomainModel.Travel -> AttackR.string.trigger_travel
    }
}
