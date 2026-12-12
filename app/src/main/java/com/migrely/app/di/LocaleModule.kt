package com.migrely.app.di

import android.app.LocaleManager
import android.content.Context
import android.content.res.Resources
import android.os.Build
import com.migrely.app.datasource.preferences.datasource.PreferencesDataSource
import com.migrely.app.locale.FormattingLocales
import com.migrely.app.locale.PhoneLanguages
import com.migrely.app.locale.SystemLocale
import com.migrely.app.widget.HomeWidgetRefresher
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.android.qualifiers.ApplicationContext
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton

/**
 * The formatting locale every date and time formatter reads (BRD D117), from the phone's languages with the language
 * picked in Settings on Android 8 to 12 first (D310).
 */
@Module
@InstallIn(SingletonComponent::class)
internal object LocaleModule {
    @Provides
    @Singleton
    fun providesFormattingLocales(preferencesDataSource: PreferencesDataSource) = FormattingLocales(
        phoneLanguages = { PhoneLanguages.of(it, preferencesDataSource::appLanguage) }
    )

    /**
     * The system's own language, never Migrely's (BRD D72, D195 (5)): the CSV's separator and the report's region
     * (D309 (2)). On Android 13+ only LocaleManager's system locales skip the per-app language; below, the system
     * configuration is the phone's own.
     */
    @Provides
    @Singleton
    fun providesSystemLocale(@ApplicationContext context: Context) = SystemLocale(
        appLanguageIgnored = {
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
                context.getSystemService(LocaleManager::class.java)?.systemLocales?.get(0)
            } else {
                null
            }
        },
        systemConfiguration = { Resources.getSystem().configuration.locales[0] }
    )

    /** The "Migraine started" widgets follow the app's language (BRD D316, design D4). */
    @Provides
    fun providesHomeWidgetRefresher(
        @ApplicationContext context: Context,
        formattingLocales: FormattingLocales
    ) = HomeWidgetRefresher(context, formattingLocales)
}
