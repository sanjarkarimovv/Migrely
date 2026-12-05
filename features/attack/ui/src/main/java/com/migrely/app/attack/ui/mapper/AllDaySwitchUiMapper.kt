package com.migrely.app.attack.ui.mapper

import com.migrely.app.attack.presentation.model.AllDaySwitchPresentationModel
import com.migrely.app.attack.ui.model.AllDaySwitchUiModel

class AllDaySwitchUiMapper {
    fun toUi(allDay: AllDaySwitchPresentationModel): AllDaySwitchUiModel = when (allDay) {
        AllDaySwitchPresentationModel.NotOffered -> AllDaySwitchUiModel.NotOffered
        AllDaySwitchPresentationModel.NotYet -> AllDaySwitchUiModel.NotYet
        AllDaySwitchPresentationModel.Off -> AllDaySwitchUiModel.Off
        is AllDaySwitchPresentationModel.On -> AllDaySwitchUiModel.On(
            allDay.date,
            allDay.latestDate
        )
    }
}
