package com.migrely.app.start

import androidx.lifecycle.DefaultLifecycleObserver
import androidx.lifecycle.LifecycleOwner
import com.migrely.app.datasource.session.datasource.SessionSavesDataSource

/**
 * Starts a new session with nothing saved each time the app comes to the foreground (BRD D306, design D2). Observes
 * the whole process, so a rotation or a move between activities is no new session; process death needs none, as the
 * saves are kept in memory only.
 */
class SessionStartObserver(private val sessionSavesDataSource: SessionSavesDataSource) :
    DefaultLifecycleObserver {
    override fun onStart(owner: LifecycleOwner) = sessionSavesDataSource.startSession()
}
