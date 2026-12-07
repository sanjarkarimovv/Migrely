package com.migrely.app.onboarding.presentation.model

/**
 * Step 1's Language row (ux 180-uzbek U6): [chosen] is selected in the dialog; [shown], the language the screens are in,
 * is what the row names, and null when it is not known.
 */
data class OnboardingLanguagePresentationModel(
    val chosen: AppLanguagePresentationModel,
    val shown: AppLanguagePresentationModel?
)
