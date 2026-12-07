package com.migrely.app.onboarding.domain.usecase

import com.migrely.app.architecture.domain.usecase.BackgroundExecutingUseCase
import com.migrely.app.coroutine.CoroutineContextProvider
import com.migrely.app.onboarding.domain.model.OnboardingLanguageDomainModel
import com.migrely.app.onboarding.domain.repository.GetAppLanguageRepository

/** The stored language pick and the language the screens are in, for step 1's Language row (BRD EC-L10N-79). */
class GetAppLanguageUseCase(
    private val getAppLanguageRepository: GetAppLanguageRepository,
    coroutineContextProvider: CoroutineContextProvider
) : BackgroundExecutingUseCase<Unit, OnboardingLanguageDomainModel>(coroutineContextProvider) {
    override fun executeInBackground(request: Unit): OnboardingLanguageDomainModel =
        getAppLanguageRepository.appLanguage()
}
