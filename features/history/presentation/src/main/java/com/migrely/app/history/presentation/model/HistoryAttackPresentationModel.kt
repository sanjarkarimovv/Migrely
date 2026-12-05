package com.migrely.app.history.presentation.model

import java.time.Instant
import java.time.ZoneId

/**
 * [end] is null while the attack is in progress; [peakIntensity] is null when never recorded. [allDay] shows "All day"
 * in place of the times (BRD D308).
 */
data class HistoryAttackPresentationModel(
    val id: String,
    val start: Instant,
    val startZone: ZoneId,
    val end: Instant?,
    val peakIntensity: Int?,
    val allDay: Boolean = false
)
