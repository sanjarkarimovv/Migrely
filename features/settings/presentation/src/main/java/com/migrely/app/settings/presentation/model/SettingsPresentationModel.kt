package com.migrely.app.settings.presentation.model

/**
 * [showShareAndRate] is false during an attack and whenever that cannot be told (BRD D185, EC-SHR-03, EC-SHR-12).
 * [showWidgetRow] is too, and also where the launcher cannot add the widget (D316, EC-WID-21).
 */
data class SettingsPresentationModel(
    val periodTracking: Boolean,
    val theme: ThemePresentationModel,
    val language: AppLanguagePresentationModel,
    val version: String,
    val showShareAndRate: Boolean,
    val showWidgetRow: Boolean
)
