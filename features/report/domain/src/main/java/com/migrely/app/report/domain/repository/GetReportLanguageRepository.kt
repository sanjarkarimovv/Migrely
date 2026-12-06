package com.migrely.app.report.domain.repository

import com.migrely.app.report.domain.model.ReportLanguageChoiceDomainModel

/** The PDF language picked, if any, and the app's language (BRD D309 (1)). */
interface GetReportLanguageRepository {
    fun reportLanguage(): ReportLanguageChoiceDomainModel
}
