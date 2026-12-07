package com.migrely.app.medication.data.repository

import com.migrely.app.datasource.language.datasource.ScreenLanguageDataSource
import com.migrely.app.names.domain.NameRules
import org.junit.Assert.assertEquals
import org.junit.Test
import org.mockito.kotlin.given
import org.mockito.kotlin.mock

class MedicationNameRulesRepositoryTest {
    private val screenLanguageDataSource: ScreenLanguageDataSource = mock()
    private val classUnderTest = MedicationNameRulesRepository(screenLanguageDataSource)

    @Test
    fun `Given the screens in Uzbek then Uzbek's rules`() {
        given(screenLanguageDataSource.screenLanguage()).willReturn("uz")

        assertEquals(NameRules.Uzbek, classUnderTest.nameRules())
    }

    @Test
    fun `Given the screens in another language then the plain rules`() {
        listOf("en", "de", "es", "pt", "fr").forEach {
            given(screenLanguageDataSource.screenLanguage()).willReturn(it)

            assertEquals(it, NameRules.Plain, classUnderTest.nameRules())
        }
    }
}
