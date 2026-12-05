package com.migrely.app.attack.ui.model

import android.os.Parcelable
import java.time.Instant
import java.time.LocalDate
import java.time.ZoneId
import kotlinx.parcelize.Parcelize

private const val MILLIS_PER_MINUTE = 60_000L

/**
 * The times picked on the add screen, shown in [zoneId]; saved across rotation and process death (BRD EC-ATK-10).
 * [allDayDate] is the date "All day" stores, or null while the switch is off; it never passes [latestAllDayDate],
 * yesterday when the screen opened (BRD D308 (3), EC-ATK-34).
 */
@Parcelize
data class PastAttackDraftUiModel(
    val startEpochMillis: Long,
    val endEpochMillis: Long,
    val zoneId: String,
    val latestAllDayDate: LocalDate,
    val allDayDate: LocalDate? = null
) : Parcelable {
    /**
     * A new start carries the end along, keeping the duration as in a calendar, but the end never passes
     * [latestEndEpochMillis] and stays at least a minute after the start (BRD D26).
     */
    fun withStart(startEpochMillis: Long, latestEndEpochMillis: Long): PastAttackDraftUiModel {
        val duration = endEpochMillis - this.startEpochMillis
        val end = minOf(startEpochMillis + duration, latestEndEpochMillis)
            .coerceAtLeast(startEpochMillis + MILLIS_PER_MINUTE)
        return copy(startEpochMillis = startEpochMillis, endEpochMillis = end)
    }

    /** "All day" on: the start's date, or yesterday when the start is today (BRD D308 (2), EC-ATK-26). */
    fun withAllDayOn(): PastAttackDraftUiModel {
        val startDate = Instant.ofEpochMilli(
            startEpochMillis
        ).atZone(ZoneId.of(zoneId)).toLocalDate()
        return copy(allDayDate = minOf(startDate, latestAllDayDate))
    }
}
