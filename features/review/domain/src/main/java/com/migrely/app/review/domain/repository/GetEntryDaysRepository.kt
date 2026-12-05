package com.migrely.app.review.domain.repository

import java.time.ZoneId

/**
 * On how many different dates in [zone] entries were saved, counting up to [upTo] at most (BRD D306, EC-REV-17,
 * EC-REV-18): migraines and medication intakes by when they were created, day marks by when they were last set. Deleted
 * entries are left out. Null when they cannot be read.
 */
interface GetEntryDaysRepository {
    fun entryDays(zone: ZoneId, upTo: Int): Int?
}
