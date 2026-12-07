package com.migrely.app.onboarding.ui.mapper

import com.migrely.app.onboarding.presentation.model.AppLanguagePresentationModel
import com.migrely.app.onboarding.ui.model.AppLanguageUiModel

class AppLanguageUiMapper {
    fun toUi(language: AppLanguagePresentationModel) = when (language) {
        AppLanguagePresentationModel.MatchPhone -> AppLanguageUiModel.MatchPhone
        AppLanguagePresentationModel.English -> AppLanguageUiModel.English
        AppLanguagePresentationModel.German -> AppLanguageUiModel.German
        AppLanguagePresentationModel.Spanish -> AppLanguageUiModel.Spanish
        AppLanguagePresentationModel.Portuguese -> AppLanguageUiModel.Portuguese
        AppLanguagePresentationModel.French -> AppLanguageUiModel.French
        AppLanguagePresentationModel.Uzbek -> AppLanguageUiModel.Uzbek
    }
}
