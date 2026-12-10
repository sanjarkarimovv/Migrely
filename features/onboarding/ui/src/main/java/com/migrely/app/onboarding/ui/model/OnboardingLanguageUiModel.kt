package com.migrely.app.onboarding.ui.model

/** Step 1's Language row (ux 180-uzbek U6): the dialog selects [chosen]; the row names [shown], or nothing when null. */
data class OnboardingLanguageUiModel(val chosen: AppLanguageUiModel, val shown: AppLanguageUiModel?)
