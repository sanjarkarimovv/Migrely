package com.migrely.app.locale

import java.time.DayOfWeek
import java.time.temporal.WeekFields
import java.util.Locale

private const val FIRST_DAY_KEYWORD = "fw"
private const val DAY_KEYWORD_LENGTH = 3
private val ENGLISH: String = Locale.ENGLISH.language

/** The languages Migrely's words are written in (BRD D195, D304); `res/xml/locales_config.xml` lists the same. */
val APP_LANGUAGES = setOf(ENGLISH, "de", "es", "pt", "fr")

/**
 * The app's language and the locale every date and time is formatted in (BRD D117, D195), from the phone's language
 * list, in which Android 13's per-app language comes first:
 * - the first language of the list that Migrely speaks ([appLanguages], the shipped [APP_LANGUAGES]) decides;
 * - when it is not English, the formatting locale is that locale, its region kept, so de-AT keeps "Jänner", es-MX
 *   writes "2.5" and pt-PT keeps Portugal's dates under the Brazilian text (BRD D304, design D2);
 * - otherwise the D117 rule applies to the first language of the list, unchanged: a phone in English keeps its own
 *   locale, any other language becomes English with the phone's country (ru-RU gives en-RU), and with no country plain
 *   English. So a list with English ahead of German or French, such as ru-RU, en-US, de-DE, stays en-RU.
 *
 * The week starts where the phone's does: when the resolved locale would start it elsewhere, as plain English does for
 * a Russian phone with no country, or when the user chose another first day in Android's regional preferences, the
 * first language's first day is carried along as the Unicode `fw` keyword. The 12- or 24-hour setting is the system's
 * own and is read where a time is formatted.
 */
class FormattingLocaleResolver(private val appLanguages: Set<String> = APP_LANGUAGES) {
    fun resolve(phoneLocales: List<Locale>): Locale {
        val locales = phoneLocales.ifEmpty { listOf(Locale.getDefault()) }
        val phoneLocale = locales.first()
        val firstDay = WeekFields.of(phoneLocale).firstDayOfWeek
        val translated = locales.firstOrNull { it.language in appLanguages }
            ?.takeIf { it.language != ENGLISH }
        return when {
            translated != null -> withFirstDay(translated, firstDay)
            phoneLocale.language == ENGLISH -> phoneLocale
            phoneLocale.country.isEmpty() -> withFirstDay(Locale.ENGLISH, firstDay)
            else -> withFirstDay(Locale(Locale.ENGLISH.language, phoneLocale.country), firstDay)
        }
    }

    private fun withFirstDay(locale: Locale, firstDay: DayOfWeek): Locale =
        if (WeekFields.of(locale).firstDayOfWeek == firstDay) {
            locale
        } else {
            Locale.Builder()
                .setLocale(locale)
                .setUnicodeLocaleKeyword(
                    FIRST_DAY_KEYWORD,
                    firstDay.name.take(DAY_KEYWORD_LENGTH).lowercase(Locale.ROOT)
                )
                .build()
        }
}
