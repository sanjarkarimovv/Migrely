package com.migrely.app.onboarding.ui.mapper

import com.migrely.app.onboarding.presentation.model.OnboardingViewState
import com.migrely.app.onboarding.ui.model.OnboardingLanguageUiModel

class OnboardingViewStateUiMapper(private val appLanguageUiMapper: AppLanguageUiMapper) {
    /** Null while loading: the row then shows its label only (ux 180-uzbek U6). */
    fun toUi(viewState: OnboardingViewState): OnboardingLanguageUiModel? = when (viewState) {
        OnboardingViewState.Loading -> null
        is OnboardingViewState.Ready -> OnboardingLanguageUiModel(
            chosen = appLanguageUiMapper.toUi(viewState.language.chosen),
            shown = viewState.language.shown?.let(appLanguageUiMapper::toUi)
        )
    }
}
