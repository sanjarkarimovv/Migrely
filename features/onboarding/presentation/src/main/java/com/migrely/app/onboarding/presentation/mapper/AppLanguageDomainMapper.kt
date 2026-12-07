package com.migrely.app.onboarding.presentation.mapper

import com.migrely.app.onboarding.domain.model.AppLanguageDomainModel
import com.migrely.app.onboarding.presentation.model.AppLanguagePresentationModel

class AppLanguageDomainMapper {
    fun toDomain(language: AppLanguagePresentationModel): AppLanguageDomainModel = when (language) {
        AppLanguagePresentationModel.MatchPhone -> AppLanguageDomainModel.MatchPhone
        AppLanguagePresentationModel.English -> AppLanguageDomainModel.English
        AppLanguagePresentationModel.German -> AppLanguageDomainModel.German
        AppLanguagePresentationModel.Spanish -> AppLanguageDomainModel.Spanish
        AppLanguagePresentationModel.Portuguese -> AppLanguageDomainModel.Portuguese
        AppLanguagePresentationModel.French -> AppLanguageDomainModel.French
        AppLanguagePresentationModel.Uzbek -> AppLanguageDomainModel.Uzbek
    }
}
