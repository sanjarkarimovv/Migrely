package com.migrely.app.datasource.language.datasource

import android.app.Application
import android.app.LocaleManager
import android.os.LocaleList
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.RuntimeEnvironment
import org.robolectric.annotation.Config

/** Android 13 and newer: the pick is the system's per-app language, with no copy of the app's own (D310, design D1). */
@RunWith(RobolectricTestRunner::class)
@Config(sdk = [35], application = Application::class)
class SystemAppLanguageDataSourceTest {
    private val localeManager =
        RuntimeEnvironment.getApplication().getSystemService(LocaleManager::class.java)
    private val classUnderTest = SystemAppLanguageDataSource(localeManager)

    @Test
    fun `Given Migrely follows the system then no pick`() {
        assertNull(classUnderTest.appLanguage())
    }

    @Test
    fun `When picking then the system holds it, so Android's App language page shows it`() {
        classUnderTest.setAppLanguage("de")

        assertEquals("de", localeManager.applicationLocales.toLanguageTags())
        assertEquals("de", classUnderTest.appLanguage())
    }

    @Test
    fun `Given the system page picked a language then Settings reads it (EC-L10N-48)`() {
        localeManager.applicationLocales = LocaleList.forLanguageTags("es-US,en-US")

        assertEquals("es-US", classUnderTest.appLanguage())
    }

    @Test
    fun `When matching the phone again, or resetting, then the system follows the phone`() {
        classUnderTest.setAppLanguage("fr")
        classUnderTest.setAppLanguage(null)
        assertEquals(0, localeManager.applicationLocales.size())

        classUnderTest.setAppLanguage("pt")
        classUnderTest.resetAppLanguage()
        assertNull(classUnderTest.appLanguage())
    }
}
