package com.migrely.app.report.ui.model

import android.os.Parcelable
import kotlinx.parcelize.Parcelize

/** The chosen period, kept across a rotation and process death. */
sealed interface ReportPeriodUiModel : Parcelable {
    @Parcelize
    data class LastMonths(val months: Int) : ReportPeriodUiModel

    @Parcelize
    data class Range(val fromEpochDay: Long, val toEpochDay: Long) : ReportPeriodUiModel

    /** From the last doctor visit's day to today (BRD EC-REP-04). */
    @Parcelize
    data class SinceLastVisit(val fromEpochDay: Long) : ReportPeriodUiModel

    /** Nothing chosen yet: the options say which period that is. */
    @Parcelize
    data object Default : ReportPeriodUiModel
}

/**
 * [period] is the one the dates are for; [lastVisitEpochDay] is set when "Since last visit" is offered; [creditShown] is
 * the stored credit switch (BRD REP-F5, D186). [language] is the PDF's and [appLanguage] the app's (D309 (1)).
 */
@Parcelize
data class ReportOptionsUiModel(
    val fromEpochDay: Long,
    val toEpochDay: Long,
    val anythingLogged: Boolean,
    val period: ReportPeriodUiModel = ReportPeriodUiModel.Default,
    val lastVisitEpochDay: Long? = null,
    val creditShown: Boolean = true,
    val language: ReportLanguageUiModel = ReportLanguageUiModel.English,
    val appLanguage: ReportLanguageUiModel = ReportLanguageUiModel.English
) : Parcelable

/** The languages a PDF can be made in, in the order of their own names, as the dialog lists them (BRD D309 (1)). */
enum class ReportLanguageUiModel {
    German,
    English,
    Spanish,
    French,
    Uzbek,
    Portuguese
}

/** The PDF language shown and the app's, kept while a report is made and across a rotation. */
@Parcelize
data class ReportLanguageChoiceUiModel(
    val language: ReportLanguageUiModel,
    val appLanguage: ReportLanguageUiModel
) : Parcelable {
    /** A line then says that what the person typed stays as written (ux 170-language section 2). */
    val differsFromApp: Boolean get() = language != appLanguage
}

sealed interface ReportViewStateUiModel {
    data object Loading : ReportViewStateUiModel

    data class Ready(val options: ReportOptionsUiModel) : ReportViewStateUiModel

    data object Working : ReportViewStateUiModel

    /** [creditShown] is the stored credit switch, which still shows (BRD EC-REP-12), as the PDF language does. */
    data class Unavailable(
        val creditShown: Boolean,
        val language: ReportLanguageUiModel,
        val appLanguage: ReportLanguageUiModel
    ) : ReportViewStateUiModel
}

sealed interface ReportEventUiModel {
    data class Share(val uri: String) : ReportEventUiModel

    data class Message(val message: ReportMessageUiModel) : ReportEventUiModel
}

enum class ReportMessageUiModel {
    NothingLogged,
    StorageFull,
    SomethingWentWrong,
    NoAppToShare,
    NotSaved
}
