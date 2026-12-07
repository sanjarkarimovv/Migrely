package com.migrely.app.onboarding.presentation.mapper

import com.migrely.app.onboarding.domain.model.AppLanguageDomainModel
import com.migrely.app.onboarding.presentation.model.AppLanguagePresentationModel

class AppLanguagePresentationMapper {
    fun toPresentation(language: AppLanguageDomainModel): AppLanguagePresentationModel =
        when (language) {
            AppLanguageDomainModel.MatchPhone -> AppLanguagePresentationModel.MatchPhone
            AppLanguageDomainModel.English -> AppLanguagePresentationModel.English
            AppLanguageDomainModel.German -> AppLanguagePresentationModel.German
            AppLanguageDomainModel.Spanish -> AppLanguagePresentationModel.Spanish
            AppLanguageDomainModel.Portuguese -> AppLanguagePresentationModel.Portuguese
            AppLanguageDomainModel.French -> AppLanguagePresentationModel.French
            AppLanguageDomainModel.Uzbek -> AppLanguagePresentationModel.Uzbek
        }
}
