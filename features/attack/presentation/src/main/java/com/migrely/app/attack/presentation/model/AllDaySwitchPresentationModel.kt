package com.migrely.app.attack.presentation.model

import java.time.LocalDate

/** The details screen's "All day" switch (BRD D308 (2), (3)). */
sealed interface AllDaySwitchPresentationModel {
    /** The attack is in progress: no switch. */
    data object NotOffered : AllDaySwitchPresentationModel

    /** The attack started today: off and disabled, with the reason. */
    data object NotYet : AllDaySwitchPresentationModel

    data object Off : AllDaySwitchPresentationModel

    /** The attack is the whole of [date]; the date row offers days up to [latestDate]. */
    data class On(val date: LocalDate, val latestDate: LocalDate) : AllDaySwitchPresentationModel
}
