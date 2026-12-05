package com.migrely.app.attack.domain.model

import java.time.Instant
import java.time.LocalDate

/** An attack that has already ended (BRD ATK-F3). */
sealed interface CreatePastAttackRequestDomainModel {
    /** From [start] to [end], as picked. */
    data class Timed(val start: Instant, val end: Instant) : CreatePastAttackRequestDomainModel

    /** The whole of [date] in the device's zone, a date before today (BRD D308). */
    data class AllDay(val date: LocalDate) : CreatePastAttackRequestDomainModel
}
