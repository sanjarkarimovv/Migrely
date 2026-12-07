package com.migrely.app.report.presentation.model

import com.migrely.app.architecture.presentation.notification.PresentationNotification
import java.time.LocalDate

sealed interface ReportPeriodPresentationModel {
    data class LastMonths(val months: Int) : ReportPeriodPresentationModel

    data class Range(val from: LocalDate, val to: LocalDate) : ReportPeriodPresentationModel

    data class SinceLastVisit(val from: LocalDate) : ReportPeriodPresentationModel

    /** Nothing chosen yet; the options say which period that is (BRD EC-REP-04). */
    data object Default : ReportPeriodPresentationModel
}

/**
 * [anythingLogged] is false when "Create report" must be off (BRD EC-REP-01). [period] is the one the dates are for,
 * never [ReportPeriodPresentationModel.Default], and [lastVisit] is set when "Since last visit" is offered (EC-REP-04).
 * [creditShown] is the stored credit switch (REP-F5, D186). [language] is the PDF's and [appLanguage] the app's; a line
 * under the PDF language says typed text stays as written when they differ (D309 (1)).
 */
data class ReportOptionsPresentationModel(
    val from: LocalDate,
    val to: LocalDate,
    val anythingLogged: Boolean,
    val period: ReportPeriodPresentationModel,
    val lastVisit: LocalDate?,
    val creditShown: Boolean,
    val language: ReportLanguagePresentationModel,
    val appLanguage: ReportLanguagePresentationModel
)

/** The languages a PDF can be made in (BRD D309 (1)). */
enum class ReportLanguagePresentationModel {
    English,
    German,
    Spanish,
    Portuguese,
    French,
    Uzbek
}

sealed interface ReportViewState {
    data object Loading : ReportViewState

    data class Ready(val options: ReportOptionsPresentationModel) : ReportViewState

    /** The report is being made (BRD EC-REP-02). */
    data object Working : ReportViewState

    /**
     * The options cannot be read; [creditShown] is the stored credit switch, which still shows (EC-REP-12), quoting
     * the line in the PDF [language], which can still be picked beside the [appLanguage].
     */
    data class Unavailable(
        val creditShown: Boolean,
        val language: ReportLanguagePresentationModel,
        val appLanguage: ReportLanguagePresentationModel
    ) : ReportViewState
}

sealed interface ReportPresentationNotification : PresentationNotification {
    /** The report is ready to share; [uri] is its content URI. */
    data class Share(val uri: String) : ReportPresentationNotification

    data object NothingLogged : ReportPresentationNotification

    data object StorageFull : ReportPresentationNotification

    data object SomethingWentWrong : ReportPresentationNotification

    /**
     * The credit switch could not be saved, and shows the stored choice again (BRD EC-REP-12); or the PDF language
     * could not, and is kept for this process (EC-REP-23).
     */
    data object NotSaved : ReportPresentationNotification
}
