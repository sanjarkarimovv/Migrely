package com.migrely.app.datasource.language.datasource

/**
 * The language Migrely's screens are in now, as a language subtag such as `uz`: the formatting locale's language
 * (BRD D195, D304), so the phone's language counts when nothing is picked. Blocks; never throws.
 */
interface ScreenLanguageDataSource {
    fun screenLanguage(): String
}
