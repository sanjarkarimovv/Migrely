package com.migrely.app.settings.domain.model

/**
 * The settings Settings shows. [periodTracking] is "Track periods" (BRD DAY-F1, D79); [language] is the one picked, or
 * the phone's (D310); [version] is the installed app's version (D97). [attackInProgress] is null when it cannot be told;
 * "Share and rate" and the widget row show only when it is false (D185, D316, EC-SHR-03, EC-SHR-12, EC-WID-21).
 * [widgetPinSupported] is whether the launcher can add the "Migraine started" widget from Migrely (D316).
 */
data class SettingsDomainModel(
    val periodTracking: Boolean,
    val theme: ThemeDomainModel,
    val language: AppLanguageDomainModel,
    val version: String,
    val attackInProgress: Boolean?,
    val widgetPinSupported: Boolean
)
