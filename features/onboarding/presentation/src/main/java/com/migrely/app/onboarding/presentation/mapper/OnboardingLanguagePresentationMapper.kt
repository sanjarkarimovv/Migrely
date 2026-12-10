package com.migrely.app.onboarding.presentation.mapper

import com.migrely.app.onboarding.domain.model.OnboardingLanguageDomainModel
import com.migrely.app.onboarding.presentation.model.OnboardingLanguagePresentationModel

class OnboardingLanguagePresentationMapper(
    private val appLanguagePresentationMapper: AppLanguagePresentationMapper
) {
    fun toPresentation(language: OnboardingLanguageDomainModel) =
        OnboardingLanguagePresentationModel(
            chosen = appLanguagePresentationMapper.toPresentation(language.chosen),
            shown = language.shown?.let(appLanguagePresentationMapper::toPresentation)
        )
}
