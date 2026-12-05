package com.migrely.app.attack.presentation.mapper

import com.migrely.app.attack.domain.model.AllDaySwitchDomainModel
import com.migrely.app.attack.presentation.model.AllDaySwitchPresentationModel

class AllDaySwitchPresentationMapper {
    fun toPresentation(allDay: AllDaySwitchDomainModel): AllDaySwitchPresentationModel =
        when (allDay) {
            AllDaySwitchDomainModel.NotOffered -> AllDaySwitchPresentationModel.NotOffered
            AllDaySwitchDomainModel.NotYet -> AllDaySwitchPresentationModel.NotYet
            AllDaySwitchDomainModel.Off -> AllDaySwitchPresentationModel.Off
            is AllDaySwitchDomainModel.On ->
                AllDaySwitchPresentationModel.On(allDay.date, allDay.latestDate)
        }
}
