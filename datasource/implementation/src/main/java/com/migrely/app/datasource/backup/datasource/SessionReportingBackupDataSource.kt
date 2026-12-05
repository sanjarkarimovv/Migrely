package com.migrely.app.datasource.backup.datasource

import com.migrely.app.datasource.backup.model.AddedRecordsDataModel
import com.migrely.app.datasource.backup.model.BackupRecordsDataModel
import com.migrely.app.datasource.session.datasource.SessionSavesDataSource

/**
 * Reports a successful restore or import to [sessionSavesDataSource] (BRD D306, design D2). Deleting all data is not a
 * save: it leaves nothing to ask about.
 */
class SessionReportingBackupDataSource(
    private val backupDataSource: BackupDataSource,
    private val sessionSavesDataSource: SessionSavesDataSource
) : BackupDataSource by backupDataSource {
    override fun replaceAll(records: BackupRecordsDataModel) {
        backupDataSource.replaceAll(records)
        sessionSavesDataSource.reportSaved()
    }

    override fun add(records: BackupRecordsDataModel): AddedRecordsDataModel =
        backupDataSource.add(records).also { sessionSavesDataSource.reportSaved() }
}
