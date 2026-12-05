package com.migrely.app.attack.domain.model

import java.time.LocalDate

/** What the details screen's "All day" switch can do for an attack, in the attack's own zone (BRD D308 (2), (3)). */
sealed interface AllDaySwitchDomainModel {
    /** The attack is in progress: no switch. */
    data object NotOffered : AllDaySwitchDomainModel

    /** The attack started today: the switch is off and cannot be turned on until tomorrow. */
    data object NotYet : AllDaySwitchDomainModel

    data object Off : AllDaySwitchDomainModel

    /** The attack is the whole of [date]; another date can be picked up to [latestDate], yesterday. */
    data class On(val date: LocalDate, val latestDate: LocalDate) : AllDaySwitchDomainModel
}
