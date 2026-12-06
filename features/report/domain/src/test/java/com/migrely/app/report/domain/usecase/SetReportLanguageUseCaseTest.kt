package com.migrely.app.report.domain.usecase

import com.migrely.app.coroutine.CoroutineContextProvider
import com.migrely.app.report.domain.model.ReportLanguageChoiceDomainModel
import com.migrely.app.report.domain.model.ReportLanguageDomainModel
import com.migrely.app.report.domain.model.ReportLanguageWriteResultDomainModel
import com.migrely.app.report.domain.repository.SetReportLanguageRepository
import org.junit.Assert.assertEquals
import org.junit.Test
import org.mockito.kotlin.doReturn
import org.mockito.kotlin.mock

class SetReportLanguageUseCaseTest {
    private val setReportLanguageRepository: SetReportLanguageRepository = mock {
        on { setReportLanguage(ReportLanguageDomainModel.German) } doReturn
            ReportLanguageWriteResultDomainModel.Saved
        on { setReportLanguage(ReportLanguageDomainModel.French) } doReturn
            ReportLanguageWriteResultDomainModel.Failed
    }
    private val classUnderTest =
        SetReportLanguageUseCase(setReportLanguageRepository, CoroutineContextProvider.Default)

    @Test
    fun `When a PDF language is picked then it is kept, and a failure comes back as a value`() {
        assertEquals(
            ReportLanguageWriteResultDomainModel.Saved,
            classUnderTest.executeInBackground(ReportLanguageDomainModel.German)
        )
        assertEquals(
            ReportLanguageWriteResultDomainModel.Failed,
            classUnderTest.executeInBackground(ReportLanguageDomainModel.French)
        )
    }

    @Test
    fun `Given no pick then the PDF follows the app's language, and a pick wins (EC-REP-15)`() {
        assertEquals(
            ReportLanguageDomainModel.Spanish,
            ReportLanguageChoiceDomainModel(null, ReportLanguageDomainModel.Spanish).language
        )
        assertEquals(
            ReportLanguageDomainModel.English,
            ReportLanguageChoiceDomainModel(
                ReportLanguageDomainModel.English,
                ReportLanguageDomainModel.Spanish
            ).language
        )
    }
}
