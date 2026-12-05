package com.migrely.app.datasource.daymark.datasource

import com.migrely.app.datasource.session.datasource.SessionSavesDataSource
import java.time.LocalDate

/** Reports every successful day mark change to [sessionSavesDataSource] (BRD D306, design D2). */
class SessionReportingDayMarkDataSource(
    private val dayMarkDataSource: DayMarkDataSource,
    private val sessionSavesDataSource: SessionSavesDataSource
) : DayMarkDataSource by dayMarkDataSource {
    override fun setPeriod(date: LocalDate, marked: Boolean) {
        dayMarkDataSource.setPeriod(date, marked)
        sessionSavesDataSource.reportSaved()
    }

    override fun setPainFree(date: LocalDate, marked: Boolean) {
        dayMarkDataSource.setPainFree(date, marked)
        sessionSavesDataSource.reportSaved()
    }
}
