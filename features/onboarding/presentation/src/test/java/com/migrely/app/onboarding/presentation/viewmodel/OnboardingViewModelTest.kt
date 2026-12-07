package com.migrely.app.onboarding.presentation.viewmodel

import com.migrely.app.architecture.presentation.viewmodel.BaseViewModelTest
import com.migrely.app.onboarding.domain.model.AppLanguageDomainModel
import com.migrely.app.onboarding.domain.model.AttackFrequencyDomainModel
import com.migrely.app.onboarding.domain.model.OnboardingGoalDomainModel
import com.migrely.app.onboarding.domain.model.OnboardingLanguageDomainModel
import com.migrely.app.onboarding.domain.model.OnboardingWriteResultDomainModel
import com.migrely.app.onboarding.domain.usecase.FinishOnboardingUseCase
import com.migrely.app.onboarding.domain.usecase.GetAppLanguageUseCase
import com.migrely.app.onboarding.domain.usecase.SaveAppLanguageUseCase
import com.migrely.app.onboarding.domain.usecase.SaveAttackFrequencyUseCase
import com.migrely.app.onboarding.domain.usecase.SaveGoalUseCase
import com.migrely.app.onboarding.domain.usecase.SavePeriodTrackingUseCase
import com.migrely.app.onboarding.presentation.mapper.AppLanguageDomainMapper
import com.migrely.app.onboarding.presentation.mapper.AppLanguagePresentationMapper
import com.migrely.app.onboarding.presentation.mapper.AttackFrequencyDomainMapper
import com.migrely.app.onboarding.presentation.mapper.OnboardingGoalDomainMapper
import com.migrely.app.onboarding.presentation.mapper.OnboardingLanguagePresentationMapper
import com.migrely.app.onboarding.presentation.model.AppLanguagePresentationModel
import com.migrely.app.onboarding.presentation.model.AttackFrequencyPresentationModel
import com.migrely.app.onboarding.presentation.model.OnboardingGoalPresentationModel
import com.migrely.app.onboarding.presentation.model.OnboardingLanguagePresentationModel
import com.migrely.app.onboarding.presentation.model.OnboardingPresentationNotification
import com.migrely.app.onboarding.presentation.model.OnboardingViewState
import com.migrely.app.onboarding.presentation.navigation.OnboardingPresentationNavigationEvent
import kotlinx.coroutines.CoroutineStart.UNDISPATCHED
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.async
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.toList
import kotlinx.coroutines.launch
import kotlinx.coroutines.test.runCurrent
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith
import org.mockito.BDDMockito.willAnswer
import org.mockito.Mock
import org.mockito.junit.MockitoJUnitRunner
import org.mockito.kotlin.any
import org.mockito.kotlin.eq
import org.mockito.kotlin.verify

@RunWith(MockitoJUnitRunner::class)
class OnboardingViewModelTest :
    BaseViewModelTest<
        OnboardingViewState,
        OnboardingPresentationNotification,
        OnboardingViewModel
        >() {
    @Mock private lateinit var saveGoalUseCase: SaveGoalUseCase

    @Mock private lateinit var saveAttackFrequencyUseCase: SaveAttackFrequencyUseCase

    @Mock private lateinit var savePeriodTrackingUseCase: SavePeriodTrackingUseCase

    @Mock private lateinit var finishOnboardingUseCase: FinishOnboardingUseCase

    @Mock private lateinit var getAppLanguageUseCase: GetAppLanguageUseCase

    @Mock private lateinit var saveAppLanguageUseCase: SaveAppLanguageUseCase

    @Before
    fun setUp() {
        classUnderTest = OnboardingViewModel(
            saveGoalUseCase,
            saveAttackFrequencyUseCase,
            savePeriodTrackingUseCase,
            finishOnboardingUseCase,
            getAppLanguageUseCase,
            saveAppLanguageUseCase,
            OnboardingGoalDomainMapper(),
            AttackFrequencyDomainMapper(),
            AppLanguageDomainMapper(),
            OnboardingLanguagePresentationMapper(AppLanguagePresentationMapper()),
            useCaseExecutor
        )
    }

    /** A phone in Russian before any pick: the dialog selects the phone's, the row says English (ux U6 6.2). */
    @Test
    fun `When entering then ready with the language picked and the one shown`() = runTest {
        getAppLanguageUseCase.givenSuccessfulExecution(
            OnboardingLanguageDomainModel(
                chosen = AppLanguageDomainModel.MatchPhone,
                shown = AppLanguageDomainModel.English
            )
        )
        val state = async(start = UNDISPATCHED) { classUnderTest.viewState.first() }

        classUnderTest.onEnter()

        assertEquals(
            OnboardingViewState.Ready(
                OnboardingLanguagePresentationModel(
                    chosen = AppLanguagePresentationModel.MatchPhone,
                    shown = AppLanguagePresentationModel.English
                )
            ),
            state.await()
        )
    }

    /** A read made before a pick, answering after the read the rebuild made, must not show the old language. */
    @OptIn(ExperimentalCoroutinesApi::class)
    @Test
    fun `Given an older language read answers after a newer one then only the newer one shows`() =
        runTest {
            val answers = mutableListOf<(OnboardingLanguageDomainModel) -> Unit>()
            willAnswer { answers += it.getArgument<(OnboardingLanguageDomainModel) -> Unit>(1) }
                .given(useCaseExecutor)
                .execute(useCase = eq(getAppLanguageUseCase), onResult = any(), onException = any())
            val states = mutableListOf<OnboardingViewState>()
            val collector = launch(start = UNDISPATCHED) { classUnderTest.viewState.toList(states) }

            classUnderTest.onEnter()
            classUnderTest.onResume()
            answers[1](
                OnboardingLanguageDomainModel(
                    AppLanguageDomainModel.Uzbek,
                    AppLanguageDomainModel.Uzbek
                )
            )
            answers[0](
                OnboardingLanguageDomainModel(
                    AppLanguageDomainModel.MatchPhone,
                    AppLanguageDomainModel.English
                )
            )
            runCurrent()
            collector.cancel()

            assertEquals(
                listOf(
                    OnboardingViewState.Ready(
                        OnboardingLanguagePresentationModel(
                            chosen = AppLanguagePresentationModel.Uzbek,
                            shown = AppLanguagePresentationModel.Uzbek
                        )
                    )
                ),
                states
            )
        }

    @Test
    fun `When a language is picked then it is saved`() {
        classUnderTest.onLanguageAction(AppLanguagePresentationModel.Uzbek)

        verify(useCaseExecutor).execute(
            useCase = eq(saveAppLanguageUseCase),
            value = eq(AppLanguageDomainModel.Uzbek),
            onResult = any(),
            onException = any()
        )
    }

    /** The language stays; the row reads the language again, and the onboarding message says so (ux U6 6.3). */
    @Test
    fun `Given a language pick is not saved then the user is told and it is read again`() =
        runTest {
            saveAppLanguageUseCase.givenSuccessfulExecution(
                AppLanguageDomainModel.German,
                OnboardingWriteResultDomainModel.Failed
            )
            getAppLanguageUseCase.givenSuccessfulExecution(
                OnboardingLanguageDomainModel(
                    chosen = AppLanguageDomainModel.English,
                    shown = AppLanguageDomainModel.English
                )
            )
            val notification = async(start = UNDISPATCHED) { classUnderTest.notification.first() }
            val state = async(start = UNDISPATCHED) { classUnderTest.viewState.first() }

            classUnderTest.onLanguageAction(AppLanguagePresentationModel.German)

            assertEquals(OnboardingPresentationNotification.NotSaved, notification.await())
            assertEquals(
                OnboardingViewState.Ready(
                    OnboardingLanguagePresentationModel(
                        chosen = AppLanguagePresentationModel.English,
                        shown = AppLanguagePresentationModel.English
                    )
                ),
                state.await()
            )
        }

    @Test
    fun `When answering then each answer is saved`() {
        classUnderTest.onGoalAction(OnboardingGoalPresentationModel.FewerPainkillers)
        classUnderTest.onFrequencyAction(AttackFrequencyPresentationModel.FourToFourteen)
        classUnderTest.onPeriodTrackingAction(false)

        verify(useCaseExecutor).execute(
            useCase = eq(saveGoalUseCase),
            value = eq(OnboardingGoalDomainModel.FewerPainkillers),
            onResult = any(),
            onException = any()
        )
        verify(useCaseExecutor).execute(
            useCase = eq(saveAttackFrequencyUseCase),
            value = eq(AttackFrequencyDomainModel.FourToFourteen),
            onResult = any(),
            onException = any()
        )
        verify(useCaseExecutor).execute(
            useCase = eq(savePeriodTrackingUseCase),
            value = eq(false),
            onResult = any(),
            onException = any()
        )
    }

    @Test
    fun `Given an answer is not saved then the user is told`() = runTest {
        saveGoalUseCase.givenSuccessfulExecution(
            OnboardingGoalDomainModel.FindTriggers,
            OnboardingWriteResultDomainModel.Failed
        )
        val notification = async(start = UNDISPATCHED) { classUnderTest.notification.first() }

        classUnderTest.onGoalAction(OnboardingGoalPresentationModel.FindTriggers)

        assertEquals(OnboardingPresentationNotification.NotSaved, notification.await())
    }

    @Test
    fun `When finishing then home, even if it could not be saved`() = runTest {
        finishOnboardingUseCase.givenSuccessfulExecution(
            Unit,
            OnboardingWriteResultDomainModel.Failed
        )
        val first = async(start = UNDISPATCHED) { classUnderTest.navigationEvent.first() }
        classUnderTest.onFinishAction()
        assertEquals(OnboardingPresentationNavigationEvent.OnFinished, first.await())
    }

    @Test
    fun `When restoring then Your data opens`() = runTest {
        val event = async(start = UNDISPATCHED) { classUnderTest.navigationEvent.first() }

        classUnderTest.onRestoreAction()

        assertEquals(OnboardingPresentationNavigationEvent.OnRestoreBackup, event.await())
    }
}
