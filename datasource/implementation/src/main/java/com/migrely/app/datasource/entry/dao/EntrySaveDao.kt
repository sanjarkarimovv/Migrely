package com.migrely.app.datasource.entry.dao

import androidx.room.Dao
import androidx.room.Query

/** When diary entries were saved, across the attack, intake and day mark tables (BRD D306). */
@Dao
abstract class EntrySaveDao {
    /** See [com.migrely.app.datasource.entry.datasource.EntrySavesDataSource.latestSaveBefore]. */
    @Query(
        "SELECT MAX(saved) FROM (" +
            "SELECT created_epoch_millis AS saved FROM attack " +
            "WHERE deleted_epoch_millis IS NULL AND created_epoch_millis < :beforeEpochMillis " +
            "UNION ALL SELECT created_epoch_millis FROM medication_intake " +
            "WHERE created_epoch_millis < :beforeEpochMillis " +
            "AND (attack_id IS NULL OR attack_id IN " +
            "(SELECT id FROM attack WHERE deleted_epoch_millis IS NULL)) " +
            "UNION ALL SELECT updated_epoch_millis FROM day_mark " +
            "WHERE updated_epoch_millis < :beforeEpochMillis)"
    )
    abstract fun latestSaveBefore(beforeEpochMillis: Long): Long?
}
