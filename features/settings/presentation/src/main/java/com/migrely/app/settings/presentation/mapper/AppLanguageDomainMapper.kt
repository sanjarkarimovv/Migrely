package com.migrely.app.settings.presentation.mapper

import com.migrely.app.settings.domain.model.AppLanguageDomainModel
import com.migrely.app.settings.presentation.model.AppLanguagePresentationModel

class AppLanguageDomainMapper {
    fun toDomain(language: AppLanguagePresentationModel) = when (language) {
        AppLanguagePresentationModel.MatchPhone -> AppLanguageDomainModel.MatchPhone
        AppLanguagePresentationModel.English -> AppLanguageDomainModel.English
        AppLanguagePresentationModel.German -> AppLanguageDomainModel.German
        AppLanguagePresentationModel.Spanish -> AppLanguageDomainModel.Spanish
        AppLanguagePresentationModel.Portuguese -> AppLanguageDomainModel.Portuguese
        AppLanguagePresentationModel.French -> AppLanguageDomainModel.French
        AppLanguagePresentationModel.Uzbek -> AppLanguageDomainModel.Uzbek
    }
}
