package com.migrely.app.report.data.repository

import com.migrely.app.datasource.backup.datasource.BackupDataSource
import com.migrely.app.datasource.clock.datasource.ClockDataSource
import com.migrely.app.datasource.exception.DataException
import com.migrely.app.datasource.exception.StorageFullDataException
import com.migrely.app.datasource.preferences.datasource.PreferencesDataSource
import com.migrely.app.datasource.preferences.datasource.UnsavedMarksDataSource
import com.migrely.app.datasource.report.datasource.ReportDocumentDataSource
import com.migrely.app.datasource.report.model.ReportPaperDataModel
import com.migrely.app.report.data.mapper.ReportDocumentMapper
import com.migrely.app.report.data.mapper.ReportLanguageDataMapper
import com.migrely.app.report.data.mapper.ReportRecordsDomainMapper
import com.migrely.app.report.data.strings.ReportStringsFactory
import com.migrely.app.report.domain.model.CurrentTimeDomainModel
import com.migrely.app.report.domain.model.ReportCreditWriteResultDomainModel
import com.migrely.app.report.domain.model.ReportDomainModel
import com.migrely.app.report.domain.model.ReportLanguageChoiceDomainModel
import com.migrely.app.report.domain.model.ReportLanguageDomainModel
import com.migrely.app.report.domain.model.ReportLanguageWriteResultDomainModel
import com.migrely.app.report.domain.model.ReportRecordsResultDomainModel
import com.migrely.app.report.domain.model.ReportWriteResultDomainModel
import com.migrely.app.report.domain.repository.CleanUpReportsRepository
import com.migrely.app.report.domain.repository.GetCurrentTimeRepository
import com.migrely.app.report.domain.repository.GetReportCreditRepository
import com.migrely.app.report.domain.repository.GetReportLanguageRepository
import com.migrely.app.report.domain.repository.GetReportRecordsRepository
import com.migrely.app.report.domain.repository.SetReportCreditRepository
import com.migrely.app.report.domain.repository.SetReportLanguageRepository
import com.migrely.app.report.domain.repository.WriteReportRepository
import java.util.Locale

/** Countries that print on Letter paper rather than A4 (BRD D82). */
private val LETTER_COUNTRIES = setOf("US", "CA")

/**
 * The doctor report (BRD REP-F1–F5, D81–D86, D309): records from the diary, the file in the app's cache, the credit
 * switch and the PDF language in the preferences, a PDF language that could not be saved for this process (EC-REP-23),
 * and the PDF's words from [reportStringsFactory] in its language. [appLanguage] is the app's language tag, which the
 * PDF follows until a pick.
 */
@Suppress("LongParameterList")
class ReportRepository(
    private val backupDataSource: BackupDataSource,
    private val reportDocumentDataSource: ReportDocumentDataSource,
    private val clockDataSource: ClockDataSource,
    private val preferencesDataSource: PreferencesDataSource,
    private val unsavedMarksDataSource: UnsavedMarksDataSource,
    private val reportRecordsDomainMapper: ReportRecordsDomainMapper,
    private val reportDocumentMapper: ReportDocumentMapper,
    private val reportLanguageDataMapper: ReportLanguageDataMapper,
    private val reportStringsFactory: ReportStringsFactory,
    private val appLanguage: () -> String,
    private val locale: () -> Locale = Locale::getDefault
) : GetCurrentTimeRepository,
    GetReportRecordsRepository,
    WriteReportRepository,
    CleanUpReportsRepository,
    GetReportCreditRepository,
    SetReportCreditRepository,
    GetReportLanguageRepository,
    SetReportLanguageRepository {
    override fun currentTime() =
        CurrentTimeDomainModel(clockDataSource.now(), clockDataSource.zone())

    override fun reportRecords(): ReportRecordsResultDomainModel = try {
        ReportRecordsResultDomainModel.Loaded(
            reportRecordsDomainMapper.toDomain(backupDataSource.records())
        )
    } catch (_: DataException) {
        ReportRecordsResultDomainModel.Failed
    }

    override fun writeReport(report: ReportDomainModel): ReportWriteResultDomainModel = try {
        val paper = if (locale().country in
            LETTER_COUNTRIES
        ) {
            ReportPaperDataModel.Letter
        } else {
            ReportPaperDataModel.A4
        }
        ReportWriteResultDomainModel.Written(
            reportDocumentDataSource.write(
                reportDocumentMapper.toData(
                    report,
                    paper,
                    clockDataSource.zone(),
                    reportStringsFactory.create(reportLanguageDataMapper.toData(report.language))
                )
            )
        )
    } catch (_: StorageFullDataException) {
        ReportWriteResultDomainModel.StorageFull
    } catch (_: DataException) {
        ReportWriteResultDomainModel.Failed
    }

    /** A clean-up that fails is tried again with the next report or the next start. */
    override fun cleanUpReports() {
        try {
            reportDocumentDataSource.cleanUp(clockDataSource.now())
        } catch (_: DataException) {
            // Nothing to report: the files are left for the next try.
        }
    }

    override fun reportCreditShown(): Boolean = preferencesDataSource.reportCreditShown()

    override fun setReportCreditShown(on: Boolean): ReportCreditWriteResultDomainModel = try {
        preferencesDataSource.setReportCreditShown(on)
        ReportCreditWriteResultDomainModel.Saved
    } catch (_: DataException) {
        ReportCreditWriteResultDomainModel.Failed
    }

    /** A pick that could not be saved counts until the process ends; then the stored one, then the app's (EC-REP-23). */
    override fun reportLanguage() = ReportLanguageChoiceDomainModel(
        picked = (unsavedMarksDataSource.reportLanguage() ?: preferencesDataSource.reportLanguage())
            ?.let(reportLanguageDataMapper::toDomain),
        app = reportLanguageDataMapper.toDomain(appLanguage()) ?: ReportLanguageDomainModel.English
    )

    override fun setReportLanguage(
        language: ReportLanguageDomainModel
    ): ReportLanguageWriteResultDomainModel {
        val tag = reportLanguageDataMapper.toData(language)
        return try {
            preferencesDataSource.setReportLanguage(tag)
            unsavedMarksDataSource.keepReportLanguage(null)
            ReportLanguageWriteResultDomainModel.Saved
        } catch (_: DataException) {
            unsavedMarksDataSource.keepReportLanguage(tag)
            ReportLanguageWriteResultDomainModel.Failed
        }
    }
}
