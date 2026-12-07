package com.migrely.app.di

import com.migrely.app.datasource.language.datasource.AppLanguageDataSource
import com.migrely.app.datasource.language.datasource.ScreenLanguageDataSource
import com.migrely.app.onboarding.data.mapper.AppLanguageDataMapper
import com.migrely.app.onboarding.data.mapper.AppLanguageDomainMapper
import com.migrely.app.onboarding.data.repository.OnboardingLanguageRepository
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent

/**
 * Step 1's Language row (BRD EC-L10N-79, ux 180-uzbek U6), over the same language data sources as Settings. Apart from
 * [OnboardingModule], whose view model has a presentation mapper of the same name.
 */
@Module
@InstallIn(SingletonComponent::class)
internal object OnboardingLanguageModule {
    @Provides
    fun providesOnboardingLanguageRepository(
        appLanguageDataSource: AppLanguageDataSource,
        screenLanguageDataSource: ScreenLanguageDataSource
    ) = OnboardingLanguageRepository(
        appLanguageDataSource,
        screenLanguageDataSource,
        AppLanguageDataMapper(),
        AppLanguageDomainMapper()
    )
}
