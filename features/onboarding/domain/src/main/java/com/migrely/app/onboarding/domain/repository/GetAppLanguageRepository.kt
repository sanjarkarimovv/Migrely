package com.migrely.app.onboarding.domain.repository

import com.migrely.app.onboarding.domain.model.OnboardingLanguageDomainModel

interface GetAppLanguageRepository {
    fun appLanguage(): OnboardingLanguageDomainModel
}
