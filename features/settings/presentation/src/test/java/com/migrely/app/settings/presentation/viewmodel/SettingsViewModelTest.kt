package com.migrely.app.settings.presentation.viewmodel

import com.migrely.app.architecture.presentation.viewmodel.BaseViewModelTest
import com.migrely.app.settings.domain.model.AppLanguageDomainModel
import com.migrely.app.settings.domain.model.SettingsDomainModel
import com.migrely.app.settings.domain.model.SettingsWriteResultDomainModel
import com.migrely.app.settings.domain.model.ThemeDomainModel
import com.migrely.app.settings.domain.usecase.GetSettingsUseCase
import com.migrely.app.settings.domain.usecase.RequestWidgetPinUseCase
import com.migrely.app.settings.domain.usecase.SetAppLanguageUseCase
import com.migrely.app.settings.domain.usecase.SetPeriodTrackingUseCase
import com.migrely.app.settings.domain.usecase.SetThemeUseCase
import com.migrely.app.settings.presentation.mapper.AppLanguageDomainMapper
import com.migrely.app.settings.presentation.mapper.AppLanguagePresentationMapper
import com.migrely.app.settings.presentation.mapper.SettingsPresentationMapper
import com.migrely.app.settings.presentation.mapper.ThemeDomainMapper
import com.migrely.app.settings.presentation.mapper.ThemePresentationMapper
import com.migrely.app.settings.presentation.model.AppLanguagePresentationModel
import com.migrely.app.settings.presentation.model.SettingsPresentationModel
import com.migrely.app.settings.presentation.model.SettingsPresentationNotification
import com.migrely.app.settings.presentation.model.SettingsViewState
import com.migrely.app.settings.presentation.model.ThemePresentationModel
import com.migrely.app.settings.presentation.navigation.SettingsPresentationNavigationEvent
import kotlinx.coroutines.CoroutineStart.UNDISPATCHED
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.async
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.take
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
import org.mockito.kotlin.verifyNoInteractions

private val SETTINGS = SettingsDomainModel(
    false,
    ThemeDomainModel.Light,
    AppLanguageDomainModel.Spanish,
    "1.2.0",
    false,
    true
)
private val SHOWN = SettingsPresentationModel(
    false,
    ThemePresentationModel.Light,
    AppLanguagePresentationModel.Spanish,
    "1.2.0",
    true,
    true
)

@RunWith(MockitoJUnitRunner::class)
class SettingsViewModelTest :
    BaseViewModelTest<SettingsViewState, SettingsPresentationNotification, SettingsViewModel>() {
    @Mock private lateinit var getSettingsUseCase: GetSettingsUseCase

    @Mock private lateinit var setPeriodTrackingUseCase: SetPeriodTrackingUseCase

    @Mock private lateinit var setThemeUseCase: SetThemeUseCase

    @Mock private lateinit var setAppLanguageUseCase: SetAppLanguageUseCase

    @Mock private lateinit var requestWidgetPinUseCase: RequestWidgetPinUseCase

    @Before
    fun setUp() {
        classUnderTest = SettingsViewModel(
            getSettingsUseCase,
            setPeriodTrackingUseCase,
            setThemeUseCase,
            setAppLanguageUseCase,
            requestWidgetPinUseCase,
            SettingsPresentationMapper(ThemePresentationMapper(), AppLanguagePresentationMapper()),
            ThemeDomainMapper(),
            AppLanguageDomainMapper(),
            useCaseExecutor
        )
    }

    @Test
    fun `When entering or coming back then the settings`() = runTest {
        getSettingsUseCase.givenSuccessfulExecution(SETTINGS)
        val states = async(start = UNDISPATCHED) { classUnderTest.viewState.take(2).toList() }

        classUnderTest.onEnter()
        classUnderTest.onResume()

        assertEquals(
            List(2) { SettingsViewState.Ready(SHOWN) },
            states.await()
        )
    }

    @Test
    fun `Given Track periods is not saved when turning it off then the user is told`() = runTest {
        getSettingsUseCase.givenSuccessfulExecution(SETTINGS)
        setPeriodTrackingUseCase.givenSuccessfulExecution(
            false,
            SettingsWriteResultDomainModel.Failed
        )
        val notification = async(start = UNDISPATCHED) { classUnderTest.notification.first() }

        classUnderTest.onPeriodTrackingAction(false)

        assertEquals(SettingsPresentationNotification.NotSaved, notification.await())
    }

    @Test
    fun `Given Track periods is not saved then the stored value is read again and shown`() =
        runTest {
            // The datasource puts a failed change back (#278), so the switch shows what is stored.
            getSettingsUseCase.givenSuccessfulExecution(SETTINGS.copy(periodTracking = true))
            setPeriodTrackingUseCase.givenSuccessfulExecution(
                false,
                SettingsWriteResultDomainModel.Failed
            )
            val state = async(start = UNDISPATCHED) { classUnderTest.viewState.first() }

            classUnderTest.onPeriodTrackingAction(false)

            assertEquals(SettingsViewState.Ready(SHOWN.copy(periodTracking = true)), state.await())
        }

    @Test
    fun `When Track periods is saved then the settings are read again`() = runTest {
        getSettingsUseCase.givenSuccessfulExecution(SETTINGS)
        setPeriodTrackingUseCase.givenSuccessfulExecution(
            false,
            SettingsWriteResultDomainModel.Done
        )
        val state = async(start = UNDISPATCHED) { classUnderTest.viewState.first() }

        classUnderTest.onPeriodTrackingAction(false)

        assertEquals(SettingsViewState.Ready(SHOWN), state.await())
    }

    @Test
    fun `When a theme is chosen then it is saved and the settings are read again`() = runTest {
        getSettingsUseCase.givenSuccessfulExecution(SETTINGS)
        setThemeUseCase.givenSuccessfulExecution(
            ThemeDomainModel.System,
            SettingsWriteResultDomainModel.Done
        )
        val state = async(start = UNDISPATCHED) { classUnderTest.viewState.first() }

        classUnderTest.onThemeAction(ThemePresentationModel.System)

        assertEquals(SettingsViewState.Ready(SHOWN), state.await())
    }

    @Test
    fun `Given the theme is not saved when choosing it then the user is told`() = runTest {
        getSettingsUseCase.givenSuccessfulExecution(SETTINGS)
        setThemeUseCase.givenSuccessfulExecution(
            ThemeDomainModel.Dark,
            SettingsWriteResultDomainModel.Failed
        )
        val notification = async(start = UNDISPATCHED) { classUnderTest.notification.first() }

        classUnderTest.onThemeAction(ThemePresentationModel.Dark)

        assertEquals(SettingsPresentationNotification.NotSaved, notification.await())
    }

    @Test
    fun `When a language is picked then it is kept and the settings are read again`() = runTest {
        getSettingsUseCase.givenSuccessfulExecution(SETTINGS)
        setAppLanguageUseCase.givenSuccessfulExecution(
            AppLanguageDomainModel.Spanish,
            SettingsWriteResultDomainModel.Done
        )
        val state = async(start = UNDISPATCHED) { classUnderTest.viewState.first() }

        classUnderTest.onLanguageAction(AppLanguagePresentationModel.Spanish)

        assertEquals(SettingsViewState.Ready(SHOWN), state.await())
    }

    /** The language stays as it was, and Settings reads it again to show it (EC-L10N-60). */
    @Test
    fun `Given the language is not kept when picking it then the user is told`() = runTest {
        getSettingsUseCase.givenSuccessfulExecution(SETTINGS)
        setAppLanguageUseCase.givenSuccessfulExecution(
            AppLanguageDomainModel.French,
            SettingsWriteResultDomainModel.Failed
        )
        val notification = async(start = UNDISPATCHED) { classUnderTest.notification.first() }
        val state = async(start = UNDISPATCHED) { classUnderTest.viewState.first() }

        classUnderTest.onLanguageAction(AppLanguagePresentationModel.French)

        assertEquals(SettingsPresentationNotification.NotSaved, notification.await())
        assertEquals(SettingsViewState.Ready(SHOWN), state.await())
    }

    @Test
    fun `When an item is chosen then its screen opens`() = runTest {
        mapOf(
            classUnderTest::onRemindersAction to SettingsPresentationNavigationEvent.OnReminders,
            classUnderTest::onYourDataAction to SettingsPresentationNavigationEvent.OnYourData,
            classUnderTest::onWarningSignsAction to
                SettingsPresentationNavigationEvent.OnWarningSigns,
            classUnderTest::onAboutMigrelyAction to
                SettingsPresentationNavigationEvent.OnAboutMigrely,
            classUnderTest::onPrivacyAction to SettingsPresentationNavigationEvent.OnPrivacy,
            classUnderTest::onLicencesAction to SettingsPresentationNavigationEvent.OnLicences,
            classUnderTest::onDeleteAllDataAction to
                SettingsPresentationNavigationEvent.OnDeleteAllData,
            classUnderTest::onBackAction to SettingsPresentationNavigationEvent.OnBack
        ).forEach { (action, expected) ->
            val event = async(start = UNDISPATCHED) { classUnderTest.navigationEvent.first() }
            action()
            assertEquals(expected, event.await())
        }
    }

    @Test
    fun `When Share or Rate is chosen then the screen opens it, nothing written`() = runTest {
        mapOf(
            classUnderTest::onShareAction to SettingsPresentationNotification.OpenShareSheet,
            classUnderTest::onRateAction to SettingsPresentationNotification.OpenStorePage
        ).forEach { (action, expected) ->
            val notification =
                async(start = UNDISPATCHED) { classUnderTest.notification.first() }
            action()
            assertEquals(expected, notification.await())
        }
        verifyNoInteractions(setPeriodTrackingUseCase, setThemeUseCase, setAppLanguageUseCase)
    }

    @Test
    fun `Given an attack in progress or unknown then share, rate and the widget row are hidden`() =
        runTest {
            listOf(true, null).forEach { attack ->
                getSettingsUseCase.givenSuccessfulExecution(
                    SETTINGS.copy(attackInProgress = attack)
                )
                val state = async(start = UNDISPATCHED) { classUnderTest.viewState.first() }

                classUnderTest.onEnter()

                assertEquals(
                    SettingsViewState.Ready(
                        SHOWN.copy(showShareAndRate = false, showWidgetRow = false)
                    ),
                    state.await()
                )
            }
        }

    @Test
    fun `When an attack starts, then ends, while Settings shows then the section follows`() =
        runTest {
            val states = async(start = UNDISPATCHED) { classUnderTest.viewState.take(2).toList() }

            getSettingsUseCase.givenSuccessfulExecution(SETTINGS.copy(attackInProgress = true))
            classUnderTest.onAttackChanged()
            getSettingsUseCase.givenSuccessfulExecution(SETTINGS)
            classUnderTest.onAttackChanged()

            val shown = states.await().map { (it as SettingsViewState.Ready).settings }
            assertEquals(listOf(false, true), shown.map { it.showShareAndRate })
            // The widget row leaves and comes back with them (EC-WID-21).
            assertEquals(listOf(false, true), shown.map { it.showWidgetRow })
        }

    @OptIn(ExperimentalCoroutinesApi::class)
    @Test
    fun `Given an older read answers after a newer one then only the newer one shows`() = runTest {
        // A read made before the attack started must not bring the section back (#116, trap "latest read wins").
        val answers = mutableListOf<(SettingsDomainModel) -> Unit>()
        willAnswer { answers += it.getArgument<(SettingsDomainModel) -> Unit>(1) }
            .given(useCaseExecutor)
            .execute(useCase = eq(getSettingsUseCase), onResult = any(), onException = any())
        val states = mutableListOf<SettingsViewState>()
        val collector = launch(start = UNDISPATCHED) { classUnderTest.viewState.toList(states) }

        classUnderTest.onResume()
        classUnderTest.onAttackChanged()
        answers[1](SETTINGS.copy(attackInProgress = true))
        answers[0](SETTINGS)
        runCurrent()
        collector.cancel()

        assertEquals(
            listOf(
                SettingsViewState.Ready(SHOWN.copy(showShareAndRate = false, showWidgetRow = false))
            ),
            states
        )
    }

    @Test
    fun `Given the launcher cannot pin a widget then only the widget row is hidden`() = runTest {
        getSettingsUseCase.givenSuccessfulExecution(SETTINGS.copy(widgetPinSupported = false))
        val state = async(start = UNDISPATCHED) { classUnderTest.viewState.first() }

        classUnderTest.onEnter()

        assertEquals(SettingsViewState.Ready(SHOWN.copy(showWidgetRow = false)), state.await())
    }

    /** No message and nothing written (BRD D316 (7)); one opening per tap is the screen's guard (EC-SHR-05). */
    @Test
    fun `When the widget row is chosen then the launcher's dialog is asked for, once`() = runTest {
        classUnderTest.onHomeScreenWidgetAction()

        verify(useCaseExecutor).execute(
            useCase = eq(requestWidgetPinUseCase),
            onResult = any(),
            onException = any()
        )
        verifyNoInteractions(setPeriodTrackingUseCase, setThemeUseCase, setAppLanguageUseCase)
    }
}
