package com.migrely.app.settings.domain.usecase

import com.migrely.app.architecture.domain.usecase.BackgroundExecutingUseCase
import com.migrely.app.coroutine.CoroutineContextProvider
import com.migrely.app.settings.domain.model.AppLanguageDomainModel
import com.migrely.app.settings.domain.model.SettingsWriteResultDomainModel
import com.migrely.app.settings.domain.repository.SetAppLanguageRepository

/**
 * Picks Migrely's language (BRD D310, EC-L10N-47, EC-L10N-50): the app comes back in it at once with its state kept, and
 * the notifications follow. Not held back during an attack (design D5). A pick that is not kept leaves the language as
 * it was (EC-L10N-60).
 */
class SetAppLanguageUseCase(
    private val setAppLanguageRepository: SetAppLanguageRepository,
    coroutineContextProvider: CoroutineContextProvider
) : BackgroundExecutingUseCase<AppLanguageDomainModel, SettingsWriteResultDomainModel>(
    coroutineContextProvider
) {
    override fun executeInBackground(
        request: AppLanguageDomainModel
    ): SettingsWriteResultDomainModel = setAppLanguageRepository.setAppLanguage(request)
}
