package com.migrely.app.locale

import java.time.DayOfWeek
import java.time.temporal.WeekFields
import java.util.Locale

private const val FIRST_DAY_KEYWORD = "fw"
private const val DAY_KEYWORD_LENGTH = 3

/** This locale with its week starting on [firstDay], marked with the `fw` keyword only when it would not already. */
internal fun Locale.withFirstDay(firstDay: DayOfWeek): Locale =
    if (WeekFields.of(this).firstDayOfWeek == firstDay) {
        this
    } else {
        Locale.Builder()
            .setLocale(this)
            .setUnicodeLocaleKeyword(
                FIRST_DAY_KEYWORD,
                firstDay.name.take(DAY_KEYWORD_LENGTH).lowercase(Locale.ROOT)
            )
            .build()
    }
