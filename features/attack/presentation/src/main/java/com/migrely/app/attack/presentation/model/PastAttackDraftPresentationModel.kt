package com.migrely.app.attack.presentation.model

import java.time.Instant
import java.time.LocalDate
import java.time.ZoneId

/**
 * The times the add screen starts with, shown in [zone]. [latestAllDayDate] is the last date "All day" can take,
 * yesterday (BRD D308 (3)).
 */
data class PastAttackDraftPresentationModel(
    val start: Instant,
    val end: Instant,
    val zone: ZoneId,
    val latestAllDayDate: LocalDate
)
