package com.migrely.app.locale

import java.time.temporal.WeekFields
import java.util.Locale

/**
 * The locale the doctor report is written and formatted in (BRD D309 (2), design D1). In the app's language it is the
 * app's formatting locale, so the PDF reads as the app does (D304). In another language it is that language with the
 * phone's region, so a Spanish app's English PDF on a US phone reads "2:30 PM" (EC-REP-14); its week starts on the
 * phone's first day. Plain Kotlin on its inputs, so the app's adapter reads the locales and tests can fix them.
 */
class ReportLocaleResolver {
    fun resolve(appLocale: Locale, phoneLocale: Locale, language: String): Locale =
        if (language == appLocale.language) {
            appLocale
        } else {
            LanguageScript.pinned(
                Locale.Builder()
                    .setLanguage(language)
                    .setRegion(phoneLocale.country)
                    .build()
            ).withFirstDay(WeekFields.of(phoneLocale).firstDayOfWeek)
        }
}
