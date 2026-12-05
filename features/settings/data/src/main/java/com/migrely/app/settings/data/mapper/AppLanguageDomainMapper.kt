package com.migrely.app.settings.data.mapper

import com.migrely.app.settings.domain.model.AppLanguageDomainModel
import java.util.Locale

/**
 * A stored or system language tag as Settings shows it (BRD D310, EC-L10N-48), by its language alone: Android's App
 * language page can set a region. A language Migrely does not speak, which only adb can set, follows the phone's rule
 * (D195), so it reads as the phone's.
 */
class AppLanguageDomainMapper {
    fun toDomain(tag: String?): AppLanguageDomainModel =
        when (tag?.let(Locale::forLanguageTag)?.language) {
            "en" -> AppLanguageDomainModel.English
            "de" -> AppLanguageDomainModel.German
            "es" -> AppLanguageDomainModel.Spanish
            "pt" -> AppLanguageDomainModel.Portuguese
            "fr" -> AppLanguageDomainModel.French
            else -> AppLanguageDomainModel.MatchPhone
        }
}
