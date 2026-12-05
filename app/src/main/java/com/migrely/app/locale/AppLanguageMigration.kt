package com.migrely.app.locale

import com.migrely.app.datasource.exception.DataException
import com.migrely.app.datasource.language.datasource.AppLanguageDataSource
import com.migrely.app.datasource.preferences.datasource.PreferencesDataSource
import java.util.Locale

/**
 * Moves a language picked on Android 8 to 12 to the system's per-app language, once, at the start on Android 13 and
 * newer (BRD D310 (6), design D2, EC-L10N-56): after the phone updates to 13, and after Android's backup from an older
 * phone is restored. When the system already has a language, the system wins. Either way the copy in the settings
 * file goes, so the system stays the one place the pick lives.
 *
 * A step that fails is [log]ged and the start goes on; each step is safe to repeat, so the next start finishes it. A
 * tag Migrely does not speak is never written to the system. [system] is null below Android 13, and with no
 * LocaleManager, where the settings file keeps the pick: nothing moves.
 */
class AppLanguageMigration(
    private val system: AppLanguageDataSource?,
    private val preferencesDataSource: PreferencesDataSource,
    private val log: (String) -> Unit
) {
    fun migrate() {
        if (system == null) return
        val stored = preferencesDataSource.appLanguage() ?: return
        try {
            val spoken = Locale.forLanguageTag(stored).language in APP_LANGUAGES
            if (spoken && system.appLanguage() == null) system.setAppLanguage(stored)
            preferencesDataSource.setAppLanguage(null)
        } catch (exception: DataException) {
            log("The language picked on an older Android was not moved: ${exception.message}")
        }
    }
}
