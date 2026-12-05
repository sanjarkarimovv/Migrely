package com.migrely.app.datasource.language.datasource

import com.migrely.app.datasource.preferences.datasource.PreferencesDataSource

/**
 * Android 8 to 12 (BRD D310 (2), design D1): the pick is kept in the app's settings file, which Android's backup carries
 * and "Delete all data" clears, and `PhoneLanguages` puts it first. Android has no per-app language here, so [apply]
 * applies a kept pick: the screens, the formatters and the channel names. One that is not kept changes nothing.
 */
class StoredAppLanguageDataSource(
    private val preferencesDataSource: PreferencesDataSource,
    private val apply: () -> Unit
) : AppLanguageDataSource {
    override fun appLanguage(): String? = preferencesDataSource.appLanguage()

    override fun setAppLanguage(tag: String?) {
        preferencesDataSource.setAppLanguage(tag)
        apply()
    }

    override fun resetAppLanguage() = preferencesDataSource.setAppLanguage(null)
}
