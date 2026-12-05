package com.migrely.app.review.domain.model

import java.time.Instant

/** How many times the app has asked for a rating, and when it last did (BRD D131). */
data class ReviewMarksDomainModel(val requests: Int, val lastRequested: Instant?)

/** How Google Play's review flow went (BRD D131). */
enum class ReviewFlowResultDomainModel {
    /** The flow ran to its end. Google Play says neither whether a card showed nor whether a rating was given. */
    Completed,

    /** Google Play could not run it: no Play Store, no screen, an error or no answer in time. */
    Unavailable
}

/**
 * When the first-10 card, "Still going?", the medication overuse card or History's "15 or more days" notice last
 * appeared (BRD D188, D306, EC-REV-14, EC-REV-21).
 */
sealed interface LastSafetyCardDomainModel {
    data object Never : LastSafetyCardDomainModel

    data class ShownAt(val at: Instant) : LastSafetyCardDomainModel

    /** The mark could not be read; the rules take it as recent. */
    data object Unknown : LastSafetyCardDomainModel
}

/** The latest logged end of a migraine that is not deleted (BRD D306). */
sealed interface LatestMigraineEndDomainModel {
    /** No migraine has ended, or every ended one is deleted. */
    data object None : LatestMigraineEndDomainModel

    data class EndedAt(val at: Instant) : LatestMigraineEndDomainModel

    /** The migraines could not be read; the rules take it as no. */
    data object Unknown : LatestMigraineEndDomainModel
}
