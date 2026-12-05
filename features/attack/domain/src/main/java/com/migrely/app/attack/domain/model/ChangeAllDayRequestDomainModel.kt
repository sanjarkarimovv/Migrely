package com.migrely.app.attack.domain.model

import java.time.LocalDate

/** A change to the "All day" switch of attack [attackId] (BRD D308 (9)). */
data class ChangeAllDayRequestDomainModel(val attackId: String, val change: AllDayChangeDomainModel)

sealed interface AllDayChangeDomainModel {
    /** The attack becomes the whole of its start date. */
    data object TurnOn : AllDayChangeDomainModel

    /** The attack gets the usual times for its date (BRD D30), not the times it had before. */
    data object TurnOff : AllDayChangeDomainModel

    /** The all-day attack becomes the whole of [date]. */
    data class MoveTo(val date: LocalDate) : AllDayChangeDomainModel
}
