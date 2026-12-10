package com.migrely.app.onboarding.data.repository

import com.migrely.app.datasource.exception.DataException
import com.migrely.app.datasource.language.datasource.AppLanguageDataSource
import com.migrely.app.datasource.language.datasource.ScreenLanguageDataSource
import com.migrely.app.onboarding.data.mapper.AppLanguageDataMapper
import com.migrely.app.onboarding.data.mapper.AppLanguageDomainMapper
import com.migrely.app.onboarding.domain.model.AppLanguageDomainModel
import com.migrely.app.onboarding.domain.model.OnboardingLanguageDomainModel
import com.migrely.app.onboarding.domain.model.OnboardingWriteResultDomainModel
import com.migrely.app.onboarding.domain.repository.GetAppLanguageRepository
import com.migrely.app.onboarding.domain.repository.SetAppLanguageRepository

/**
 * Step 1's Language row (BRD EC-L10N-65, EC-L10N-79, ux 180-uzbek U6) over the same language data source as Settings, so
 * a pick here and one in Settings behave alike. The row names the language the screens are in, which the app's language
 * rule chose ("en" on a phone in Russian), never the phone's own.
 */
class OnboardingLanguageRepository(
    private val appLanguageDataSource: AppLanguageDataSource,
    private val screenLanguageDataSource: ScreenLanguageDataSource,
    private val appLanguageDataMapper: AppLanguageDataMapper,
    private val appLanguageDomainMapper: AppLanguageDomainMapper
) : GetAppLanguageRepository,
    SetAppLanguageRepository {
    override fun appLanguage() = OnboardingLanguageDomainModel(
        chosen = appLanguageDomainMapper.toDomain(appLanguageDataSource.appLanguage()),
        shown = appLanguageDomainMapper.toDomain(screenLanguageDataSource.screenLanguage())
            .takeUnless { it == AppLanguageDomainModel.MatchPhone }
    )

    /**
     * Nothing is written when the language is already this one, compared as it is read: a region from Android's App
     * language page is kept (D304), and Uzbek in another script reads as the phone's, so Özbekça then writes "uz".
     */
    override fun setAppLanguage(
        language: AppLanguageDomainModel
    ): OnboardingWriteResultDomainModel {
        val tag = appLanguageDataMapper.toData(language)
        val current = appLanguageDataSource.appLanguage()
        val sameLanguage = tag != null && appLanguageDomainMapper.toDomain(current) == language
        return if (current == tag || sameLanguage) {
            OnboardingWriteResultDomainModel.Done
        } else {
            try {
                appLanguageDataSource.setAppLanguage(tag)
                OnboardingWriteResultDomainModel.Done
            } catch (_: DataException) {
                OnboardingWriteResultDomainModel.Failed
            }
        }
    }
}
