package com.migrely.app.datasource.entry.datasource

import java.time.Instant

/** When diary entries were saved (BRD D306). */
interface EntrySavesDataSource {
    /**
     * The latest moment an entry was saved before [before], or at any time when it is null: a migraine's creation, a
     * medication intake's creation or a day mark's last change. Deleted migraines, and intakes of a deleted migraine,
     * are left out. Null when nothing was saved then.
     */
    fun latestSaveBefore(before: Instant?): Instant?
}
