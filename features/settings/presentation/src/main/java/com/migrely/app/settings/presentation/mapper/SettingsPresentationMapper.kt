package com.migrely.app.settings.presentation.mapper

import com.migrely.app.settings.domain.model.SettingsDomainModel
import com.migrely.app.settings.presentation.model.SettingsPresentationModel

class SettingsPresentationMapper(
    private val themePresentationMapper: ThemePresentationMapper,
    private val appLanguagePresentationMapper: AppLanguagePresentationMapper
) {
    fun toPresentation(settings: SettingsDomainModel): SettingsPresentationModel {
        val noAttack = settings.attackInProgress == false
        return SettingsPresentationModel(
            periodTracking = settings.periodTracking,
            theme = themePresentationMapper.toPresentation(settings.theme),
            language = appLanguagePresentationMapper.toPresentation(settings.language),
            version = settings.version,
            showShareAndRate = noAttack,
            showWidgetRow = noAttack && settings.widgetPinSupported
        )
    }
}
