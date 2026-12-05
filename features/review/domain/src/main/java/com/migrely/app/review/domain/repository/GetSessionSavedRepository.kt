package com.migrely.app.review.domain.repository

/**
 * Whether anything was saved, restored or imported since the app last came to the foreground (BRD D306, EC-REV-15,
 * EC-REV-19, EC-REV-22).
 */
interface GetSessionSavedRepository {
    fun savedThisSession(): Boolean
}
