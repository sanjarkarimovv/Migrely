package com.migrely.app.onboarding.data.mapper

import com.migrely.app.onboarding.domain.model.AppLanguageDomainModel

/** The tags of `locales_config.xml`, the ones Android's App language page offers (BRD D310); null is the phone's. */
class AppLanguageDataMapper {
    fun toData(language: AppLanguageDomainModel): String? = when (language) {
        AppLanguageDomainModel.MatchPhone -> null
        AppLanguageDomainModel.English -> "en"
        AppLanguageDomainModel.German -> "de"
        AppLanguageDomainModel.Spanish -> "es"
        AppLanguageDomainModel.Portuguese -> "pt"
        AppLanguageDomainModel.French -> "fr"
        AppLanguageDomainModel.Uzbek -> "uz"
    }
}
