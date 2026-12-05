package com.migrely.app.datasource.language.datasource

import com.migrely.app.datasource.exception.FileDataException
import com.migrely.app.datasource.preferences.datasource.PreferencesDataSource
import org.junit.Assert.assertEquals
import org.junit.Assert.assertThrows
import org.junit.Test
import org.mockito.kotlin.doThrow
import org.mockito.kotlin.given
import org.mockito.kotlin.inOrder
import org.mockito.kotlin.mock
import org.mockito.kotlin.never
import org.mockito.kotlin.verify
import org.mockito.kotlin.whenever

/** Android 8 to 12: the pick is kept in the app's settings file and applied by the app (D310 (2), EC-L10N-60). */
class StoredAppLanguageDataSourceTest {
    private val preferencesDataSource: PreferencesDataSource = mock()
    private val apply: () -> Unit = mock()
    private val classUnderTest = StoredAppLanguageDataSource(preferencesDataSource, apply)

    @Test
    fun `Given a stored pick then it`() {
        given(preferencesDataSource.appLanguage()).willReturn("fr")

        assertEquals("fr", classUnderTest.appLanguage())
    }

    @Test
    fun `When picking then it is kept, then applied`() {
        classUnderTest.setAppLanguage("de")
        classUnderTest.setAppLanguage(null)

        inOrder(preferencesDataSource, apply) {
            verify(preferencesDataSource).setAppLanguage("de")
            verify(apply).invoke()
            verify(preferencesDataSource).setAppLanguage(null)
            verify(apply).invoke()
        }
    }

    @Test
    fun `When the pick cannot be kept then the failure, and the language stays as it is`() {
        whenever(preferencesDataSource.setAppLanguage("es")).doThrow(FileDataException())

        assertThrows(FileDataException::class.java) { classUnderTest.setAppLanguage("es") }
        verify(apply, never()).invoke()
    }

    @Test
    fun `When resetting for Delete all data then it is forgotten, and the restart applies it`() {
        classUnderTest.resetAppLanguage()

        verify(preferencesDataSource).setAppLanguage(null)
        verify(apply, never()).invoke()
    }
}
