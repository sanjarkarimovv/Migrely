package com.migrely.app.report.data.repository

import com.migrely.app.datasource.backup.datasource.BackupDataSource
import com.migrely.app.datasource.backup.model.BackupRecordsDataModel
import com.migrely.app.datasource.clock.datasource.ClockDataSource
import com.migrely.app.datasource.exception.DatabaseDataException
import com.migrely.app.datasource.exception.FileDataException
import com.migrely.app.datasource.exception.StorageFullDataException
import com.migrely.app.datasource.preferences.datasource.PreferencesDataSource
import com.migrely.app.datasource.preferences.datasource.UnsavedMarksDataSource
import com.migrely.app.datasource.preferences.model.PaywallTriggerDataModel
import com.migrely.app.datasource.report.datasource.ReportDocumentDataSource
import com.migrely.app.datasource.report.model.ReportDocumentDataModel
import com.migrely.app.datasource.report.model.ReportPaperDataModel
import com.migrely.app.report.data.mapper.ReportDateTimeFormatter
import com.migrely.app.report.data.mapper.ReportDocumentMapper
import com.migrely.app.report.data.mapper.ReportLanguageDataMapper
import com.migrely.app.report.data.mapper.ReportRecordsDomainMapper
import com.migrely.app.report.data.strings.EnglishReportStrings
import com.migrely.app.report.domain.model.ReportCreditWriteResultDomainModel
import com.migrely.app.report.domain.model.ReportDatesDomainModel
import com.migrely.app.report.domain.model.ReportDomainModel
import com.migrely.app.report.domain.model.ReportLanguageChoiceDomainModel
import com.migrely.app.report.domain.model.ReportLanguageDomainModel
import com.migrely.app.report.domain.model.ReportLanguageWriteResultDomainModel
import com.migrely.app.report.domain.model.ReportRecordsDomainModel
import com.migrely.app.report.domain.model.ReportRecordsResultDomainModel
import com.migrely.app.report.domain.model.ReportSummaryDomainModel
import com.migrely.app.report.domain.model.ReportWriteResultDomainModel
import java.time.Instant
import java.time.LocalDate
import java.time.ZoneId
import java.util.Locale
import org.junit.Assert.assertEquals
import org.junit.Test
import org.mockito.kotlin.any
import org.mockito.kotlin.argumentCaptor
import org.mockito.kotlin.doReturn
import org.mockito.kotlin.doThrow
import org.mockito.kotlin.given
import org.mockito.kotlin.mock
import org.mockito.kotlin.times
import org.mockito.kotlin.verify
import org.mockito.kotlin.whenever

private val NOW = Instant.parse("2026-10-25T07:00:00Z")
private val REPORT = ReportDomainModel(
    ReportDatesDomainModel(LocalDate.of(2026, 10, 1), LocalDate.of(2026, 10, 25)),
    LocalDate.of(2026, 10, 25),
    ReportSummaryDomainModel(25, 0, 0.0, 0, 0, 0.0, emptyList(), 0, null, false),
    emptyList(),
    emptyList(),
    emptyList(),
    emptyList(),
    emptyList(),
    includeCredit = true,
    language = ReportLanguageDomainModel.German
)

/** Only the PDF language: the report keeps no other unsaved mark. */
private class UnsavedReportLanguage : UnsavedMarksDataSource {
    private var reportLanguage: String? = null

    override fun reportLanguage() = reportLanguage

    override fun keepReportLanguage(tag: String?) {
        reportLanguage = tag
    }

    override fun paywallShown() = emptySet<PaywallTriggerDataModel>()

    override fun lastPaywallShownMillis(): Long? = null

    override fun keepPaywallShown(trigger: PaywallTriggerDataModel, atMillis: Long) = Unit

    override fun reviewRequestsMillis() = emptyList<Long>()

    override fun keepReviewRequested(atMillis: Long) = Unit

    override fun lastSafetyCardShownMillis(): Long? = null

    override fun keepSafetyCardShown(atMillis: Long) = Unit

    override fun clear() {
        reportLanguage = null
    }
}

class ReportRepositoryTest {
    private val backupDataSource: BackupDataSource = mock()
    private val reportDocumentDataSource: ReportDocumentDataSource = mock()
    private val clockDataSource: ClockDataSource = mock {
        on { now() } doReturn NOW
        on { zone() } doReturn ZoneId.of("Asia/Tashkent")
    }
    private val preferencesDataSource: PreferencesDataSource = mock()
    private val unsavedMarksDataSource = UnsavedReportLanguage()
    private val asked = mutableListOf<String>()
    private var locale: Locale = Locale.UK
    private var appLanguage = "es"
    private val classUnderTest = ReportRepository(
        backupDataSource,
        reportDocumentDataSource,
        clockDataSource,
        preferencesDataSource,
        unsavedMarksDataSource,
        ReportRecordsDomainMapper(),
        ReportDocumentMapper(
            ReportDateTimeFormatter(
                is24HourFormat = { true },
                bestDateTimePattern = { _, skeleton ->
                    if (skeleton == "Hm") "HH:mm" else "d MMM y"
                },
                dateInterval = { from, to, _ -> "$from/$to" }
            )
        ),
        ReportLanguageDataMapper(),
        { tag -> EnglishReportStrings().also { asked += tag } },
        { appLanguage }
    ) { locale }

    @Test
    fun `When reading the records then the diary's, or failed`() {
        given(backupDataSource.records()).willReturn(
            BackupRecordsDataModel(emptyList(), emptyList(), emptyList(), emptyList(), emptyList())
        )
        assertEquals(
            ReportRecordsResultDomainModel.Loaded(
                ReportRecordsDomainModel(emptyList(), emptyList(), emptySet())
            ),
            classUnderTest.reportRecords()
        )

        given(backupDataSource.records()).willThrow(DatabaseDataException())
        assertEquals(ReportRecordsResultDomainModel.Failed, classUnderTest.reportRecords())
    }

    @Test
    fun `When writing then A4, or Letter in the US and Canada`() {
        given(reportDocumentDataSource.write(any())).willReturn("content://r")
        val documents = argumentCaptor<ReportDocumentDataModel>()

        assertEquals(
            ReportWriteResultDomainModel.Written("content://r"),
            classUnderTest.writeReport(REPORT)
        )
        locale = Locale.US
        classUnderTest.writeReport(REPORT)
        locale = Locale.CANADA_FRENCH
        classUnderTest.writeReport(REPORT)

        verify(reportDocumentDataSource, times(3)).write(documents.capture())
        assertEquals(
            listOf(
                ReportPaperDataModel.A4,
                ReportPaperDataModel.Letter,
                ReportPaperDataModel.Letter
            ),
            documents.allValues.map { it.paper }
        )
    }

    @Test
    fun `Given the write fails then storage full or failed, and a failed clean-up is quiet`() {
        whenever(reportDocumentDataSource.write(any())).doThrow(StorageFullDataException())
        assertEquals(ReportWriteResultDomainModel.StorageFull, classUnderTest.writeReport(REPORT))

        whenever(reportDocumentDataSource.write(any())).doThrow(FileDataException())
        assertEquals(ReportWriteResultDomainModel.Failed, classUnderTest.writeReport(REPORT))

        whenever(reportDocumentDataSource.cleanUp(NOW)).doThrow(FileDataException())
        classUnderTest.cleanUpReports()
        verify(reportDocumentDataSource).cleanUp(NOW)
    }

    @Test
    fun `When reading the credit switch then the stored choice`() {
        given(preferencesDataSource.reportCreditShown()).willReturn(false)

        assertEquals(false, classUnderTest.reportCreditShown())
    }

    @Test
    fun `When the credit switch changes then it is kept, or failed as a value`() {
        assertEquals(
            ReportCreditWriteResultDomainModel.Saved,
            classUnderTest.setReportCreditShown(false)
        )
        verify(preferencesDataSource).setReportCreditShown(false)

        given(preferencesDataSource.setReportCreditShown(true))
            .willThrow(FileDataException("Preferences not saved"))
        assertEquals(
            ReportCreditWriteResultDomainModel.Failed,
            classUnderTest.setReportCreditShown(true)
        )
    }

    @Test
    fun `When writing then the words are asked for in the report's language`() {
        given(reportDocumentDataSource.write(any())).willReturn("content://r")

        classUnderTest.writeReport(REPORT)

        assertEquals(listOf("de"), asked)
    }

    @Test
    fun `Given no PDF language picked then the app's, and a stored pick wins (D309 (1))`() {
        assertEquals(
            ReportLanguageChoiceDomainModel(null, ReportLanguageDomainModel.Spanish),
            classUnderTest.reportLanguage()
        )

        given(preferencesDataSource.reportLanguage()).willReturn("fr")
        assertEquals(
            ReportLanguageChoiceDomainModel(
                ReportLanguageDomainModel.French,
                ReportLanguageDomainModel.Spanish
            ),
            classUnderTest.reportLanguage()
        )
    }

    @Test
    fun `Given an app language or a stored tag Migrely does not know then English, and no pick`() {
        appLanguage = "ru"
        given(preferencesDataSource.reportLanguage()).willReturn("it")

        assertEquals(
            ReportLanguageChoiceDomainModel(null, ReportLanguageDomainModel.English),
            classUnderTest.reportLanguage()
        )
    }

    @Test
    fun `Given a PDF language not saved then failed, and it counts for this process (EC-REP-23)`() {
        given(preferencesDataSource.setReportLanguage("de"))
            .willThrow(FileDataException("Preferences not saved"))

        assertEquals(
            ReportLanguageWriteResultDomainModel.Failed,
            classUnderTest.setReportLanguage(ReportLanguageDomainModel.German)
        )
        assertEquals(ReportLanguageDomainModel.German, classUnderTest.reportLanguage().picked)

        assertEquals(
            ReportLanguageWriteResultDomainModel.Saved,
            classUnderTest.setReportLanguage(ReportLanguageDomainModel.French)
        )
        given(preferencesDataSource.reportLanguage()).willReturn("fr")
        verify(preferencesDataSource).setReportLanguage("fr")
        assertEquals(ReportLanguageDomainModel.French, classUnderTest.reportLanguage().picked)
    }
}
