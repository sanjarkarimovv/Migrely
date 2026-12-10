package com.migrely.app.onboarding.ui.mapper

import com.migrely.app.onboarding.presentation.model.AppLanguagePresentationModel
import com.migrely.app.onboarding.ui.model.AppLanguageUiModel

class AppLanguageUiToPresentationMapper {
    fun toPresentation(language: AppLanguageUiModel) = when (language) {
        AppLanguageUiModel.MatchPhone -> AppLanguagePresentationModel.MatchPhone
        AppLanguageUiModel.English -> AppLanguagePresentationModel.English
        AppLanguageUiModel.German -> AppLanguagePresentationModel.German
        AppLanguageUiModel.Spanish -> AppLanguagePresentationModel.Spanish
        AppLanguageUiModel.Portuguese -> AppLanguagePresentationModel.Portuguese
        AppLanguageUiModel.French -> AppLanguagePresentationModel.French
        AppLanguageUiModel.Uzbek -> AppLanguagePresentationModel.Uzbek
    }
}
