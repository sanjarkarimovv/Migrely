package com.migrely.app.report.ui.mapper

import com.migrely.app.architecture.ui.notification.mapper.NotificationUiMapper
import com.migrely.app.architecture.ui.notification.model.UiNotification
import com.migrely.app.report.presentation.model.ReportLanguagePresentationModel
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
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.SharedFlow
import kotlinx.coroutines.flow.asSharedFlow

class ReportViewStateUiMapper {
    fun toUi(viewState: ReportViewState): ReportViewStateUiModel = when (viewState) {
        ReportViewState.Loading -> ReportViewStateUiModel.Loading
        is ReportViewState.Ready -> ReportViewStateUiModel.Ready(
            ReportOptionsUiModel(
                viewState.options.from.toEpochDay(),
                viewState.options.to.toEpochDay(),
                viewState.options.anythingLogged,
                toUi(viewState.options.period),
                viewState.options.lastVisit?.toEpochDay(),
                viewState.options.creditShown,
                toUi(viewState.options.language),
                toUi(viewState.options.appLanguage)
            )
        )
        ReportViewState.Working -> ReportViewStateUiModel.Working
        is ReportViewState.Unavailable -> ReportViewStateUiModel.Unavailable(
            viewState.creditShown,
            toUi(viewState.language),
            toUi(viewState.appLanguage)
        )
    }

    private fun toUi(language: ReportLanguagePresentationModel) = when (language) {
        ReportLanguagePresentationModel.English -> ReportLanguageUiModel.English
        ReportLanguagePresentationModel.German -> ReportLanguageUiModel.German
        ReportLanguagePresentationModel.Spanish -> ReportLanguageUiModel.Spanish
        ReportLanguagePresentationModel.Portuguese -> ReportLanguageUiModel.Portuguese
        ReportLanguagePresentationModel.French -> ReportLanguageUiModel.French
        ReportLanguagePresentationModel.Uzbek -> ReportLanguageUiModel.Uzbek
    }

    private fun toUi(period: ReportPeriodPresentationModel): ReportPeriodUiModel = when (period) {
        is ReportPeriodPresentationModel.LastMonths -> ReportPeriodUiModel.LastMonths(period.months)
        is ReportPeriodPresentationModel.Range ->
            ReportPeriodUiModel.Range(period.from.toEpochDay(), period.to.toEpochDay())
        is ReportPeriodPresentationModel.SinceLastVisit ->
            ReportPeriodUiModel.SinceLastVisit(period.from.toEpochDay())
        ReportPeriodPresentationModel.Default -> ReportPeriodUiModel.Default
    }
}

class ReportPeriodPresentationMapper {
    fun toPresentation(period: ReportPeriodUiModel): ReportPeriodPresentationModel = when (period) {
        is ReportPeriodUiModel.LastMonths -> ReportPeriodPresentationModel.LastMonths(period.months)
        is ReportPeriodUiModel.Range -> ReportPeriodPresentationModel.Range(
            LocalDate.ofEpochDay(period.fromEpochDay),
            LocalDate.ofEpochDay(period.toEpochDay)
        )
        is ReportPeriodUiModel.SinceLastVisit ->
            ReportPeriodPresentationModel.SinceLastVisit(LocalDate.ofEpochDay(period.fromEpochDay))
        ReportPeriodUiModel.Default -> ReportPeriodPresentationModel.Default
    }
}

class ReportLanguagePresentationMapper {
    fun toPresentation(language: ReportLanguageUiModel) = when (language) {
        ReportLanguageUiModel.English -> ReportLanguagePresentationModel.English
        ReportLanguageUiModel.German -> ReportLanguagePresentationModel.German
        ReportLanguageUiModel.Spanish -> ReportLanguagePresentationModel.Spanish
        ReportLanguageUiModel.Portuguese -> ReportLanguagePresentationModel.Portuguese
        ReportLanguageUiModel.French -> ReportLanguagePresentationModel.French
        ReportLanguageUiModel.Uzbek -> ReportLanguagePresentationModel.Uzbek
    }
}

class ReportEventPresenter {
    private val _events = MutableSharedFlow<ReportEventUiModel>(extraBufferCapacity = EVENT_BUFFER)
    val events: SharedFlow<ReportEventUiModel> = _events.asSharedFlow()

    fun show(event: ReportEventUiModel) {
        _events.tryEmit(event)
    }

    private companion object {
        const val EVENT_BUFFER = 8
    }
}

class ReportNotificationUiMapper(private val presenter: ReportEventPresenter) :
    NotificationUiMapper<ReportPresentationNotification> {
    override fun toUi(notification: ReportPresentationNotification): UiNotification {
        val event = when (notification) {
            is ReportPresentationNotification.Share -> ReportEventUiModel.Share(notification.uri)
            ReportPresentationNotification.NothingLogged ->
                ReportEventUiModel.Message(ReportMessageUiModel.NothingLogged)
            ReportPresentationNotification.StorageFull ->
                ReportEventUiModel.Message(ReportMessageUiModel.StorageFull)
            ReportPresentationNotification.SomethingWentWrong ->
                ReportEventUiModel.Message(ReportMessageUiModel.SomethingWentWrong)
            ReportPresentationNotification.NotSaved ->
                ReportEventUiModel.Message(ReportMessageUiModel.NotSaved)
        }
        return UiNotification { presenter.show(event) }
    }
}
