package com.migrely.app.medication.domain.model

sealed interface MedicationsResultDomainModel {
    /** Medications in the order the repository gives them (the active list: most recently used first, BRD D35). */
    data class Loaded(val medications: List<MedicationDomainModel>) : MedicationsResultDomainModel

    data object Failed : MedicationsResultDomainModel
}
