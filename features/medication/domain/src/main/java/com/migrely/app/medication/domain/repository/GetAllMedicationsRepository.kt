package com.migrely.app.medication.domain.repository

import com.migrely.app.medication.domain.model.MedicationsResultDomainModel

interface GetAllMedicationsRepository {
    /** Every medication, archived ones included, for the duplicate check (design D11). */
    fun allMedications(): MedicationsResultDomainModel
}
