package com.migrely.app.di

import android.content.Context
import com.migrely.app.locale.FormattingLocales
import com.migrely.app.locale.PdfLanguageNoteShownResolver
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.android.qualifiers.ApplicationContext
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton

/** The formatting locale every date and time formatter reads (BRD D117). */
@Module
@InstallIn(SingletonComponent::class)
internal object LocaleModule {
    @Provides
    @Singleton
    fun providesFormattingLocales() = FormattingLocales()

    /** One rule for the paywall and the report screen: the PDF line in any app language but English (D304). */
    @Provides
    @Singleton
    fun providesPdfLanguageNoteShownResolver(
        @ApplicationContext context: Context,
        formattingLocales: FormattingLocales
    ) = PdfLanguageNoteShownResolver { formattingLocales.of(context) }
}
