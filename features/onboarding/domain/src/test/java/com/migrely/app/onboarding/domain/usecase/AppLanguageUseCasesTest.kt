package com.migrely.app.onboarding.domain.usecase

import com.migrely.app.coroutine.CoroutineContextProvider
import com.migrely.app.onboarding.domain.model.AppLanguageDomainModel
import com.migrely.app.onboarding.domain.model.OnboardingLanguageDomainModel
import com.migrely.app.onboarding.domain.model.OnboardingWriteResultDomainModel
import com.migrely.app.onboarding.domain.repository.GetAppLanguageRepository
import com.migrely.app.onboarding.domain.repository.SetAppLanguageRepository
import org.junit.Assert.assertEquals
import org.junit.Test
import org.mockito.kotlin.given
import org.mockito.kotlin.mock

class AppLanguageUseCasesTest {
    private val context = CoroutineContextProvider.Default

    @Test
    fun `When reading the language then the repository's choice and language shown`() {
        val repository: GetAppLanguageRepository = mock()
        val language = OnboardingLanguageDomainModel(
            chosen = AppLanguageDomainModel.MatchPhone,
            shown = AppLanguageDomainModel.English
        )
        given(repository.appLanguage()).willReturn(language)

        assertEquals(language, GetAppLanguageUseCase(repository, context).executeInBackground(Unit))
    }

    @Test
    fun `When a language is picked then the repository keeps it, with its result`() {
        val repository: SetAppLanguageRepository = mock()
        given(repository.setAppLanguage(AppLanguageDomainModel.Uzbek))
            .willReturn(OnboardingWriteResultDomainModel.Failed)

        assertEquals(
            OnboardingWriteResultDomainModel.Failed,
            SaveAppLanguageUseCase(repository, context)
                .executeInBackground(AppLanguageDomainModel.Uzbek)
        )
    }
}
