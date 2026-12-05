package com.migrely.app.attack.domain.model

import java.time.Instant
import java.time.LocalDate
import java.time.ZoneId

/**
 * The times a new past attack starts with, shown in [zone] (BRD D26). [latestAllDayDate] is the last date "All day" can
 * take: yesterday in [zone] (BRD D308 (3)).
 */
data class PastAttackDraftDomainModel(
    val start: Instant,
    val end: Instant,
    val zone: ZoneId,
    val latestAllDayDate: LocalDate
)
