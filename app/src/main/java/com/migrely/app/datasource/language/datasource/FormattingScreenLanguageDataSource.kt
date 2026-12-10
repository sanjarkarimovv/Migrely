package com.migrely.app.datasource.language.datasource

import android.content.Context
import com.migrely.app.locale.FormattingLocales

/** The screens' language from the same resolved locale every screen formats with ([FormattingLocales.of]). */
class FormattingScreenLanguageDataSource(
    private val context: Context,
    private val formattingLocales: FormattingLocales
) : ScreenLanguageDataSource {
    override fun screenLanguage(): String = formattingLocales.of(context).language
}
