package com.migrely.app.locale

import com.migrely.app.datasource.exception.FileDataException
import com.migrely.app.datasource.language.datasource.AppLanguageDataSource
import com.migrely.app.datasource.preferences.datasource.PreferencesDataSource
import org.junit.Test
import org.mockito.kotlin.any
import org.mockito.kotlin.anyOrNull
import org.mockito.kotlin.doThrow
import org.mockito.kotlin.given
import org.mockito.kotlin.inOrder
import org.mockito.kotlin.mock
import org.mockito.kotlin.never
import org.mockito.kotlin.times
import org.mockito.kotlin.verify
import org.mockito.kotlin.verifyNoInteractions
import org.mockito.kotlin.whenever

/**
 * A pick kept by Android 8 to 12 moves to the system once on Android 13 and newer: after the phone's update to 13, and
 * after Android's backup from an older phone is restored (D310 (6), design D2, EC-L10N-56).
 */
class AppLanguageMigrationTest {
    private val system: AppLanguageDataSource = mock()
    private val preferencesDataSource: PreferencesDataSource = mock()
    private val log: (String) -> Unit = mock()
    private val classUnderTest = AppLanguageMigration(system, preferencesDataSource, log)

    @Test
    fun `Given no system language below Android 13 then the stored pick stays where it is read`() {
        given(preferencesDataSource.appLanguage()).willReturn("de")

        AppLanguageMigration(system = null, preferencesDataSource, log).migrate()

        verify(preferencesDataSource, never()).setAppLanguage(anyOrNull())
    }

    @Test
    fun `Given no stored pick then the system is left alone`() {
        classUnderTest.migrate()

        verifyNoInteractions(system)
        verify(preferencesDataSource, never()).setAppLanguage(anyOrNull())
    }

    @Test
    fun `Given a stored pick and none in the system then the system gets it, then the copy goes`() {
        given(preferencesDataSource.appLanguage()).willReturn("de")

        classUnderTest.migrate()

        inOrder(system, preferencesDataSource) {
            verify(system).setAppLanguage("de")
            verify(preferencesDataSource).setAppLanguage(null)
        }
    }

    @Test
    fun `Given the system already has a language then the system wins, and the copy goes`() {
        given(preferencesDataSource.appLanguage()).willReturn("de")
        given(system.appLanguage()).willReturn("fr")

        classUnderTest.migrate()

        verify(system, never()).setAppLanguage(anyOrNull())
        verify(preferencesDataSource).setAppLanguage(null)
    }

    @Test
    fun `Given a stored tag Migrely does not speak then it is not written, and the copy goes`() {
        listOf("ru", "", "x-private").forEach { stored ->
            given(preferencesDataSource.appLanguage()).willReturn(stored)

            classUnderTest.migrate()
        }

        verify(system, never()).setAppLanguage(anyOrNull())
        verify(preferencesDataSource, times(3)).setAppLanguage(null)
    }

    @Test
    fun `Given the copy cannot be removed then the start goes on, and the next start finds the system set`() {
        given(preferencesDataSource.appLanguage()).willReturn("es")
        whenever(preferencesDataSource.setAppLanguage(null)).doThrow(FileDataException())

        classUnderTest.migrate()

        verify(system).setAppLanguage("es")
        verify(log).invoke(any())
    }

    @Test
    fun `Given the system cannot take it then the copy stays for the next start`() {
        given(preferencesDataSource.appLanguage()).willReturn("es")
        whenever(system.setAppLanguage("es")).doThrow(FileDataException())

        classUnderTest.migrate()

        verify(preferencesDataSource, never()).setAppLanguage(anyOrNull())
        verify(log).invoke(any())
    }
}
