package com.migrely.app.onboarding.data.repository

import com.migrely.app.datasource.exception.FileDataException
import com.migrely.app.datasource.language.datasource.AppLanguageDataSource
import com.migrely.app.datasource.language.datasource.ScreenLanguageDataSource
import com.migrely.app.onboarding.data.mapper.AppLanguageDataMapper
import com.migrely.app.onboarding.data.mapper.AppLanguageDomainMapper
import com.migrely.app.onboarding.domain.model.AppLanguageDomainModel
import com.migrely.app.onboarding.domain.model.OnboardingLanguageDomainModel
import com.migrely.app.onboarding.domain.model.OnboardingWriteResultDomainModel
import org.junit.Assert.assertEquals
import org.junit.Test
import org.mockito.kotlin.anyOrNull
import org.mockito.kotlin.doThrow
import org.mockito.kotlin.given
import org.mockito.kotlin.mock
import org.mockito.kotlin.never
import org.mockito.kotlin.verify
import org.mockito.kotlin.whenever

class OnboardingLanguageRepositoryTest {
    private val appLanguageDataSource: AppLanguageDataSource = mock()
    private val screenLanguageDataSource: ScreenLanguageDataSource = mock()
    private val classUnderTest = OnboardingLanguageRepository(
        appLanguageDataSource,
        screenLanguageDataSource,
        AppLanguageDataMapper(),
        AppLanguageDomainMapper()
    )

    /** A phone in Russian: no pick yet, and the screens are in English, which the row names (ux U6 6.2). */
    @Test
    fun `When reading then the stored pick and the language the screens are in`() {
        given(appLanguageDataSource.appLanguage()).willReturn(null)
        given(screenLanguageDataSource.screenLanguage()).willReturn("en")
        assertEquals(
            OnboardingLanguageDomainModel(
                chosen = AppLanguageDomainModel.MatchPhone,
                shown = AppLanguageDomainModel.English
            ),
            classUnderTest.appLanguage()
        )

        given(appLanguageDataSource.appLanguage()).willReturn("uz")
        given(screenLanguageDataSource.screenLanguage()).willReturn("uz")
        assertEquals(
            OnboardingLanguageDomainModel(
                chosen = AppLanguageDomainModel.Uzbek,
                shown = AppLanguageDomainModel.Uzbek
            ),
            classUnderTest.appLanguage()
        )
    }

    @Test
    fun `Given the screens are in a language Migrely does not name then the row shows no value`() {
        given(appLanguageDataSource.appLanguage()).willReturn(null)
        given(screenLanguageDataSource.screenLanguage()).willReturn("ru")

        assertEquals(null, classUnderTest.appLanguage().shown)
    }

    @Test
    fun `When picking a language then its tag is kept, or failed when it is not`() {
        assertEquals(
            OnboardingWriteResultDomainModel.Done,
            classUnderTest.setAppLanguage(AppLanguageDomainModel.Uzbek)
        )
        verify(appLanguageDataSource).setAppLanguage("uz")

        given(appLanguageDataSource.appLanguage()).willReturn("de")
        whenever(appLanguageDataSource.setAppLanguage(null)).doThrow(FileDataException())
        assertEquals(
            OnboardingWriteResultDomainModel.Failed,
            classUnderTest.setAppLanguage(AppLanguageDomainModel.MatchPhone)
        )
    }

    /** As Settings (EC-L10N-60, D304): the current language picked again, even with a region, writes nothing. */
    @Test
    fun `Given the language is already the one picked then nothing is written`() {
        listOf(
            "uz" to AppLanguageDomainModel.Uzbek,
            "es-ES" to AppLanguageDomainModel.Spanish
        ).forEach { (current, language) ->
            given(appLanguageDataSource.appLanguage()).willReturn(current)

            assertEquals(
                OnboardingWriteResultDomainModel.Done,
                classUnderTest.setAppLanguage(language)
            )
        }
        given(appLanguageDataSource.appLanguage()).willReturn(null)
        classUnderTest.setAppLanguage(AppLanguageDomainModel.MatchPhone)

        verify(appLanguageDataSource, never()).setAppLanguage(anyOrNull())
    }

    /** Uzbek in another script reads as the phone's, so picking Özbekça writes "uz" (add-uzbek-localization D1). */
    @Test
    fun `Given the system holds Uzbek in another script then picking Uzbek writes uz`() {
        given(appLanguageDataSource.appLanguage()).willReturn("uz-Arab-AF")

        classUnderTest.setAppLanguage(AppLanguageDomainModel.Uzbek)

        verify(appLanguageDataSource).setAppLanguage("uz")
    }
}
