package com.migrely.app.settings.domain.repository

import com.migrely.app.settings.domain.model.AppLanguageDomainModel
import com.migrely.app.settings.domain.model.SettingsWriteResultDomainModel

interface SetAppLanguageRepository {
    fun setAppLanguage(language: AppLanguageDomainModel): SettingsWriteResultDomainModel
}
