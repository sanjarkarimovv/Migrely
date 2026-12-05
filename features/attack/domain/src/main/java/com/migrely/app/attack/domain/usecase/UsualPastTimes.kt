package com.migrely.app.attack.domain.usecase

import java.time.Duration
import java.time.Instant
import java.time.LocalDate
import java.time.ZoneId
import java.time.ZonedDateTime
import java.time.temporal.ChronoUnit

/**
 * The usual times of a past attack (BRD D26): two hours ago to now, rounded down to the minute. For a [day] before
 * today in [zone], the start moves to that day at the same clock time and the end follows two hours later, never
 * after now (BRD D30). The add screen starts with them, and turning "All day" off gives them (BRD D308 (9)).
 */
internal object UsualPastTimes {
    private val DEFAULT_DURATION: Duration = Duration.ofHours(2)

    fun of(day: LocalDate?, now: Instant, zone: ZoneId): ClosedRange<Instant> {
        val end = now.truncatedTo(ChronoUnit.MINUTES)
        val start = end.minus(DEFAULT_DURATION)
        val today = now.atZone(zone).toLocalDate()
        if (day == null || !day.isBefore(today)) return start..end
        val movedStart = ZonedDateTime.of(day, start.atZone(zone).toLocalTime(), zone).toInstant()
        return movedStart..minOf(movedStart.plus(DEFAULT_DURATION), end)
    }
}
