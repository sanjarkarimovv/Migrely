package com.migrely.app.settings.domain.usecase

import com.migrely.app.coroutine.CoroutineContextProvider
import com.migrely.app.settings.domain.model.AppLanguageDomainModel
import com.migrely.app.settings.domain.model.SettingsWriteResultDomainModel
import com.migrely.app.settings.domain.repository.SetAppLanguageRepository
import org.junit.Assert.assertEquals
import org.junit.Test
import org.mockito.kotlin.given
import org.mockito.kotlin.mock

class SetAppLanguageUseCaseTest {
    private val repository: SetAppLanguageRepository = mock()
    private val classUnderTest = SetAppLanguageUseCase(repository, CoroutineContextProvider.Default)

    @Test
    fun `When picking a language then it is kept, with how that went`() {
        given(repository.setAppLanguage(AppLanguageDomainModel.German))
            .willReturn(SettingsWriteResultDomainModel.Done)
        given(repository.setAppLanguage(AppLanguageDomainModel.MatchPhone))
            .willReturn(SettingsWriteResultDomainModel.Failed)

        assertEquals(
            SettingsWriteResultDomainModel.Done,
            classUnderTest.executeInBackground(AppLanguageDomainModel.German)
        )
        assertEquals(
            SettingsWriteResultDomainModel.Failed,
            classUnderTest.executeInBackground(AppLanguageDomainModel.MatchPhone)
        )
    }
}
