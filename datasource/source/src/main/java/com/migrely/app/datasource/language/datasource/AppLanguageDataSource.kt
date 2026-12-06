package com.migrely.app.datasource.language.datasource

/**
 * The language picked for Migrely (BRD D310, design D1), as a language tag such as `de`, or null when Migrely matches
 * the phone. On Android 13 and newer it is the system's per-app language, with no copy of the app's own, so Android's
 * "App language" page and Settings always agree; on Android 8 to 12 it is kept in the app's settings file. Every
 * function blocks.
 */
interface AppLanguageDataSource {
    fun appLanguage(): String?

    /**
     * Picks [tag], or matches the phone again when it is null, and applies it at once: the screens come back in it with
     * their state kept, and the notifications' words and channel names follow. Throws
     * [com.migrely.app.datasource.exception.DataException] when the pick could not be kept; the language then stays.
     */
    fun setAppLanguage(tag: String?)

    /**
     * Matches the phone again for "Delete all data" (BRD EC-L10N-57), which starts the app again afterwards, so it is
     * not applied to the screens shown now. Throws [com.migrely.app.datasource.exception.DataException] when it could
     * not be kept.
     */
    fun resetAppLanguage()
}
