package com.migrely.app.report.data.strings

import com.migrely.app.report.domain.model.ReportBuiltInTagDomainModel
import java.util.Locale

/**
 * The English PDF words, as the 1.6.0 PDF printed them (the English column of docs/ux/170-pdf-strings.md), for JVM
 * tests of the mapper: the app's resources are checked against the same table by its own tests. The plurals fix "(1
 * days)" and "1 of 1 answers"; nothing else differs from 1.6.0's English.
 */
class EnglishReportStrings(override val locale: Locale = Locale.UK) : ReportStrings {
    override fun text(text: ReportText, vararg arguments: Any): String =
        format(english(text), arguments)

    override fun count(count: ReportCount, quantity: Int, vararg arguments: Any): String =
        format(english(count, quantity), arguments)

    override fun tag(tag: ReportBuiltInTagDomainModel): String = when (tag) {
        ReportBuiltInTagDomainModel.LeftSide -> "Left side"
        ReportBuiltInTagDomainModel.RightSide -> "Right side"
        ReportBuiltInTagDomainModel.BothSides -> "Both sides"
        ReportBuiltInTagDomainModel.Forehead -> "Forehead"
        ReportBuiltInTagDomainModel.BackOfHead -> "Back of the head"
        ReportBuiltInTagDomainModel.AroundEyes -> "Around the eyes"
        ReportBuiltInTagDomainModel.WholeHead -> "Whole head"
        ReportBuiltInTagDomainModel.Aura -> "Aura"
        ReportBuiltInTagDomainModel.Nausea -> "Nausea"
        ReportBuiltInTagDomainModel.Vomiting -> "Vomiting"
        ReportBuiltInTagDomainModel.LightSensitivity -> "Sensitivity to light"
        ReportBuiltInTagDomainModel.SoundSensitivity -> "Sensitivity to sound"
        ReportBuiltInTagDomainModel.SmellSensitivity -> "Sensitivity to smell"
        ReportBuiltInTagDomainModel.Dizziness -> "Dizziness"
        ReportBuiltInTagDomainModel.NeckPain -> "Neck pain"
        ReportBuiltInTagDomainModel.Stress -> "Stress"
        ReportBuiltInTagDomainModel.TooLittleSleep -> "Too little sleep"
        ReportBuiltInTagDomainModel.TooMuchSleep -> "Too much sleep"
        ReportBuiltInTagDomainModel.SkippedMeal -> "Skipped meal"
        ReportBuiltInTagDomainModel.Dehydration -> "Dehydration"
        ReportBuiltInTagDomainModel.Alcohol -> "Alcohol"
        ReportBuiltInTagDomainModel.Caffeine -> "Caffeine"
        ReportBuiltInTagDomainModel.Period -> "Period"
        ReportBuiltInTagDomainModel.Weather -> "Weather"
        ReportBuiltInTagDomainModel.BrightLightOrScreens -> "Bright light or screens"
        ReportBuiltInTagDomainModel.Smell -> "Smell"
        ReportBuiltInTagDomainModel.PhysicalEffort -> "Physical effort"
        ReportBuiltInTagDomainModel.Travel -> "Travel"
    }

    private fun format(value: String, arguments: Array<out Any>) =
        if (arguments.isEmpty()) value else String.format(locale, value, *arguments)

    private fun english(count: ReportCount, quantity: Int) = when (count) {
        ReportCount.Days -> if (quantity == 1) "%d day" else "%d days"
        ReportCount.DaysInAll -> if (quantity == 1) "%d day in all" else "%d days in all"
        ReportCount.Answers -> if (quantity ==
            1
        ) {
            "%1\$d of %2\$d answer"
        } else {
            "%1\$d of %2\$d answers"
        }
    }

    @Suppress("LongMethod", "CyclomaticComplexMethod")
    private fun english(text: ReportText) = when (text) {
        ReportText.Title -> "Migraine diary report"
        ReportText.Footer -> "Patient-entered data. Not a diagnosis."
        ReportText.Page -> "Page %1\$d of %2\$d"
        ReportText.Credit ->
            "Made with Migrely, a personal migraine diary app. Not a medical device. migrely.health"
        ReportText.Period -> "%1\$s to %2\$s (%3\$s). Made with Migrely on %4\$s."
        ReportText.HeadingSummary -> "Summary"
        ReportText.MigraineDays -> "Migraine days"
        ReportText.MigraineDaysMonth -> "Migraine days a month, on average"
        ReportText.DaysInAllZero -> "0 days in all"
        ReportText.AverageWithTotal -> "%1\$s (%2\$s)"
        ReportText.MigrainesStarted -> "Migraines started"
        ReportText.MedicationDays -> "Days with attack medication"
        ReportText.MedicationDaysMonth -> "Days with attack medication a month, on average"
        ReportText.IchdSpans -> "30-day spans reaching an ICHD-3 8.2 medication-day threshold"
        ReportText.Span -> "%1\$s to %2\$s"
        ReportText.None -> "None"
        ReportText.BedRest -> "Migraines with bed rest"
        ReportText.AveragePeak -> "Average peak pain"
        ReportText.PeakNotLogged -> "Not logged"
        ReportText.FifteenDays -> "A month with 15 or more migraine days"
        ReportText.Yes -> "Yes"
        ReportText.No -> "No"
        ReportText.HeadingMonths -> "Month by month"
        ReportText.ColumnMonth -> "Month"
        ReportText.ColumnDaysInReport -> "Days in this report"
        ReportText.HeadingCalendar -> "Calendar"
        ReportText.LegendNothing -> "Nothing logged"
        ReportText.LegendPainFree -> "Pain-free"
        ReportText.LegendMild -> "Mild, 1–3"
        ReportText.LegendModerate -> "Moderate, 4–6, or not logged"
        ReportText.LegendSevere -> "Severe, 7–10"
        ReportText.HeadingMigraines -> "Migraines"
        ReportText.NoMigraines -> "No migraine was logged in this period."
        ReportText.ColumnStart -> "Start"
        ReportText.ColumnDuration -> "Duration"
        ReportText.ColumnPeak -> "Peak"
        ReportText.ColumnImpact -> "Impact"
        ReportText.ColumnWhere -> "Where it hurts"
        ReportText.ColumnSymptoms -> "Symptoms"
        ReportText.ColumnTriggers -> "Triggers"
        ReportText.ColumnMedications -> "Medications"
        ReportText.StartCell -> "%1\$s, %2\$s"
        ReportText.AllDayStart -> "all day"
        ReportText.AllDayDuration -> "All day"
        ReportText.BeganBefore -> ", began before the period"
        ReportText.ZoneUnknown -> " (%1\$s, shown in UTC)"
        ReportText.InProgress -> "In progress"
        ReportText.Minutes -> "%1\$d min"
        ReportText.HoursMinutes -> "%1\$d h %2\$d min"
        ReportText.PeakCell -> "%1\$d · %2\$s"
        ReportText.LevelMild -> "Mild"
        ReportText.LevelModerate -> "Moderate"
        ReportText.LevelSevere -> "Severe"
        ReportText.ImpactNone -> "No impact"
        ReportText.ImpactLessActive -> "Less active"
        ReportText.ImpactHadToStop -> "Had to stop"
        ReportText.ImpactBedRest -> "Bed rest"
        ReportText.HeadingMedications -> "Medications"
        ReportText.NoMedications -> "No medication was logged in this period."
        ReportText.ColumnMedication -> "Medication"
        ReportText.ColumnType -> "Type"
        ReportText.ColumnIntakes -> "Intakes"
        ReportText.ColumnDaysUsed -> "Days used"
        ReportText.ColumnHelped -> "Helped a lot or completely"
        ReportText.NotAsked -> "Not asked"
        ReportText.TypePreventive -> "Preventive"
        ReportText.TypeSimple -> "Simple painkiller"
        ReportText.TypeTriptan -> "Triptan"
        ReportText.TypeCombination -> "Combination or other"
        ReportText.TypeAcuteNotSure -> "For attacks, type not sure"
        ReportText.HeadingNotes -> "Notes"
        ReportText.ColumnDate -> "Date"
        ReportText.ColumnNote -> "Note"
        ReportText.Shortened ->
            "Showing the latest %1\$d of %2\$d migraines. The summary counts all of them."
        ReportText.NotesShortened -> "Notes from the latest %1\$d migraines."
    }
}
