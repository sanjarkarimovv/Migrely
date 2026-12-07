package com.migrely.app.history.ui.mapper

import com.migrely.app.designsystem.format.UzbekLetters
import com.migrely.app.history.ui.model.CalendarLayoutUiModel
import java.time.YearMonth
import java.time.temporal.WeekFields
import java.util.Locale

private const val DAYS_PER_WEEK = 7

/**
 * Weeks start on the locale's first day, with its weekday initials (BRD EC-TIM-05); read at every call. The app hands it
 * the formatting locale, English with the phone's region, so the initials are English (D117); Uzbek's follow its new
 * letters (D312 (4)).
 */
class CalendarLayoutUiMapper(private val locale: () -> Locale) {
    fun toUi(year: Int, month: Int): CalendarLayoutUiModel {
        val locale = locale()
        val firstDayOfWeek = WeekFields.of(locale).firstDayOfWeek
        val firstOfMonth = YearMonth.of(year, month).atDay(1).dayOfWeek
        return CalendarLayoutUiModel(
            weekdayInitials = (0 until DAYS_PER_WEEK).map { offset ->
                UzbekLetters.initial(firstDayOfWeek.plus(offset.toLong()), locale)
            },
            leadingEmptyDays = Math.floorMod(
                firstOfMonth.value - firstDayOfWeek.value,
                DAYS_PER_WEEK
            )
        )
    }
}
