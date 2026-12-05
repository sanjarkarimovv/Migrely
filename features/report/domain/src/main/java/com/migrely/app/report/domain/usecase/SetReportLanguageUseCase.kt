package com.migrely.app.report.domain.usecase

import com.migrely.app.architecture.domain.usecase.BackgroundExecutingUseCase
import com.migrely.app.coroutine.CoroutineContextProvider
import com.migrely.app.report.domain.model.ReportLanguageDomainModel
import com.migrely.app.report.domain.model.ReportLanguageWriteResultDomainModel
import com.migrely.app.report.domain.repository.SetReportLanguageRepository

/**
 * Keeps the PDF language picked on the report screen; it then stays when the app's language changes (BRD D309 (1),
 * EC-REP-15). A report already shared does not change.
 */
class SetReportLanguageUseCase(
    private val setReportLanguageRepository: SetReportLanguageRepository,
    coroutineContextProvider: CoroutineContextProvider
) : BackgroundExecutingUseCase<ReportLanguageDomainModel, ReportLanguageWriteResultDomainModel>(
    coroutineContextProvider
) {
    override fun executeInBackground(
        request: ReportLanguageDomainModel
    ): ReportLanguageWriteResultDomainModel = setReportLanguageRepository.setReportLanguage(request)
}
