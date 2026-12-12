package com.migrely.app.settings.ui.model

/**
 * [showShareAndRate] is false during an attack and while that cannot be told (BRD D185, EC-SHR-03, EC-SHR-12).
 * [showWidgetRow] is too, and also where the launcher cannot add the widget (D316, EC-WID-21).
 */
data class SettingsUiModel(
    val periodTracking: Boolean,
    val theme: ThemeUiModel,
    val language: AppLanguageUiModel,
    val version: String,
    val showShareAndRate: Boolean,
    val showWidgetRow: Boolean
)
