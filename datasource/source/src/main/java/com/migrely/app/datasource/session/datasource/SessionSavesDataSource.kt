package com.migrely.app.datasource.session.datasource

/**
 * Whether anything was saved, restored or imported since the app last came to the foreground (BRD D306, design D2).
 * Kept in memory only: a process that dies starts with nothing saved.
 */
interface SessionSavesDataSource {
    /** A diary write, a backup restore or an import succeeded. */
    fun reportSaved()

    fun savedThisSession(): Boolean

    /** The app came to the foreground: a new session starts with nothing saved. */
    fun startSession()
}
