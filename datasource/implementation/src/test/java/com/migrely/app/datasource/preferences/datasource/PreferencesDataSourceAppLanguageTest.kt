package com.migrely.app.datasource.preferences.datasource

import android.content.SharedPreferences
import com.migrely.app.datasource.exception.FileDataException
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Assert.assertThrows
import org.junit.Test
import org.mockito.kotlin.any
import org.mockito.kotlin.anyOrNull
import org.mockito.kotlin.doReturn
import org.mockito.kotlin.given
import org.mockito.kotlin.inOrder
import org.mockito.kotlin.mock
import org.mockito.kotlin.verify

/** The language picked in Settings on Android 8 to 12 (BRD D310 (2), EC-L10N-49). */
class PreferencesDataSourceAppLanguageTest {
    private val editor: SharedPreferences.Editor = mock {
        on { putString(any(), anyOrNull()) } doReturn it
        on { remove(any()) } doReturn it
        on { commit() } doReturn true
    }
    private val preferences: SharedPreferences = mock {
        on { edit() } doReturn editor
    }
    private val classUnderTest = PreferencesDataSourceImpl(preferences, mock())

    @Test
    fun `Given nothing picked then null`() {
        assertNull(classUnderTest.appLanguage())
    }

    @Test
    fun `Given a pick then its tag, under a key that never changes`() {
        given(preferences.getString("app_language", null)).willReturn("de")

        assertEquals("de", classUnderTest.appLanguage())
    }

    @Test
    fun `When picking then the tag is kept under a key that never changes, in one commit`() {
        classUnderTest.setAppLanguage("fr")

        inOrder(editor) {
            verify(editor).putString("app_language", "fr")
            verify(editor).commit()
        }
    }

    @Test
    fun `When matching the phone again then the key goes`() {
        classUnderTest.setAppLanguage(null)

        inOrder(editor) {
            verify(editor).remove("app_language")
            verify(editor).commit()
        }
    }

    @Test
    fun `Given the write does not reach the disk then a file failure`() {
        given(editor.commit()).willReturn(false)

        assertThrows(FileDataException::class.java) { classUnderTest.setAppLanguage("es") }
        assertThrows(FileDataException::class.java) { classUnderTest.setAppLanguage(null) }
    }
}
