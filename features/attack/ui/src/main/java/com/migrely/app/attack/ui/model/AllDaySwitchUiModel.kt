package com.migrely.app.attack.ui.model

import android.os.Parcelable
import java.time.LocalDate
import kotlinx.parcelize.Parcelize

/** The details screen's "All day" switch (BRD D308 (2), (3)); parcelable with the details it belongs to. */
sealed interface AllDaySwitchUiModel : Parcelable {
    /** The attack is in progress: no switch. */
    @Parcelize
    data object NotOffered : AllDaySwitchUiModel

    /** The attack started today: off and disabled, with the reason under it. */
    @Parcelize
    data object NotYet : AllDaySwitchUiModel

    @Parcelize
    data object Off : AllDaySwitchUiModel

    /** The attack is the whole of [date]; the date row offers days up to [latestDate]. */
    @Parcelize
    data class On(val date: LocalDate, val latestDate: LocalDate) : AllDaySwitchUiModel
}
