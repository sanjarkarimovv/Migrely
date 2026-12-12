package com.migrely.app.report.domain.usecase

import com.migrely.app.coroutine.CoroutineContextProvider
import com.migrely.app.report.domain.model.CreateReportRequestDomainModel
import com.migrely.app.report.domain.model.CreateReportResultDomainModel
import com.migrely.app.report.domain.model.CurrentTimeDomainModel
import com.migrely.app.report.domain.model.ReportAttackDomainModel
import com.migrely.app.report.domain.model.ReportDomainModel
import com.migrely.app.report.domain.model.ReportLanguageChoiceDomainModel
import com.migrely.app.report.domain.model.ReportLanguageDomainModel
import com.migrely.app.report.domain.model.ReportMonthCountsDomainModel
import com.migrely.app.report.domain.model.ReportMonthRowDomainModel
import com.migrely.app.report.domain.model.ReportOptionsDomainModel
import com.migrely.app.report.domain.model.ReportPeriodDomainModel
import com.migrely.app.report.domain.model.ReportRecordsDomainModel
import com.migrely.app.report.domain.model.ReportRecordsResultDomainModel
import com.migrely.app.report.domain.model.ReportWriteResultDomainModel
import com.migrely.app.report.domain.repository.CleanUpReportsRepository
import com.migrely.app.report.domain.repository.GetCurrentTimeRepository
import com.migrely.app.report.domain.repository.GetReportCreditRepository
import com.migrely.app.report.domain.repository.GetReportLanguageRepository
import com.migrely.app.report.domain.repository.GetReportRecordsRepository
import com.migrely.app.report.domain.repository.WriteReportRepository
import java.time.Instant
import java.time.LocalDate
import java.time.YearMonth
import java.time.ZoneId
import org.junit.Assert.assertEquals
import org.junit.Test
import org.mockito.kotlin.any
import org.mockito.kotlin.argumentCaptor
import org.mockito.kotlin.doReturn
import org.mockito.kotlin.given
import org.mockito.kotlin.inOrder
import org.mockito.kotlin.mock
import org.mockito.kotlin.never
import org.mockito.kotlin.times
import org.mockito.kotlin.verify

private val ZONE: ZoneId = ZoneId.of("Asia/Tashkent")
private val NOW: Instant = Instant.parse("2026-10-25T07:00:00Z")
private val ATTACK = ReportAttackDomainModel(
    Instant.parse(
        "2026-10-20T04:00:00Z"
    ),
    ZONE, Instant.parse("2026-10-20T06:00:00Z"), 7, 3, "A note",
    emptyList(), emptyList(), emptyList(), emptyList()
)

/** Spanish picked in an English app (BRD D309 (1)). */
private val SPANISH_PICK = ReportLanguageChoiceDomainModel(
    ReportLanguageDomainModel.Spanish,
    ReportLanguageDomainModel.English
)
private val THREE_MONTHS = ReportPeriodDomainModel.LastMonths(3)

class CreateReportUseCaseTest {
    private val getCurrentTimeRepository: GetCurrentTimeRepository = mock {
        on { currentTime() } doReturn CurrentTimeDomainModel(NOW, ZONE)
    }
    private val getReportRecordsRepository: GetReportRecordsRepository = mock()
    private val writeReportRepository: WriteReportRepository = mock()
    private val cleanUpReportsRepository: CleanUpReportsRepository = mock()
    private val classUnderTest = CreateReportUseCase(
        getCurrentTimeRepository,
        getReportRecordsRepository,
        writeReportRepository,
        cleanUpReportsRepository,
        CoroutineContextProvider.Default
    )

    private fun request(
        includeNotes: Boolean,
        includeCredit: Boolean,
        language: ReportLanguageDomainModel = ReportLanguageDomainModel.English
    ) = CreateReportRequestDomainModel(THREE_MONTHS, includeNotes, includeCredit, language)

    private fun givenRecords(vararg attacks: ReportAttackDomainModel) =
        given(getReportRecordsRepository.reportRecords())
            .willReturn(
                ReportRecordsResultDomainModel.Loaded(
                    ReportRecordsDomainModel(attacks.toList(), emptyList(), emptySet())
                )
            )

    @Test
    fun `When creating then old reports go first, and the written file's URI comes back`() {
        givenRecords(ATTACK)
        given(
            writeReportRepository.writeReport(any())
        ).willReturn(ReportWriteResultDomainModel.Written("content://r"))

        assertEquals(
            CreateReportResultDomainModel.Created("content://r"),
            classUnderTest.executeInBackground(
                CreateReportRequestDomainModel(
                    THREE_MONTHS,
                    includeNotes = true,
                    includeCredit = true,
                    language = ReportLanguageDomainModel.English
                )
            )
        )

        val report = argumentCaptor<ReportDomainModel>()
        inOrder(cleanUpReportsRepository, writeReportRepository) {
            verify(cleanUpReportsRepository).cleanUpReports()
            verify(writeReportRepository).writeReport(report.capture())
        }
        assertEquals(LocalDate.of(2026, 10, 25), report.firstValue.madeOn)
        assertEquals(1, report.firstValue.summary.bedRestAttacks)
        assertEquals(listOf("A note"), report.firstValue.notes.map { it.note })
    }

    /** 26 July to 25 October: four calendar months, the migraine of 20 October in the last (D315). */
    @Test
    fun `When creating for three months then a row for each month the period touches`() {
        givenRecords(ATTACK)
        given(
            writeReportRepository.writeReport(any())
        ).willReturn(ReportWriteResultDomainModel.Written("content://r"))

        classUnderTest.executeInBackground(request(includeNotes = false, includeCredit = true))

        val report = argumentCaptor<ReportDomainModel>()
        verify(writeReportRepository).writeReport(report.capture())
        val rows = report.firstValue.monthRows
        assertEquals(
            listOf(7, 8, 9, 10).map { YearMonth.of(2026, it) },
            rows.map(ReportMonthRowDomainModel::month)
        )
        assertEquals(listOf(6, 31, 30, 25), rows.map(ReportMonthRowDomainModel::daysInReport))
        assertEquals(
            listOf(
                ReportMonthCountsDomainModel.NothingLogged,
                ReportMonthCountsDomainModel.NothingLogged,
                ReportMonthCountsDomainModel.NothingLogged,
                ReportMonthCountsDomainModel.Counted(migraineDays = 1, medicationDays = 0)
            ),
            rows.map(ReportMonthRowDomainModel::counts)
        )
    }

    @Test
    fun `Given notes then each points at its own migraine in the report's migraines`() {
        givenRecords(
            ATTACK,
            ATTACK.copy(start = Instant.parse("2026-10-22T04:00:00Z"), note = null),
            ATTACK.copy(start = Instant.parse("2026-10-24T04:00:00Z"), note = "Newest")
        )
        given(
            writeReportRepository.writeReport(any())
        ).willReturn(ReportWriteResultDomainModel.Written("content://r"))

        classUnderTest.executeInBackground(
            request(includeNotes = true, includeCredit = true)
        )

        val report = argumentCaptor<ReportDomainModel>()
        verify(writeReportRepository).writeReport(report.capture())
        // The writer keeps a note only while its migraine's row is kept (D84).
        assertEquals(
            listOf("Newest", "A note"),
            report.firstValue.notes.map { report.firstValue.attacks[it.attackIndex].note }
        )
    }

    @Test
    fun `Given notes are not asked for then the report holds none`() {
        givenRecords(ATTACK)
        given(
            writeReportRepository.writeReport(any())
        ).willReturn(ReportWriteResultDomainModel.Written("content://r"))

        classUnderTest.executeInBackground(
            request(includeNotes = false, includeCredit = true)
        )

        val report = argumentCaptor<ReportDomainModel>()
        verify(writeReportRepository).writeReport(report.capture())
        assertEquals(emptyList<Any>(), report.firstValue.notes)
    }

    @Test
    fun `Given the credit switch at the tap then the report carries it`() {
        givenRecords(ATTACK)
        given(
            writeReportRepository.writeReport(any())
        ).willReturn(ReportWriteResultDomainModel.Written("content://r"))

        classUnderTest.executeInBackground(
            request(includeNotes = false, includeCredit = false)
        )
        classUnderTest.executeInBackground(
            request(includeNotes = false, includeCredit = true)
        )

        val report = argumentCaptor<ReportDomainModel>()
        verify(writeReportRepository, times(2)).writeReport(report.capture())
        assertEquals(listOf(false, true), report.allValues.map { it.includeCredit })
    }

    @Test
    fun `Given nothing logged, a failed read or a failed write then why`() {
        givenRecords()
        assertEquals(
            CreateReportResultDomainModel.NothingLogged,
            classUnderTest.executeInBackground(
                request(includeNotes = true, includeCredit = true)
            )
        )
        verify(writeReportRepository, never()).writeReport(any())

        givenRecords(ATTACK)
        given(
            writeReportRepository.writeReport(any())
        ).willReturn(ReportWriteResultDomainModel.StorageFull)
        assertEquals(
            CreateReportResultDomainModel.StorageFull,
            classUnderTest.executeInBackground(
                request(includeNotes = true, includeCredit = true)
            )
        )

        given(
            getReportRecordsRepository.reportRecords()
        ).willReturn(ReportRecordsResultDomainModel.Failed)
        assertEquals(
            CreateReportResultDomainModel.Failed,
            classUnderTest.executeInBackground(
                request(includeNotes = true, includeCredit = true)
            )
        )
    }

    @Test
    fun `When asking for the options then the dates, anything logged, and the PDF language`() {
        givenRecords(ATTACK)
        val options =
            GetReportOptionsUseCase(
                getCurrentTimeRepository,
                getReportRecordsRepository,
                mock<GetReportCreditRepository> { on { reportCreditShown() } doReturn false },
                mock<GetReportLanguageRepository> { on { reportLanguage() } doReturn SPANISH_PICK },
                CoroutineContextProvider.Default
            )

        assertEquals(
            ReportOptionsDomainModel.Ready(
                com.migrely.app.report.domain.model.ReportDatesDomainModel(
                    LocalDate.of(2026, 9, 26),
                    LocalDate.of(2026, 10, 25)
                ),
                anythingLogged = true,
                period = ReportPeriodDomainModel.LastMonths(1),
                lastVisit = null,
                creditShown = false,
                language = SPANISH_PICK
            ),
            options.executeInBackground(ReportPeriodDomainModel.LastMonths(1))
        )
        given(
            getReportRecordsRepository.reportRecords()
        ).willReturn(ReportRecordsResultDomainModel.Failed)
        assertEquals(
            ReportOptionsDomainModel.Failed(creditShown = false, language = SPANISH_PICK),
            options.executeInBackground(ReportPeriodDomainModel.LastMonths(1))
        )
    }

    @Test
    fun `When creating then the report is in the language the screen showed (EC-REP-23)`() {
        givenRecords(ATTACK)
        given(writeReportRepository.writeReport(any()))
            .willReturn(ReportWriteResultDomainModel.Written("content://r"))

        classUnderTest.executeInBackground(
            request(includeNotes = false, includeCredit = true, ReportLanguageDomainModel.French)
        )

        val report = argumentCaptor<ReportDomainModel>()
        verify(writeReportRepository).writeReport(report.capture())
        assertEquals(ReportLanguageDomainModel.French, report.firstValue.language)
    }
}
