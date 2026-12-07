package com.migrely.app.locale

import java.time.DayOfWeek
import java.time.temporal.WeekFields
import java.util.Locale

private val ENGLISH: String = Locale.ENGLISH.language

/** The languages Migrely's words are written in (BRD D195, D304); `res/xml/locales_config.xml` lists the same. */
val APP_LANGUAGES = setOf(ENGLISH, "de", "es", "pt", "fr", "uz")

/**
 * The app's language and the locale every date and time is formatted in (BRD D117, D195), from the phone's language
 * list, in which Android 13's per-app language comes first:
 * - the first language of the list that Migrely speaks ([appLanguages], the shipped [APP_LANGUAGES]) decides, in the
 *   script Migrely writes it in ([LanguageScript]): Uzbek counts only in Latin or with Latin likely, as Android's
 *   resource matching does, so uz-Cyrl-UZ is skipped (BRD D312 (2));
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
        val given = phoneLocales.ifEmpty { listOf(Locale.getDefault()) }
        val phoneRegion = phoneRegionFor(given)
        val locales = phoneRegion
            ?.let { region -> listOf(withRegion(given.first(), region)) + given.drop(1) }
            ?: given
        val phoneLocale = locales.first()
        val firstDay = WeekFields.of(phoneRegion ?: phoneLocale).firstDayOfWeek
        // The script is judged on the locale as given: a picked "uz" is Latin, whatever region it takes.
        val translated = locales.zip(given)
            .firstOrNull { (_, asGiven) -> isSpoken(asGiven) }
            ?.first
            ?.takeIf { it.language != ENGLISH }
        return when {
            translated != null -> LanguageScript.pinned(translated).withFirstDay(firstDay)
            phoneLocale.language == ENGLISH -> phoneLocale.withFirstDay(firstDay)
            phoneLocale.country.isEmpty() -> Locale.ENGLISH.withFirstDay(firstDay)
            else -> Locale(Locale.ENGLISH.language, phoneLocale.country).withFirstDay(firstDay)
        }
    }

    /** A language Migrely speaks, in the script its text is written in (Uzbek only in Latin, BRD D312 (2)). */
    private fun isSpoken(locale: Locale): Boolean =
        locale.language in appLanguages && LanguageScript.isWritten(locale)

    /**
     * A language picked in Settings with no region ("de") comes before the phone's own languages: it formats with the
     * phone's country, and its week starts where the phone's does (D310, as D309's PDF). A tag with a region, from
     * Android's App language page or the phone, is kept.
     */
    private fun phoneRegionFor(locales: List<Locale>): Locale? =
        locales.takeIf { it.first().country.isEmpty() }
            ?.drop(1)
            ?.firstOrNull { it.country.isNotEmpty() }

    private fun withRegion(locale: Locale, phone: Locale): Locale =
        Locale.Builder().setLocale(locale).setRegion(phone.country).build()
}
