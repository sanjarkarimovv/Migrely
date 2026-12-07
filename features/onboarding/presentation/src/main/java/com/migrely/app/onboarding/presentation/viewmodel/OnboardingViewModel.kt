package com.migrely.app.onboarding.presentation.viewmodel

import com.migrely.app.architecture.domain.UseCaseExecutor
import com.migrely.app.architecture.presentation.viewmodel.BaseViewModel
import com.migrely.app.onboarding.domain.model.OnboardingWriteResultDomainModel
import com.migrely.app.onboarding.domain.usecase.FinishOnboardingUseCase
import com.migrely.app.onboarding.domain.usecase.GetAppLanguageUseCase
import com.migrely.app.onboarding.domain.usecase.SaveAppLanguageUseCase
import com.migrely.app.onboarding.domain.usecase.SaveAttackFrequencyUseCase
import com.migrely.app.onboarding.domain.usecase.SaveGoalUseCase
import com.migrely.app.onboarding.domain.usecase.SavePeriodTrackingUseCase
import com.migrely.app.onboarding.presentation.mapper.AppLanguageDomainMapper
import com.migrely.app.onboarding.presentation.mapper.AttackFrequencyDomainMapper
import com.migrely.app.onboarding.presentation.mapper.OnboardingGoalDomainMapper
import com.migrely.app.onboarding.presentation.mapper.OnboardingLanguagePresentationMapper
import com.migrely.app.onboarding.presentation.model.AppLanguagePresentationModel
import com.migrely.app.onboarding.presentation.model.AttackFrequencyPresentationModel
import com.migrely.app.onboarding.presentation.model.OnboardingGoalPresentationModel
import com.migrely.app.onboarding.presentation.model.OnboardingPresentationNotification
import com.migrely.app.onboarding.presentation.model.OnboardingViewState
import com.migrely.app.onboarding.presentation.navigation.OnboardingPresentationNavigationEvent

/**
 * Onboarding (BRD ONB-F1–F3, D76–D79). The UI keeps the step and moves on as soon as an answer is chosen; the view
 * model saves it. A failed save is reported and never holds the user back, and finishing always leads home. Step 1's
 * Language row picks Migrely's language as Settings does (BRD EC-L10N-79, ux 180-uzbek U6). The one thing kept is the
 * number of the latest language read, so an older read that answers last never shows.
 */
@Suppress("LongParameterList")
class OnboardingViewModel(
    private val saveGoalUseCase: SaveGoalUseCase,
    private val saveAttackFrequencyUseCase: SaveAttackFrequencyUseCase,
    private val savePeriodTrackingUseCase: SavePeriodTrackingUseCase,
    private val finishOnboardingUseCase: FinishOnboardingUseCase,
    private val getAppLanguageUseCase: GetAppLanguageUseCase,
    private val saveAppLanguageUseCase: SaveAppLanguageUseCase,
    private val onboardingGoalDomainMapper: OnboardingGoalDomainMapper,
    private val attackFrequencyDomainMapper: AttackFrequencyDomainMapper,
    private val appLanguageDomainMapper: AppLanguageDomainMapper,
    private val onboardingLanguagePresentationMapper: OnboardingLanguagePresentationMapper,
    useCaseExecutor: UseCaseExecutor
) : BaseViewModel<OnboardingViewState, OnboardingPresentationNotification>(useCaseExecutor) {
    /** The number of the latest language read; reads are made and answered on the main thread. */
    private var latestRead = 0

    /** The first time onboarding shows. Its "entered" mark is saved, so a rebuild does not enter again. */
    fun onEnter() = readLanguage()

    /**
     * The screen shows again: rebuilt in a language just picked, after a rotation or a process death, or back from
     * Android's App language page. This read is what shows the new language after a pick.
     */
    fun onResume() = readLanguage()

    fun onLanguageAction(language: AppLanguagePresentationModel) = saveAppLanguageUseCase(
        value = appLanguageDomainMapper.toDomain(language),
        onResult = { result ->
            reportSave(result)
            readLanguage()
        }
    )

    fun onGoalAction(goal: OnboardingGoalPresentationModel) =
        saveGoalUseCase(value = onboardingGoalDomainMapper.toDomain(goal), onResult = ::reportSave)

    fun onFrequencyAction(frequency: AttackFrequencyPresentationModel) = saveAttackFrequencyUseCase(
        value = attackFrequencyDomainMapper.toDomain(frequency),
        onResult = ::reportSave
    )

    fun onPeriodTrackingAction(on: Boolean) =
        savePeriodTrackingUseCase(value = on, onResult = ::reportSave)

    /** The last step is done or skipped. */
    fun onFinishAction() = finishOnboardingUseCase(
        value = Unit,
        onResult = { emitNavigationEvent(OnboardingPresentationNavigationEvent.OnFinished) }
    )

    fun onRestoreAction() =
        emitNavigationEvent(OnboardingPresentationNavigationEvent.OnRestoreBackup)

    private fun readLanguage() {
        val read = ++latestRead
        getAppLanguageUseCase(
            onResult = { language ->
                if (read == latestRead) {
                    updateViewState(
                        OnboardingViewState.Ready(
                            onboardingLanguagePresentationMapper.toPresentation(language)
                        )
                    )
                }
            }
        )
    }

    private fun reportSave(result: OnboardingWriteResultDomainModel) {
        when (result) {
            OnboardingWriteResultDomainModel.Done -> Unit
            OnboardingWriteResultDomainModel.Failed -> notify(
                OnboardingPresentationNotification.NotSaved
            )
        }
    }
}
