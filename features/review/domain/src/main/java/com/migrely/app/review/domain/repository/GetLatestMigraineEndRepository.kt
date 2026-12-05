package com.migrely.app.review.domain.repository

import com.migrely.app.review.domain.model.LatestMigraineEndDomainModel

/** The latest logged end of a migraine that is not deleted (BRD D306, EC-REV-15, EC-REV-16). */
interface GetLatestMigraineEndRepository {
    fun latestMigraineEnd(): LatestMigraineEndDomainModel
}
