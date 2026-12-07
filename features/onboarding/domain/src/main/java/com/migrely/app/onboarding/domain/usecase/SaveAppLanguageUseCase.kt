package com.migrely.app.onboarding.domain.usecase

import com.migrely.app.architecture.domain.usecase.BackgroundExecutingUseCase
import com.migrely.app.coroutine.CoroutineContextProvider
import com.migrely.app.onboarding.domain.model.AppLanguageDomainModel
import com.migrely.app.onboarding.domain.model.OnboardingWriteResultDomainModel
import com.migrely.app.onboarding.domain.repository.SetAppLanguageRepository

/**
 * Picks Migrely's language from step 1 (BRD D310, EC-L10N-65, EC-L10N-79), as Settings › Language does: the app comes
 * back in it at once, on the same step. A pick that is not kept leaves the language as it was (EC-L10N-60).
 */
class SaveAppLanguageUseCase(
    private val setAppLanguageRepository: SetAppLanguageRepository,
    coroutineContextProvider: CoroutineContextProvider
) : BackgroundExecutingUseCase<AppLanguageDomainModel, OnboardingWriteResultDomainModel>(
    coroutineContextProvider
) {
    override fun executeInBackground(
        request: AppLanguageDomainModel
    ): OnboardingWriteResultDomainModel = setAppLanguageRepository.setAppLanguage(request)
}
