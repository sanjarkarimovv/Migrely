package com.migrely.app.report.presentation.mapper

import com.migrely.app.report.domain.model.ReportLanguageDomainModel
import com.migrely.app.report.presentation.model.ReportLanguagePresentationModel

class ReportLanguageDomainMapper {
    fun toDomain(language: ReportLanguagePresentationModel) = when (language) {
        ReportLanguagePresentationModel.English -> ReportLanguageDomainModel.English
        ReportLanguagePresentationModel.German -> ReportLanguageDomainModel.German
        ReportLanguagePresentationModel.Spanish -> ReportLanguageDomainModel.Spanish
        ReportLanguagePresentationModel.Portuguese -> ReportLanguageDomainModel.Portuguese
        ReportLanguagePresentationModel.French -> ReportLanguageDomainModel.French
        ReportLanguagePresentationModel.Uzbek -> ReportLanguageDomainModel.Uzbek
    }
}
