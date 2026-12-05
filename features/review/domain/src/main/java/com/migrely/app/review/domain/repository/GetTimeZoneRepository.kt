package com.migrely.app.review.domain.repository

import java.time.ZoneId

/** The phone's current time zone, read at every call (BRD D306). */
interface GetTimeZoneRepository {
    fun zone(): ZoneId
}
