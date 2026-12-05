package com.migrely.app.report.domain.repository

import com.migrely.app.report.domain.model.ReportLanguageDomainModel
import com.migrely.app.report.domain.model.ReportLanguageWriteResultDomainModel

interface SetReportLanguageRepository {
    fun setReportLanguage(language: ReportLanguageDomainModel): ReportLanguageWriteResultDomainModel
}
