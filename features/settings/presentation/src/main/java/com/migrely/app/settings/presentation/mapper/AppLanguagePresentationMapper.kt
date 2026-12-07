package com.migrely.app.settings.presentation.mapper

import com.migrely.app.settings.domain.model.AppLanguageDomainModel
import com.migrely.app.settings.presentation.model.AppLanguagePresentationModel

class AppLanguagePresentationMapper {
    fun toPresentation(language: AppLanguageDomainModel) = when (language) {
        AppLanguageDomainModel.MatchPhone -> AppLanguagePresentationModel.MatchPhone
        AppLanguageDomainModel.English -> AppLanguagePresentationModel.English
        AppLanguageDomainModel.German -> AppLanguagePresentationModel.German
        AppLanguageDomainModel.Spanish -> AppLanguagePresentationModel.Spanish
        AppLanguageDomainModel.Portuguese -> AppLanguagePresentationModel.Portuguese
        AppLanguageDomainModel.French -> AppLanguagePresentationModel.French
        AppLanguageDomainModel.Uzbek -> AppLanguagePresentationModel.Uzbek
    }
}
