package com.migrely.app.onboarding.presentation.model

/**
 * The steps are fixed and the UI keeps which one shows, so the state is the language for step 1's row: [Loading] until it
 * is read, when the row shows its label only (ux 180-uzbek U6).
 */
sealed interface OnboardingViewState {
    data object Loading : OnboardingViewState

    data class Ready(val language: OnboardingLanguagePresentationModel) : OnboardingViewState
}
