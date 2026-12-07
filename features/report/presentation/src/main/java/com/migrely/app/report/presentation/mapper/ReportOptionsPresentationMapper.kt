package com.migrely.app.report.presentation.mapper

import com.migrely.app.report.domain.model.ReportLanguageDomainModel
import com.migrely.app.report.domain.model.ReportOptionsDomainModel
import com.migrely.app.report.domain.model.ReportPeriodDomainModel
import com.migrely.app.report.presentation.model.ReportLanguagePresentationModel
import com.migrely.app.report.presentation.model.ReportOptionsPresentationModel
import com.migrely.app.report.presentation.model.ReportPeriodPresentationModel
import com.migrely.app.report.presentation.model.ReportViewState

class ReportOptionsPresentationMapper {
    fun toPresentation(options: ReportOptionsDomainModel): ReportViewState = when (options) {
        is ReportOptionsDomainModel.Ready -> ReportViewState.Ready(
            ReportOptionsPresentationModel(
                options.dates.from,
                options.dates.to,
                options.anythingLogged,
                toPresentation(options.period),
                options.lastVisit,
                options.creditShown,
                toPresentation(options.language.language),
                toPresentation(options.language.app)
            )
        )
        is ReportOptionsDomainModel.Failed -> ReportViewState.Unavailable(
            options.creditShown,
            toPresentation(options.language.language),
            toPresentation(options.language.app)
        )
    }

    private fun toPresentation(language: ReportLanguageDomainModel) = when (language) {
        ReportLanguageDomainModel.English -> ReportLanguagePresentationModel.English
        ReportLanguageDomainModel.German -> ReportLanguagePresentationModel.German
        ReportLanguageDomainModel.Spanish -> ReportLanguagePresentationModel.Spanish
        ReportLanguageDomainModel.Portuguese -> ReportLanguagePresentationModel.Portuguese
        ReportLanguageDomainModel.French -> ReportLanguagePresentationModel.French
        ReportLanguageDomainModel.Uzbek -> ReportLanguagePresentationModel.Uzbek
    }

    private fun toPresentation(period: ReportPeriodDomainModel): ReportPeriodPresentationModel =
        when (period) {
            is ReportPeriodDomainModel.LastMonths ->
                ReportPeriodPresentationModel.LastMonths(period.months)
            is ReportPeriodDomainModel.Range ->
                ReportPeriodPresentationModel.Range(period.from, period.to)
            is ReportPeriodDomainModel.SinceLastVisit ->
                ReportPeriodPresentationModel.SinceLastVisit(period.from)
            ReportPeriodDomainModel.Default -> ReportPeriodPresentationModel.Default
        }
}
