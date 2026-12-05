package com.migrely.app.report.ui.mapper

import com.migrely.app.report.presentation.model.ReportLanguagePresentationModel
import com.migrely.app.report.presentation.model.ReportOptionsPresentationModel
import com.migrely.app.report.presentation.model.ReportPeriodPresentationModel
import com.migrely.app.report.presentation.model.ReportPresentationNotification
import com.migrely.app.report.presentation.model.ReportViewState
import com.migrely.app.report.ui.model.ReportEventUiModel
import com.migrely.app.report.ui.model.ReportLanguageUiModel
import com.migrely.app.report.ui.model.ReportMessageUiModel
import com.migrely.app.report.ui.model.ReportOptionsUiModel
import com.migrely.app.report.ui.model.ReportPeriodUiModel
import com.migrely.app.report.ui.model.ReportViewStateUiModel
import java.time.LocalDate
import kotlinx.coroutines.CoroutineStart.UNDISPATCHED
import kotlinx.coroutines.async
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Test

class ReportUiMappersTest {
    @Test
    fun `When mapping the state then the dates as epoch days`() {
        assertEquals(
            ReportViewStateUiModel.Ready(
                ReportOptionsUiModel(
                    20_660,
                    20_751,
                    anythingLogged = true,
                    period = ReportPeriodUiModel.SinceLastVisit(20_660),
                    lastVisitEpochDay = 20_660,
                    creditShown = false,
                    language = ReportLanguageUiModel.French,
                    appLanguage = ReportLanguageUiModel.Spanish
                )
            ),
            ReportViewStateUiMapper().toUi(
                ReportViewState.Ready(
                    ReportOptionsPresentationModel(
                        LocalDate.ofEpochDay(20_660),
                        LocalDate.ofEpochDay(20_751),
                        true,
                        ReportPeriodPresentationModel.SinceLastVisit(LocalDate.ofEpochDay(20_660)),
                        LocalDate.ofEpochDay(20_660),
                        creditShown = false,
                        language = ReportLanguagePresentationModel.French,
                        appLanguage = ReportLanguagePresentationModel.Spanish
                    )
                )
            )
        )
        assertEquals(
            ReportViewStateUiModel.Working,
            ReportViewStateUiMapper().toUi(ReportViewState.Working)
        )
    }

    @Test
    fun `When mapping the PDF language then the same language, and unavailable keeps it`() {
        ReportLanguageUiModel.entries.forEach { language ->
            val presentation = ReportLanguagePresentationMapper().toPresentation(language)
            assertEquals(
                ReportViewStateUiModel.Unavailable(false, language, ReportLanguageUiModel.English),
                ReportViewStateUiMapper().toUi(
                    ReportViewState.Unavailable(
                        false,
                        presentation,
                        ReportLanguagePresentationModel.English
                    )
                )
            )
        }
    }

    @Test
    fun `When mapping the period then months, or the range's dates`() {
        assertEquals(
            ReportPeriodPresentationModel.LastMonths(6),
            ReportPeriodPresentationMapper().toPresentation(ReportPeriodUiModel.LastMonths(6))
        )
        assertEquals(
            ReportPeriodPresentationModel.Range(LocalDate.ofEpochDay(1), LocalDate.ofEpochDay(2)),
            ReportPeriodPresentationMapper().toPresentation(ReportPeriodUiModel.Range(1, 2))
        )
        assertEquals(
            ReportPeriodPresentationModel.SinceLastVisit(LocalDate.ofEpochDay(3)),
            ReportPeriodPresentationMapper().toPresentation(ReportPeriodUiModel.SinceLastVisit(3))
        )
        assertEquals(
            ReportPeriodPresentationModel.Default,
            ReportPeriodPresentationMapper().toPresentation(ReportPeriodUiModel.Default)
        )
    }

    @Test
    fun `When a notification is presented then share or a message`() = runTest {
        val presenter = ReportEventPresenter()
        val classUnderTest = ReportNotificationUiMapper(presenter)
        mapOf(
            ReportPresentationNotification.Share("content://r") to
                ReportEventUiModel.Share("content://r"),
            ReportPresentationNotification.StorageFull to
                ReportEventUiModel.Message(ReportMessageUiModel.StorageFull),
            ReportPresentationNotification.NothingLogged to
                ReportEventUiModel.Message(ReportMessageUiModel.NothingLogged),
            ReportPresentationNotification.SomethingWentWrong to
                ReportEventUiModel.Message(ReportMessageUiModel.SomethingWentWrong),
            ReportPresentationNotification.NotSaved to
                ReportEventUiModel.Message(ReportMessageUiModel.NotSaved)
        ).forEach { (notification, expected) ->
            val shown = async(start = UNDISPATCHED) { presenter.events.first() }
            classUnderTest.toUi(notification).present()
            assertEquals(expected, shown.await())
        }
    }
}
