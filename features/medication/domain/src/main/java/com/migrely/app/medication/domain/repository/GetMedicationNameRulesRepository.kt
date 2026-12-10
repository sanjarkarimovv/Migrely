package com.migrely.app.medication.domain.repository

import com.migrely.app.names.domain.NameRules

interface GetMedicationNameRulesRepository {
    /** The rules two medication names are compared by: Uzbek's when the screens are in Uzbek (BRD D312 (17) (b)). */
    fun nameRules(): NameRules
}
