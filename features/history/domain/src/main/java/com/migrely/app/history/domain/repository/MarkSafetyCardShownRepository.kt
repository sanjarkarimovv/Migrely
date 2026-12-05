package com.migrely.app.history.domain.repository

/**
 * Keeps the moment the "15 or more migraine days" notice appeared, so the app asks for no rating in the 3 days after it
 * (BRD D188, D306, EC-REV-21). A mark that cannot be written is dropped.
 */
interface MarkSafetyCardShownRepository {
    fun markSafetyCardShown()
}
