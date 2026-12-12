package com.migrely.app.di

import android.content.Context
import android.icu.text.DateIntervalFormat
import android.icu.util.DateInterval
import android.icu.util.TimeZone
import android.text.format.DateFormat
import androidx.core.content.FileProvider
import com.migrely.app.architecture.domain.UseCaseExecutor
import com.migrely.app.coroutine.CoroutineContextProvider
import com.migrely.app.datasource.backup.datasource.BackupDataSource
import com.migrely.app.datasource.clock.datasource.ClockDataSource
import com.migrely.app.datasource.preferences.datasource.PreferencesDataSource
import com.migrely.app.datasource.preferences.datasource.UnsavedMarksDataSource
import com.migrely.app.datasource.report.datasource.ReportDocumentDataSource
import com.migrely.app.datasource.report.datasource.ReportDocumentDataSourceImpl
import com.migrely.app.designsystem.format.UzbekLetters
import com.migrely.app.locale.FormattingLocales
import com.migrely.app.locale.ResourceReportStringsFactory
import com.migrely.app.locale.SystemLocale
import com.migrely.app.navigation.mapper.ReportNavigationEventDestinationMapper
import com.migrely.app.report.data.mapper.ReportDateTimeFormatter
import com.migrely.app.report.data.mapper.ReportDocumentMapper
import com.migrely.app.report.data.mapper.ReportLanguageDataMapper
import com.migrely.app.report.data.mapper.ReportRecordsDomainMapper
import com.migrely.app.report.data.repository.ReportRepository
import com.migrely.app.report.domain.usecase.CleanUpReportsUseCase
import com.migrely.app.report.domain.usecase.CreateReportUseCase
import com.migrely.app.report.domain.usecase.GetReportOptionsUseCase
import com.migrely.app.report.domain.usecase.SetReportCreditUseCase
import com.migrely.app.report.domain.usecase.SetReportLanguageUseCase
import com.migrely.app.report.presentation.mapper.ReportLanguageDomainMapper
import com.migrely.app.report.presentation.mapper.ReportOptionsPresentationMapper
import com.migrely.app.report.presentation.mapper.ReportPeriodDomainMapper
import com.migrely.app.report.presentation.viewmodel.ReportViewModel
import com.migrely.app.report.ui.di.ReportDependencies
import com.migrely.app.report.ui.mapper.ReportEventPresenter
import com.migrely.app.report.ui.mapper.ReportLanguagePresentationMapper
import com.migrely.app.report.ui.mapper.ReportMessageBehaviourUiMapper
import com.migrely.app.report.ui.mapper.ReportNotificationUiMapper
import com.migrely.app.report.ui.mapper.ReportPeriodPresentationMapper
import com.migrely.app.report.ui.mapper.ReportViewStateUiMapper
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.android.qualifiers.ApplicationContext
import dagger.hilt.components.SingletonComponent
import java.time.LocalDate
import java.time.ZoneOffset
import java.util.Locale
import javax.inject.Singleton

/** The doctor report (change add-doctor-report, BRD D81–D85). One repository serves every repository interface. */
@Module
@InstallIn(SingletonComponent::class)
internal object ReportModule {
    @Provides
    fun providesReportDocumentDataSource(
        @ApplicationContext context: Context
    ): ReportDocumentDataSource = ReportDocumentDataSourceImpl(context.cacheDir) { file ->
        FileProvider.getUriForFile(context, "${context.packageName}.reports", file).toString()
    }

    /**
     * The report follows the phone as History does, reading its settings when a report is made (EC-TIM-05), in the
     * report's language with the phone's region (D309 (2)).
     */
    @Suppress("LongParameterList")
    @Provides
    fun providesReportRepository(
        @ApplicationContext context: Context,
        formattingLocales: FormattingLocales,
        systemLocale: SystemLocale,
        backupDataSource: BackupDataSource,
        reportDocumentDataSource: ReportDocumentDataSource,
        clockDataSource: ClockDataSource,
        preferencesDataSource: PreferencesDataSource,
        unsavedMarksDataSource: UnsavedMarksDataSource
    ) = ReportRepository(
        backupDataSource,
        reportDocumentDataSource,
        clockDataSource,
        preferencesDataSource,
        unsavedMarksDataSource,
        ReportRecordsDomainMapper(),
        ReportDocumentMapper(reportDateTimeFormatter { DateFormat.is24HourFormat(context) }),
        ReportLanguageDataMapper(),
        ResourceReportStringsFactory(
            context,
            appLocale = { formattingLocales.of(context) },
            phoneLocale = systemLocale::current
        ),
        appLanguage = { formattingLocales.of(context).language }
    )

    @Provides
    fun providesCleanUpReportsUseCase(
        repository: ReportRepository,
        coroutines: CoroutineContextProvider
    ) = CleanUpReportsUseCase(repository, coroutines)

    /** One for the app, so a report being made survives a rotation (ARCHITECTURE section 13). */
    @Provides
    @Singleton
    fun providesReportViewModel(
        repository: ReportRepository,
        coroutines: CoroutineContextProvider,
        useCaseExecutor: UseCaseExecutor
    ) = ReportViewModel(
        GetReportOptionsUseCase(repository, repository, repository, repository, coroutines),
        CreateReportUseCase(repository, repository, repository, repository, coroutines),
        SetReportCreditUseCase(repository, coroutines),
        SetReportLanguageUseCase(repository, coroutines),
        ReportPeriodDomainMapper(),
        ReportLanguageDomainMapper(),
        ReportOptionsPresentationMapper(),
        useCaseExecutor
    )

    @Provides
    @Singleton
    fun providesReportDependencies(reportViewModel: ReportViewModel): ReportDependencies {
        val presenter = ReportEventPresenter()
        return ReportDependencies(
            reportViewModel = reportViewModel,
            reportViewStateUiMapper = ReportViewStateUiMapper(),
            reportPeriodPresentationMapper = ReportPeriodPresentationMapper(),
            reportEventPresenter = presenter,
            reportMessageBehaviourUiMapper = ReportMessageBehaviourUiMapper(),
            reportLanguagePresentationMapper = ReportLanguagePresentationMapper(),
            navigationMapper = ReportNavigationEventDestinationMapper(),
            notificationMapper = ReportNotificationUiMapper(presenter)
        )
    }
}

/**
 * The PDF's dates as the app makes them: Android's patterns for the report's locale, then the language's own letters
 * (BRD D312 (4)). Only Android's text passes the converter, never a typed name or note (EC-L10N-92, EC-L10N-99).
 */
internal fun reportDateTimeFormatter(is24HourFormat: () -> Boolean) = ReportDateTimeFormatter(
    is24HourFormat = is24HourFormat,
    letters = UzbekLetters::of,
    weekdayInitial = UzbekLetters::initial,
    bestDateTimePattern = { locale, skeleton ->
        DateFormat.getBestDateTimePattern(locale, skeleton)
    },
    dateInterval = ::monthDaysInterval
)

private const val MONTH_DAYS_SKELETON = "yMMMMd"

/**
 * ICU's interval of two dates of one month, month in full ("12 – 30 September 2026", one date when they are the same;
 * BRD D315 (3), ux M2). Both dates are taken at midnight in UTC and written in UTC, so no phone zone moves them.
 */
private fun monthDaysInterval(from: LocalDate, to: LocalDate, locale: Locale): String {
    val format = DateIntervalFormat.getInstance(MONTH_DAYS_SKELETON, locale).apply {
        timeZone = TimeZone.GMT_ZONE
    }
    return format.format(DateInterval(epochMillisOf(from), epochMillisOf(to)))
}

private fun epochMillisOf(date: LocalDate): Long =
    date.atStartOfDay(ZoneOffset.UTC).toInstant().toEpochMilli()
