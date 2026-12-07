package com.migrely.app.datasource.language.datasource

import android.app.LocaleManager
import android.os.Build
import android.os.LocaleList
import androidx.annotation.RequiresApi
import com.migrely.app.locale.LanguageScript

/**
 * Android 13 and newer (BRD D310, design D1): the pick is the system's per-app language, which Android's "App language"
 * page shows and changes too, so the two never disagree. Android applies a change itself: the screens are recreated
 * with their state, and the application is told of the new configuration.
 */
@RequiresApi(Build.VERSION_CODES.TIRAMISU)
class SystemAppLanguageDataSource(private val localeManager: LocaleManager) :
    AppLanguageDataSource {
    /** With the likely script of a language written in more than one, so "uz-AF" reads as the Arabic Uzbek it is. */
    override fun appLanguage(): String? =
        localeManager.applicationLocales.takeUnless { it.isEmpty }?.get(0)
            ?.let(LanguageScript::withLikelyScript)?.toLanguageTag()

    override fun setAppLanguage(tag: String?) {
        localeManager.setApplicationLocales(
            tag?.let(LocaleList::forLanguageTags) ?: LocaleList.getEmptyLocaleList()
        )
    }

    override fun resetAppLanguage() = setAppLanguage(null)
}
