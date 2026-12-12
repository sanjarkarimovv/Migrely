package com.migrely.app.settings.data.repository

import com.migrely.app.datasource.appinfo.datasource.AppInfoDataSource
import com.migrely.app.datasource.attack.datasource.AttackDataSource
import com.migrely.app.datasource.exception.DataException
import com.migrely.app.datasource.language.datasource.AppLanguageDataSource
import com.migrely.app.datasource.preferences.datasource.PreferencesDataSource
import com.migrely.app.datasource.widget.datasource.HomeWidgetPinDataSource
import com.migrely.app.settings.data.mapper.AppLanguageDataMapper
import com.migrely.app.settings.data.mapper.AppLanguageDomainMapper
import com.migrely.app.settings.data.mapper.ThemeDataMapper
import com.migrely.app.settings.data.mapper.ThemeDomainMapper
import com.migrely.app.settings.domain.model.AppLanguageDomainModel
import com.migrely.app.settings.domain.model.SettingsDomainModel
import com.migrely.app.settings.domain.model.SettingsWriteResultDomainModel
import com.migrely.app.settings.domain.model.ThemeDomainModel
import com.migrely.app.settings.domain.repository.GetAttackInProgressRepository
import com.migrely.app.settings.domain.repository.GetSettingsRepository
import com.migrely.app.settings.domain.repository.GetThemeRepository
import com.migrely.app.settings.domain.repository.RequestWidgetPinRepository
import com.migrely.app.settings.domain.repository.SetAppLanguageRepository
import com.migrely.app.settings.domain.repository.SetPeriodTrackingRepository
import com.migrely.app.settings.domain.repository.SetThemeRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.map

@Suppress("LongParameterList")
class SettingsRepository(
    private val preferencesDataSource: PreferencesDataSource,
    private val appInfoDataSource: AppInfoDataSource,
    private val attackDataSource: AttackDataSource,
    private val appLanguageDataSource: AppLanguageDataSource,
    private val homeWidgetPinDataSource: HomeWidgetPinDataSource,
    private val themeDomainMapper: ThemeDomainMapper,
    private val themeDataMapper: ThemeDataMapper,
    private val appLanguageDomainMapper: AppLanguageDomainMapper,
    private val appLanguageDataMapper: AppLanguageDataMapper
) : GetSettingsRepository,
    SetPeriodTrackingRepository,
    SetThemeRepository,
    GetThemeRepository,
    GetAttackInProgressRepository,
    SetAppLanguageRepository,
    RequestWidgetPinRepository {
    override fun settings() = SettingsDomainModel(
        periodTracking = preferencesDataSource.periodTracking(),
        theme = themeDomainMapper.toDomain(preferencesDataSource.theme()),
        language = appLanguageDomainMapper.toDomain(appLanguageDataSource.appLanguage()),
        version = appInfoDataSource.versionName(),
        attackInProgress = attackInProgressNow(),
        widgetPinSupported = homeWidgetPinDataSource.isPinSupported()
    )

    /** Null when the diary cannot be read, which keeps "Share and rate" hidden (BRD EC-SHR-12). */
    private fun attackInProgressNow(): Boolean? = try {
        attackDataSource.inProgress() != null
    } catch (_: DataException) {
        null
    }

    override fun setPeriodTracking(on: Boolean): SettingsWriteResultDomainModel = write {
        preferencesDataSource.setPeriodTracking(on)
    }

    override fun setTheme(theme: ThemeDomainModel): SettingsWriteResultDomainModel = write {
        preferencesDataSource.setTheme(themeDataMapper.toData(theme))
    }

    /**
     * Nothing is written when the language is already this one, so a second tap of a double tap, or the current
     * language picked again, changes nothing and recreates nothing (EC-L10N-60). The language is compared, not the
     * whole tag, as Settings reads it: Android's App language page stores a region ("es-ES"), which picking Español
     * again keeps (D304). A tag set by adb that Migrely does not speak, or Uzbek in another script ("uz-Arab-AF"),
     * reads as the phone's: "Match the phone" then clears it, and Özbekça writes "uz" (add-uzbek-localization D1).
     */
    override fun setAppLanguage(language: AppLanguageDomainModel): SettingsWriteResultDomainModel {
        val tag = appLanguageDataMapper.toData(language)
        val current = appLanguageDataSource.appLanguage()
        val sameLanguage = tag != null && appLanguageDomainMapper.toDomain(current) == language
        return if (current == tag || sameLanguage) {
            SettingsWriteResultDomainModel.Done
        } else {
            write { appLanguageDataSource.setAppLanguage(tag) }
        }
    }

    override fun theme(): Flow<ThemeDomainModel> =
        preferencesDataSource.themeChanges().map(themeDomainMapper::toDomain)

    /** A storage failure reads as no attack, so the chosen theme stays; the flow then ends. */
    override fun attackInProgress(): Flow<Boolean> =
        attackDataSource.inProgressChanges().catch { exception ->
            if (exception is DataException) emit(false) else throw exception
        }

    override fun requestWidgetPin() = homeWidgetPinDataSource.requestPin()

    private inline fun write(block: () -> Unit) = try {
        block()
        SettingsWriteResultDomainModel.Done
    } catch (_: DataException) {
        SettingsWriteResultDomainModel.Failed
    }
}
