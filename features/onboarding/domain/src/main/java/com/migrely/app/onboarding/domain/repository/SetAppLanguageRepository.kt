package com.migrely.app.onboarding.domain.repository

import com.migrely.app.onboarding.domain.model.AppLanguageDomainModel
import com.migrely.app.onboarding.domain.model.OnboardingWriteResultDomainModel

interface SetAppLanguageRepository {
    fun setAppLanguage(language: AppLanguageDomainModel): OnboardingWriteResultDomainModel
}
