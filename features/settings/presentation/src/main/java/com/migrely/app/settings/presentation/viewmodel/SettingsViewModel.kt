package com.migrely.app.settings.presentation.viewmodel

import com.migrely.app.architecture.domain.UseCaseExecutor
import com.migrely.app.architecture.presentation.viewmodel.BaseViewModel
import com.migrely.app.settings.domain.model.SettingsWriteResultDomainModel
import com.migrely.app.settings.domain.usecase.GetSettingsUseCase
import com.migrely.app.settings.domain.usecase.RequestWidgetPinUseCase
import com.migrely.app.settings.domain.usecase.SetAppLanguageUseCase
import com.migrely.app.settings.domain.usecase.SetPeriodTrackingUseCase
import com.migrely.app.settings.domain.usecase.SetThemeUseCase
import com.migrely.app.settings.presentation.mapper.AppLanguageDomainMapper
import com.migrely.app.settings.presentation.mapper.SettingsPresentationMapper
import com.migrely.app.settings.presentation.mapper.ThemeDomainMapper
import com.migrely.app.settings.presentation.model.AppLanguagePresentationModel
import com.migrely.app.settings.presentation.model.SettingsPresentationNotification
import com.migrely.app.settings.presentation.model.SettingsViewState
import com.migrely.app.settings.presentation.model.ThemePresentationModel
import com.migrely.app.settings.presentation.navigation.SettingsPresentationNavigationEvent

/**
 * Settings (BRD SET-F1, SET-F2, D70, D79, D93–D97, D185, D310, D316), reached from home's header. The one thing kept is the number
 * of the latest read, so a read made before an attack started never shows "Share and rate" when it answers last.
 */
@Suppress("TooManyFunctions", "LongParameterList")
class SettingsViewModel(
    private val getSettingsUseCase: GetSettingsUseCase,
    private val setPeriodTrackingUseCase: SetPeriodTrackingUseCase,
    private val setThemeUseCase: SetThemeUseCase,
    private val setAppLanguageUseCase: SetAppLanguageUseCase,
    private val requestWidgetPinUseCase: RequestWidgetPinUseCase,
    private val settingsPresentationMapper: SettingsPresentationMapper,
    private val themeDomainMapper: ThemeDomainMapper,
    private val appLanguageDomainMapper: AppLanguageDomainMapper,
    useCaseExecutor: UseCaseExecutor
) : BaseViewModel<SettingsViewState, SettingsPresentationNotification>(useCaseExecutor) {
    /** The number of the latest read; reads are made and answered on the main thread. */
    private var latestRead = 0

    fun onEnter() = load()

    /**
     * The screen shows again, after a rotation for example: the settings as they are, the language too, which Android's
     * App language page can change while Migrely is away (EC-L10N-48).
     */
    fun onResume() = load()

    /**
     * An attack started or ended while Settings shows: "Share and rate" and the widget row follow (BRD EC-SHR-13,
     * EC-WID-21).
     */
    fun onAttackChanged() = load()

    /** Nothing is written, rewarded or counted (BRD D185). */
    fun onShareAction() = notify(SettingsPresentationNotification.OpenShareSheet)

    fun onRateAction() = notify(SettingsPresentationNotification.OpenStorePage)

    /** The launcher's own dialog; Migrely shows no message and stores nothing (BRD D316 (7), EC-WID-21). */
    fun onHomeScreenWidgetAction() = requestWidgetPinUseCase()

    fun onBackAction() = emitNavigationEvent(SettingsPresentationNavigationEvent.OnBack)

    fun onRemindersAction() = emitNavigationEvent(SettingsPresentationNavigationEvent.OnReminders)

    fun onYourDataAction() = emitNavigationEvent(SettingsPresentationNavigationEvent.OnYourData)

    fun onWarningSignsAction() =
        emitNavigationEvent(SettingsPresentationNavigationEvent.OnWarningSigns)

    fun onAboutMigrelyAction() =
        emitNavigationEvent(SettingsPresentationNavigationEvent.OnAboutMigrely)

    fun onPrivacyAction() = emitNavigationEvent(SettingsPresentationNavigationEvent.OnPrivacy)

    fun onLicencesAction() = emitNavigationEvent(SettingsPresentationNavigationEvent.OnLicences)

    /** Opens the confirmation; nothing is deleted from here (BRD D96). */
    fun onDeleteAllDataAction() =
        emitNavigationEvent(SettingsPresentationNavigationEvent.OnDeleteAllData)

    fun onPeriodTrackingAction(on: Boolean) = setPeriodTrackingUseCase(
        value = on,
        onResult = ::saved
    )

    /** Every screen turns to the new theme at once, through the app's own theme (BRD D94). */
    fun onThemeAction(theme: ThemePresentationModel) = setThemeUseCase(
        value = themeDomainMapper.toDomain(theme),
        onResult = ::saved
    )

    /**
     * Migrely comes back in the picked language at once, with every screen's state kept (BRD D310, EC-L10N-47). Not held
     * back during an attack (design D5). A pick that is not kept says so and leaves the language (EC-L10N-60).
     */
    fun onLanguageAction(language: AppLanguagePresentationModel) = setAppLanguageUseCase(
        value = appLanguageDomainMapper.toDomain(language),
        onResult = ::saved
    )

    private fun saved(result: SettingsWriteResultDomainModel) {
        when (result) {
            SettingsWriteResultDomainModel.Done -> Unit
            SettingsWriteResultDomainModel.Failed -> notify(
                SettingsPresentationNotification.NotSaved
            )
        }
        load()
    }

    private fun load() {
        val read = ++latestRead
        getSettingsUseCase(
            onResult = {
                if (read == latestRead) {
                    updateViewState(
                        SettingsViewState.Ready(settingsPresentationMapper.toPresentation(it))
                    )
                }
            }
        )
    }
}
