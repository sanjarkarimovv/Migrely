package com.migrely.app.settings.data.mapper

import com.migrely.app.settings.domain.model.AppLanguageDomainModel
import org.junit.Assert.assertEquals
import org.junit.Test
import org.junit.runner.RunWith
import org.junit.runners.Parameterized

/** The tags are those of `locales_config.xml`, which Android's App language page sets too (D310, EC-L10N-48). */
@RunWith(Parameterized::class)
class AppLanguageMappersTest(
    private val tag: String?,
    private val language: AppLanguageDomainModel
) {
    companion object {
        @JvmStatic
        @Parameterized.Parameters(name = "{0} is {1}")
        fun parameters() = listOf(
            arrayOf(null, AppLanguageDomainModel.MatchPhone),
            arrayOf("en", AppLanguageDomainModel.English),
            arrayOf("de", AppLanguageDomainModel.German),
            arrayOf("es", AppLanguageDomainModel.Spanish),
            arrayOf("pt", AppLanguageDomainModel.Portuguese),
            arrayOf("fr", AppLanguageDomainModel.French),
            arrayOf("uz", AppLanguageDomainModel.Uzbek)
        )
    }

    @Test
    fun `When mapping either way then the same language`() {
        assertEquals(language, AppLanguageDomainMapper().toDomain(tag))
        assertEquals(tag, AppLanguageDataMapper().toData(language))
    }
}

class AppLanguageDomainMapperTest {
    @Test
    fun `Given a tag with a region, as the system page may set, then its language`() {
        mapOf(
            "es-US" to AppLanguageDomainModel.Spanish,
            "pt-BR" to AppLanguageDomainModel.Portuguese,
            "de-AT" to AppLanguageDomainModel.German,
            "en-GB" to AppLanguageDomainModel.English,
            "fr-CA" to AppLanguageDomainModel.French,
            "uz-UZ" to AppLanguageDomainModel.Uzbek,
            "uz-Latn-AF" to AppLanguageDomainModel.Uzbek
        ).forEach { (tag, language) ->
            assertEquals(tag, language, AppLanguageDomainMapper().toDomain(tag))
        }
    }

    /** Only adb can set one; the app then follows the phone's rule for it (D195), so the row says so. */
    @Test
    fun `Given a language Migrely does not speak then the phone's`() {
        listOf("ru", "uz-Cyrl-UZ", "uz-Arab", "de-Cyrl", "", "x-private").forEach { tag ->
            assertEquals(
                tag,
                AppLanguageDomainModel.MatchPhone,
                AppLanguageDomainMapper().toDomain(tag)
            )
        }
    }
}
