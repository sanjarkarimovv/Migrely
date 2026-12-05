package com.migrely.app.datasource.medication.datasource

import com.migrely.app.datasource.medication.model.IntakeDataModel
import com.migrely.app.datasource.medication.model.IntakeEffectDataModel
import com.migrely.app.datasource.session.datasource.SessionSavesDataSource
import java.time.Instant

/**
 * Reports every successful intake write to [sessionSavesDataSource] (BRD D306, design D2). The medication list and the
 * overuse card's acknowledgement are not diary entries and do not count; a write that throws reports nothing.
 */
class SessionReportingMedicationDataSource(
    private val medicationDataSource: MedicationDataSource,
    private val sessionSavesDataSource: SessionSavesDataSource
) : MedicationDataSource by medicationDataSource {
    override fun addIntake(
        medicationId: String,
        attackId: String?,
        takenAt: Instant,
        takenZoneId: String,
        dose: String?
    ) = reported {
        medicationDataSource.addIntake(medicationId, attackId, takenAt, takenZoneId, dose)
    }

    override fun restoreIntake(intake: IntakeDataModel) =
        reported { medicationDataSource.restoreIntake(intake) }

    override fun deleteIntake(intakeId: String) = reported {
        medicationDataSource.deleteIntake(intakeId)
    }

    override fun setIntakeEffect(intakeId: String, effect: IntakeEffectDataModel?) =
        reported { medicationDataSource.setIntakeEffect(intakeId, effect) }

    override fun closeEffectQuestion(intakeId: String) =
        reported { medicationDataSource.closeEffectQuestion(intakeId) }

    private inline fun <T> reported(write: () -> T): T =
        write().also { sessionSavesDataSource.reportSaved() }
}
