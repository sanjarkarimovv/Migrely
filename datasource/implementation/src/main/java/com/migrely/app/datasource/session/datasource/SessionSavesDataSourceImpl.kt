package com.migrely.app.datasource.session.datasource

import java.util.concurrent.atomic.AtomicBoolean

/** One per process; saves are reported from background threads and read on another. */
class SessionSavesDataSourceImpl : SessionSavesDataSource {
    private val saved = AtomicBoolean(false)

    override fun reportSaved() = saved.set(true)

    override fun savedThisSession(): Boolean = saved.get()

    override fun startSession() = saved.set(false)
}
