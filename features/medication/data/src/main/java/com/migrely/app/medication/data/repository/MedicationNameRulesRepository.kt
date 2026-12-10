package com.migrely.app.medication.data.repository

import com.migrely.app.datasource.language.datasource.ScreenLanguageDataSource
import com.migrely.app.medication.domain.repository.GetMedicationNameRulesRepository
import com.migrely.app.names.domain.NameRules

/** Uzbek's rules for medication names while the screens are in Uzbek, the plain ones otherwise (design D11). */
class MedicationNameRulesRepository(
    private val screenLanguageDataSource: ScreenLanguageDataSource
) : GetMedicationNameRulesRepository {
    override fun nameRules(): NameRules =
        if (screenLanguageDataSource.screenLanguage() == UZBEK) NameRules.Uzbek else NameRules.Plain

    private companion object {
        const val UZBEK = "uz"
    }
}
