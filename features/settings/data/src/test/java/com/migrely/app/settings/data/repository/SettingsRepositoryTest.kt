package com.migrely.app.settings.data.repository

import com.migrely.app.datasource.appinfo.datasource.AppInfoDataSource
import com.migrely.app.datasource.attack.datasource.AttackDataSource
import com.migrely.app.datasource.exception.DatabaseDataException
import com.migrely.app.datasource.exception.FileDataException
import com.migrely.app.datasource.language.datasource.AppLanguageDataSource
import com.migrely.app.datasource.preferences.datasource.PreferencesDataSource
import com.migrely.app.datasource.preferences.model.ThemeDataModel
import com.migrely.app.datasource.widget.datasource.HomeWidgetPinDataSource
import com.migrely.app.settings.data.mapper.AppLanguageDataMapper
import com.migrely.app.settings.data.mapper.AppLanguageDomainMapper
import com.migrely.app.settings.data.mapper.ThemeDataMapper
import com.migrely.app.settings.data.mapper.ThemeDomainMapper
import com.migrely.app.settings.domain.model.AppLanguageDomainModel
import com.migrely.app.settings.domain.model.SettingsDomainModel
import com.migrely.app.settings.domain.model.SettingsWriteResultDomainModel
import com.migrely.app.settings.domain.model.ThemeDomainModel
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.flow.toList
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Test
import org.mockito.kotlin.anyOrNull
import org.mockito.kotlin.doThrow
import org.mockito.kotlin.given
import org.mockito.kotlin.mock
import org.mockito.kotlin.never
import org.mockito.kotlin.times
import org.mockito.kotlin.verify
import org.mockito.kotlin.whenever

class SettingsRepositoryTest {
    private val preferencesDataSource: PreferencesDataSource = mock()
    private val appInfoDataSource: AppInfoDataSource = mock()
    private val attackDataSource: AttackDataSource = mock()
    private val appLanguageDataSource: AppLanguageDataSource = mock()
    private val homeWidgetPinDataSource: HomeWidgetPinDataSource = mock()
    private val classUnderTest = SettingsRepository(
        preferencesDataSource,
        appInfoDataSource,
        attackDataSource,
        appLanguageDataSource,
        homeWidgetPinDataSource,
        ThemeDomainMapper(),
        ThemeDataMapper(),
        AppLanguageDomainMapper(),
        AppLanguageDataMapper()
    )

    @Test
    fun `When reading then Track periods and the theme as saved, and the installed version`() {
        given(preferencesDataSource.periodTracking()).willReturn(false)
        given(preferencesDataSource.theme()).willReturn(ThemeDataModel.System)
        given(appInfoDataSource.versionName()).willReturn("1.2.0")
        given(appLanguageDataSource.appLanguage()).willReturn("es")
        given(homeWidgetPinDataSource.isPinSupported()).willReturn(true)

        assertEquals(
            SettingsDomainModel(
                periodTracking = false,
                theme = ThemeDomainModel.System,
                language = AppLanguageDomainModel.Spanish,
                version = "1.2.0",
                attackInProgress = false,
                widgetPinSupported = true
            ),
            classUnderTest.settings()
        )
    }

    @Test
    fun `When reading during an attack then in progress, or unknown when unreadable`() {
        given(preferencesDataSource.theme()).willReturn(ThemeDataModel.Dark)
        given(appInfoDataSource.versionName()).willReturn("1.4.0")
        given(attackDataSource.inProgress()).willReturn(mock())
        assertEquals(true, classUnderTest.settings().attackInProgress)

        given(attackDataSource.inProgress()).willThrow(DatabaseDataException())
        assertEquals(null, classUnderTest.settings().attackInProgress)
    }

    @Test
    fun `When reading where the launcher cannot pin then the widget row is not offered`() {
        given(preferencesDataSource.theme()).willReturn(ThemeDataModel.Dark)
        given(appInfoDataSource.versionName()).willReturn("1.9.0")
        given(homeWidgetPinDataSource.isPinSupported()).willReturn(false)

        assertEquals(false, classUnderTest.settings().widgetPinSupported)
    }

    @Test
    fun `When the widget is asked for then the launcher's dialog is requested`() {
        classUnderTest.requestWidgetPin()

        verify(homeWidgetPinDataSource).requestPin()
    }

    @Test
    fun `When setting then done, or failed when it is not saved`() {
        assertEquals(SettingsWriteResultDomainModel.Done, classUnderTest.setPeriodTracking(true))

        whenever(preferencesDataSource.setPeriodTracking(false)).doThrow(FileDataException())
        assertEquals(SettingsWriteResultDomainModel.Failed, classUnderTest.setPeriodTracking(false))
    }

    @Test
    fun `When choosing a theme then it is saved, or failed when it is not`() {
        assertEquals(
            SettingsWriteResultDomainModel.Done,
            classUnderTest.setTheme(ThemeDomainModel.Light)
        )
        verify(preferencesDataSource).setTheme(ThemeDataModel.Light)

        whenever(preferencesDataSource.setTheme(ThemeDataModel.Dark)).doThrow(FileDataException())
        assertEquals(
            SettingsWriteResultDomainModel.Failed,
            classUnderTest.setTheme(ThemeDomainModel.Dark)
        )
    }

    @Test
    fun `When picking a language then it is kept, or failed when it is not`() {
        assertEquals(
            SettingsWriteResultDomainModel.Done,
            classUnderTest.setAppLanguage(AppLanguageDomainModel.German)
        )
        verify(appLanguageDataSource).setAppLanguage("de")

        whenever(appLanguageDataSource.setAppLanguage("fr")).doThrow(FileDataException())
        assertEquals(
            SettingsWriteResultDomainModel.Failed,
            classUnderTest.setAppLanguage(AppLanguageDomainModel.French)
        )
    }

    @Test
    fun `When matching the phone again then the pick is cleared`() {
        given(appLanguageDataSource.appLanguage()).willReturn("ru")

        classUnderTest.setAppLanguage(AppLanguageDomainModel.MatchPhone)

        verify(appLanguageDataSource).setAppLanguage(null)
    }

    @Test
    fun `Given the language is already the one picked then nothing is written (EC-L10N-60)`() {
        given(appLanguageDataSource.appLanguage()).willReturn("de")

        assertEquals(
            SettingsWriteResultDomainModel.Done,
            classUnderTest.setAppLanguage(AppLanguageDomainModel.German)
        )
        given(appLanguageDataSource.appLanguage()).willReturn(null)
        assertEquals(
            SettingsWriteResultDomainModel.Done,
            classUnderTest.setAppLanguage(AppLanguageDomainModel.MatchPhone)
        )

        verify(appLanguageDataSource, never()).setAppLanguage(anyOrNull())
    }

    /** Android's App language page stores a region; picking that language again keeps it (D304, ux 170). */
    @Test
    fun `Given the system holds the language with a region then picking it again writes nothing`() {
        listOf(
            "es-ES" to AppLanguageDomainModel.Spanish,
            "en-GB" to AppLanguageDomainModel.English,
            "pt-PT" to AppLanguageDomainModel.Portuguese
        ).forEach { (current, language) ->
            given(appLanguageDataSource.appLanguage()).willReturn(current)

            assertEquals(
                SettingsWriteResultDomainModel.Done,
                classUnderTest.setAppLanguage(language)
            )
        }

        verify(appLanguageDataSource, never()).setAppLanguage(anyOrNull())
    }

    @Test
    fun `Given the system holds a regional tag then another language is written`() {
        given(appLanguageDataSource.appLanguage()).willReturn("es-ES")

        classUnderTest.setAppLanguage(AppLanguageDomainModel.German)

        verify(appLanguageDataSource).setAppLanguage("de")
    }

    /**
     * Uzbek in another script, which Android's resources skip, reads as the phone's in Settings, so picking Özbekça
     * writes the Latin "uz" (change add-uzbek-localization D1, PR 2 review).
     */
    @Test
    fun `Given the system holds Uzbek in another script then picking Uzbek writes uz`() {
        listOf("uz-Arab-AF", "uz-Cyrl-UZ").forEach { current ->
            given(appLanguageDataSource.appLanguage()).willReturn(current)

            classUnderTest.setAppLanguage(AppLanguageDomainModel.Uzbek)
        }

        verify(appLanguageDataSource, times(2)).setAppLanguage("uz")
    }

    @Test
    fun `When following the theme then each saved one`() = runTest {
        given(preferencesDataSource.themeChanges())
            .willReturn(flowOf(ThemeDataModel.Dark, ThemeDataModel.Light))

        assertEquals(
            listOf(ThemeDomainModel.Dark, ThemeDomainModel.Light),
            classUnderTest.theme().toList()
        )
    }

    @Test
    fun `When following the attack in progress then as stored, and none when it cannot be read`() =
        runTest {
            given(attackDataSource.inProgressChanges()).willReturn(flowOf(true, false))
            assertEquals(listOf(true, false), classUnderTest.attackInProgress().toList())

            given(attackDataSource.inProgressChanges()).willReturn(
                flow {
                    emit(true)
                    throw DatabaseDataException()
                }
            )
            assertEquals(listOf(true, false), classUnderTest.attackInProgress().toList())
        }
}
