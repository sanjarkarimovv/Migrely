package com.migrely.app.history.domain.model

import com.migrely.app.attackdays.domain.AllDay
import java.time.Instant
import java.time.ZoneId

/** An attack as History shows it. [end] is null while it is in progress; [peakIntensity] is null when never recorded. */
data class HistoryAttackDomainModel(
    val id: String,
    val start: Instant,
    val startZone: ZoneId,
    val end: Instant?,
    val peakIntensity: Int?
) {
    /** The whole of one date in its own zone (BRD D308): History shows "All day" in place of times. */
    val isAllDay: Boolean get() = AllDay.isAllDay(start, end, startZone)
}
