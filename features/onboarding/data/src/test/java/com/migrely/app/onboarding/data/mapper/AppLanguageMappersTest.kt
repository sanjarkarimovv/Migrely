package com.migrely.app.onboarding.data.mapper

import com.migrely.app.onboarding.domain.model.AppLanguageDomainModel
import org.junit.Assert.assertEquals
import org.junit.Test

class AppLanguageMappersTest {
    @Test
    fun `Every language goes to its locales_config tag and back`() {
        AppLanguageDomainModel.entries.forEach { language ->
            assertEquals(
                language,
                AppLanguageDomainMapper().toDomain(AppLanguageDataMapper().toData(language))
            )
        }
    }

    @Test
    fun `A tag reads by its language, and another script or language as the phone's`() {
        mapOf(
            "pt-BR" to AppLanguageDomainModel.Portuguese,
            "uz-UZ" to AppLanguageDomainModel.Uzbek,
            "uz-Latn-AF" to AppLanguageDomainModel.Uzbek,
            "uz-Cyrl-UZ" to AppLanguageDomainModel.MatchPhone,
            "uz-Arab-AF" to AppLanguageDomainModel.MatchPhone,
            "ru" to AppLanguageDomainModel.MatchPhone,
            "" to AppLanguageDomainModel.MatchPhone
        ).forEach { (tag, language) ->
            assertEquals(tag, language, AppLanguageDomainMapper().toDomain(tag))
        }
    }
}
