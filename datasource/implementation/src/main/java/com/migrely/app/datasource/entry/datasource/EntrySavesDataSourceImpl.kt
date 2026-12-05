package com.migrely.app.datasource.entry.datasource

import com.migrely.app.datasource.database.database
import com.migrely.app.datasource.entry.dao.EntrySaveDao
import java.time.Instant

class EntrySavesDataSourceImpl(private val entrySaveDao: EntrySaveDao) : EntrySavesDataSource {
    override fun latestSaveBefore(before: Instant?): Instant? = database {
        entrySaveDao.latestSaveBefore(before?.toEpochMilli() ?: Long.MAX_VALUE)
            ?.let(Instant::ofEpochMilli)
    }
}
