package com.migrely.app.onboarding.domain.model

/**
 * The language row of step 1 (ux 180-uzbek U6): [chosen] is the stored pick, which the dialog selects; [shown] is the
 * language the screens are in now, which the row names: English on a phone in Russian, never
 * [AppLanguageDomainModel.MatchPhone], and null when it is not known.
 */
data class OnboardingLanguageDomainModel(
    val chosen: AppLanguageDomainModel,
    val shown: AppLanguageDomainModel?
)
