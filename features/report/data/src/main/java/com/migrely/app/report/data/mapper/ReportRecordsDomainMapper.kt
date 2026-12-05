package com.migrely.app.report.data.mapper

import com.migrely.app.datasource.attack.model.AttackTagDataModel
import com.migrely.app.datasource.attack.model.BuiltInSymptomDataModel
import com.migrely.app.datasource.attack.model.BuiltInTriggerDataModel
import com.migrely.app.datasource.attack.model.HeadLocationDataModel
import com.migrely.app.datasource.backup.model.BackupRecordsDataModel
import com.migrely.app.datasource.medication.model.IntakeEffectDataModel
import com.migrely.app.datasource.medication.model.MedicationCategoryDataModel
import com.migrely.app.datasource.medication.model.MedicationKindDataModel
import com.migrely.app.report.domain.model.ReportAttackDomainModel
import com.migrely.app.report.domain.model.ReportBuiltInTagDomainModel
import com.migrely.app.report.domain.model.ReportEffectDomainModel
import com.migrely.app.report.domain.model.ReportIntakeDomainModel
import com.migrely.app.report.domain.model.ReportMedicationCategoryDomainModel
import com.migrely.app.report.domain.model.ReportMedicationKindDomainModel
import com.migrely.app.report.domain.model.ReportRecordsDomainModel
import com.migrely.app.report.domain.model.ReportTagDomainModel
import java.time.DateTimeException
import java.time.ZoneId
import java.time.ZoneOffset

/**
 * The records a report uses. Built-in tags stay typed, so the PDF names them in its language (BRD D309 (3)); the user's
 * own tags and medications stay as typed.
 */
class ReportRecordsDomainMapper {
    fun toDomain(records: BackupRecordsDataModel): ReportRecordsDomainModel {
        val tagNames = records.customTags.associate { it.id to it.name }
        val medications = records.medications.associateBy { it.id }
        val intakesByAttack = records.intakes.filter { it.attackId != null }.groupBy { it.attackId }
        return ReportRecordsDomainModel(
            attacks = records.attacks.map { attack ->
                ReportAttackDomainModel(
                    start = attack.start,
                    zone = zoneOf(attack.startZoneId),
                    unknownZoneName = attack.startZoneId.takeIf { !knows(it) }.orEmpty(),
                    end = attack.end,
                    peakIntensity = attack.intensityPoints.maxOfOrNull { it.value },
                    functionalImpact = attack.functionalImpact,
                    note = attack.note,
                    locations = attack.tags.filterIsInstance<AttackTagDataModel.Location>().map {
                        ReportTagDomainModel.BuiltIn(locationOf(it.location))
                    },
                    symptoms = attack.tags.mapNotNull { symptomOf(it, tagNames) },
                    triggers = attack.tags.mapNotNull { triggerOf(it, tagNames) },
                    medications = intakesByAttack[attack.id].orEmpty().sortedBy {
                        it.takenAt
                    }.mapNotNull { intake ->
                        medications[intake.medicationId]?.let {
                            listOfNotNull(it.name, intake.dose).joinToString(" ")
                        }
                    }
                )
            },
            intakes = records.intakes.mapNotNull { intake ->
                medications[intake.medicationId]?.let { medication ->
                    ReportIntakeDomainModel(
                        medicationName = medication.name,
                        kind = when (medication.kind) {
                            MedicationKindDataModel.Acute -> ReportMedicationKindDomainModel.Acute
                            MedicationKindDataModel.Preventive ->
                                ReportMedicationKindDomainModel.Preventive
                        },
                        category = when (medication.category) {
                            MedicationCategoryDataModel.SimplePainkiller ->
                                ReportMedicationCategoryDomainModel.SimplePainkiller
                            MedicationCategoryDataModel.Triptan ->
                                ReportMedicationCategoryDomainModel.Triptan
                            MedicationCategoryDataModel.CombinationOrOther ->
                                ReportMedicationCategoryDomainModel.CombinationOrOther
                            null -> null
                        },
                        takenAt = intake.takenAt,
                        zone = zoneOf(intake.takenZoneId),
                        effect = when (intake.effect) {
                            IntakeEffectDataModel.NotAtAll -> ReportEffectDomainModel.NotAtAll
                            IntakeEffectDataModel.ALittle -> ReportEffectDomainModel.ALittle
                            IntakeEffectDataModel.ALot -> ReportEffectDomainModel.ALot
                            IntakeEffectDataModel.Completely -> ReportEffectDomainModel.Completely
                            null -> null
                        }
                    )
                }
            },
            painFreeDates = records.dayMarks.filter { it.painFree }.map { it.date }.toSet(),
            visitDates = records.doctorVisits.map { it.date }.toSet()
        )
    }

    /**
     * A database restored from a phone with newer time-zone data can hold a zone this phone does not know; it is read
     * as UTC, as the rest of the app does, rather than stopping the report (review C2).
     */
    @Suppress("SwallowedException")
    private fun zoneOf(zoneId: String): ZoneId = try {
        ZoneId.of(zoneId)
    } catch (exception: DateTimeException) {
        ZoneOffset.UTC
    }

    @Suppress("SwallowedException")
    private fun knows(zoneId: String): Boolean = try {
        ZoneId.of(zoneId)
        true
    } catch (exception: DateTimeException) {
        false
    }

    private fun symptomOf(tag: AttackTagDataModel, tagNames: Map<String, String>) = when (tag) {
        is AttackTagDataModel.BuiltInSymptom -> ReportTagDomainModel.BuiltIn(symptomOf(tag.symptom))
        is AttackTagDataModel.CustomSymptom -> tagNames[tag.tagId]?.let(ReportTagDomainModel::Typed)
        is AttackTagDataModel.Location,
        is AttackTagDataModel.BuiltInTrigger,
        is AttackTagDataModel.CustomTrigger -> null
    }

    private fun triggerOf(tag: AttackTagDataModel, tagNames: Map<String, String>) = when (tag) {
        is AttackTagDataModel.BuiltInTrigger -> ReportTagDomainModel.BuiltIn(triggerOf(tag.trigger))
        is AttackTagDataModel.CustomTrigger -> tagNames[tag.tagId]?.let(ReportTagDomainModel::Typed)
        is AttackTagDataModel.Location,
        is AttackTagDataModel.BuiltInSymptom,
        is AttackTagDataModel.CustomSymptom -> null
    }

    private fun symptomOf(symptom: BuiltInSymptomDataModel) = when (symptom) {
        BuiltInSymptomDataModel.Aura -> ReportBuiltInTagDomainModel.Aura
        BuiltInSymptomDataModel.Nausea -> ReportBuiltInTagDomainModel.Nausea
        BuiltInSymptomDataModel.Vomiting -> ReportBuiltInTagDomainModel.Vomiting
        BuiltInSymptomDataModel.LightSensitivity -> ReportBuiltInTagDomainModel.LightSensitivity
        BuiltInSymptomDataModel.SoundSensitivity -> ReportBuiltInTagDomainModel.SoundSensitivity
        BuiltInSymptomDataModel.SmellSensitivity -> ReportBuiltInTagDomainModel.SmellSensitivity
        BuiltInSymptomDataModel.Dizziness -> ReportBuiltInTagDomainModel.Dizziness
        BuiltInSymptomDataModel.NeckPain -> ReportBuiltInTagDomainModel.NeckPain
    }

    private fun triggerOf(trigger: BuiltInTriggerDataModel) = when (trigger) {
        BuiltInTriggerDataModel.Stress -> ReportBuiltInTagDomainModel.Stress
        BuiltInTriggerDataModel.TooLittleSleep -> ReportBuiltInTagDomainModel.TooLittleSleep
        BuiltInTriggerDataModel.TooMuchSleep -> ReportBuiltInTagDomainModel.TooMuchSleep
        BuiltInTriggerDataModel.SkippedMeal -> ReportBuiltInTagDomainModel.SkippedMeal
        BuiltInTriggerDataModel.Dehydration -> ReportBuiltInTagDomainModel.Dehydration
        BuiltInTriggerDataModel.Alcohol -> ReportBuiltInTagDomainModel.Alcohol
        BuiltInTriggerDataModel.Caffeine -> ReportBuiltInTagDomainModel.Caffeine
        BuiltInTriggerDataModel.Period -> ReportBuiltInTagDomainModel.Period
        BuiltInTriggerDataModel.Weather -> ReportBuiltInTagDomainModel.Weather
        BuiltInTriggerDataModel.BrightLightOrScreens ->
            ReportBuiltInTagDomainModel.BrightLightOrScreens
        BuiltInTriggerDataModel.Smell -> ReportBuiltInTagDomainModel.Smell
        BuiltInTriggerDataModel.PhysicalEffort -> ReportBuiltInTagDomainModel.PhysicalEffort
        BuiltInTriggerDataModel.Travel -> ReportBuiltInTagDomainModel.Travel
    }

    private fun locationOf(location: HeadLocationDataModel) = when (location) {
        HeadLocationDataModel.Left -> ReportBuiltInTagDomainModel.LeftSide
        HeadLocationDataModel.Right -> ReportBuiltInTagDomainModel.RightSide
        HeadLocationDataModel.BothSides -> ReportBuiltInTagDomainModel.BothSides
        HeadLocationDataModel.Forehead -> ReportBuiltInTagDomainModel.Forehead
        HeadLocationDataModel.BackOfHead -> ReportBuiltInTagDomainModel.BackOfHead
        HeadLocationDataModel.AroundEyes -> ReportBuiltInTagDomainModel.AroundEyes
        HeadLocationDataModel.WholeHead -> ReportBuiltInTagDomainModel.WholeHead
    }
}
