package com.migrely.app.onboarding.data.mapper

import com.migrely.app.onboarding.domain.model.AppLanguageDomainModel
import java.util.Locale

/**
 * A language tag as onboarding reads it (BRD D310, EC-L10N-48), by its language alone: Android's App language page can
 * set a region. A language Migrely does not speak, or one in another script such as uz-Cyrl, reads as the phone's
 * (D195, change add-uzbek-localization D1), as in Settings.
 */
class AppLanguageDomainMapper {
    fun toDomain(tag: String?): AppLanguageDomainModel =
        when (tag?.let(Locale::forLanguageTag)?.takeIf(::isLatin)?.language) {
            "en" -> AppLanguageDomainModel.English
            "de" -> AppLanguageDomainModel.German
            "es" -> AppLanguageDomainModel.Spanish
            "pt" -> AppLanguageDomainModel.Portuguese
            "fr" -> AppLanguageDomainModel.French
            "uz" -> AppLanguageDomainModel.Uzbek
            else -> AppLanguageDomainModel.MatchPhone
        }

    private fun isLatin(locale: Locale) = locale.script.isEmpty() || locale.script == LATIN

    private companion object {
        const val LATIN = "Latn"
    }
}
