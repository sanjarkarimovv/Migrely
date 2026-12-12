package com.migrely.app.di

import android.app.LocaleManager
import android.content.Context
import android.os.Build
import android.util.Log
import com.migrely.app.activity.CurrentActivityHolder
import com.migrely.app.datasource.language.datasource.AppLanguageDataSource
import com.migrely.app.datasource.language.datasource.FormattingScreenLanguageDataSource
import com.migrely.app.datasource.language.datasource.ScreenLanguageDataSource
import com.migrely.app.datasource.language.datasource.StoredAppLanguageDataSource
import com.migrely.app.datasource.language.datasource.SystemAppLanguageDataSource
import com.migrely.app.datasource.notification.datasource.NotificationDataSource
import com.migrely.app.datasource.preferences.datasource.PreferencesDataSource
import com.migrely.app.locale.AppLanguageMigration
import com.migrely.app.locale.FormattingLocales
import com.migrely.app.locale.PickedLanguageApplier
import com.migrely.app.widget.HomeWidgetRefresher
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.android.qualifiers.ApplicationContext
import dagger.hilt.components.SingletonComponent

private const val LOG_TAG = "Migrely"

/**
 * The language picked in Settings (BRD D310, design D1): the system's per-app language on Android 13 and newer, the
 * app's settings file below, and with no LocaleManager, which `PhoneLanguages` reads the same way.
 */
@Module
@InstallIn(SingletonComponent::class)
internal object AppLanguageModule {
    @Provides
    fun providesAppLanguageDataSource(
        @ApplicationContext context: Context,
        preferencesDataSource: PreferencesDataSource,
        formattingLocales: FormattingLocales,
        notificationDataSource: NotificationDataSource,
        homeWidgetRefresher: HomeWidgetRefresher,
        currentActivityHolder: CurrentActivityHolder
    ): AppLanguageDataSource = systemAppLanguage(context) ?: StoredAppLanguageDataSource(
        preferencesDataSource,
        PickedLanguageApplier(
            context = context,
            formattingLocales = formattingLocales,
            notificationDataSource = notificationDataSource,
            refreshWidgets = homeWidgetRefresher::refreshAll,
            resumedActivity = currentActivityHolder::resumed
        )::apply
    )

    /** The screens' language, for the duplicate check's Uzbek letters (change add-uzbek-localization D11). */
    @Provides
    fun providesScreenLanguageDataSource(
        @ApplicationContext context: Context,
        formattingLocales: FormattingLocales
    ): ScreenLanguageDataSource = FormattingScreenLanguageDataSource(context, formattingLocales)

    /** At every start on Android 13 and newer (design D2); with nothing to move to below it. */
    @Provides
    fun providesAppLanguageMigration(
        @ApplicationContext context: Context,
        preferencesDataSource: PreferencesDataSource
    ) = AppLanguageMigration(systemAppLanguage(context), preferencesDataSource) {
        Log.w(LOG_TAG, it)
    }

    private fun systemAppLanguage(context: Context): SystemAppLanguageDataSource? =
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            context.getSystemService(LocaleManager::class.java)?.let(::SystemAppLanguageDataSource)
        } else {
            null
        }
}
