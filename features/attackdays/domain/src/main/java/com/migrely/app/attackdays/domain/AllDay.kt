package com.migrely.app.attackdays.domain

import java.time.Duration
import java.time.Instant
import java.time.LocalDate
import java.time.ZoneId

/**
 * An "all day" migraine (BRD D308): an ordinary attack from the first instant of a date to one minute before the next
 * date begins, in the zone it was logged in. There is no flag; the shape is the rule, for the add screen, details,
 * History, Insights and the report alike. The minute before midnight keeps it on its own date in every count by day,
 * and keeps the next date's all-day migraine from touching it (D308 (4)).
 */
object AllDay {
    private val LAST_MINUTE: Duration = Duration.ofMinutes(1)

    /**
     * The whole of [date] in [zone]. A date whose midnight a clock change skips begins at its first valid instant,
     * and a date of 23 or 25 hours ends a minute before the next one begins (D308 (10)).
     */
    fun range(date: LocalDate, zone: ZoneId): ClosedRange<Instant> =
        date.atStartOfDay(zone).toInstant()..date.plusDays(1).atStartOfDay(zone).toInstant()
            .minus(LAST_MINUTE)

    /** Whether an attack from [start] to [end], logged in [zone], is all day; one in progress never is. */
    fun isAllDay(start: Instant, end: Instant?, zone: ZoneId): Boolean {
        if (end == null) return false
        val whole = range(start.atZone(zone).toLocalDate(), zone)
        return start == whole.start && end == whole.endInclusive
    }
}
