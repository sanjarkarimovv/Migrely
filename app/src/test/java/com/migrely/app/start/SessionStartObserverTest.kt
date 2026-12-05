package com.migrely.app.start

import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleOwner
import androidx.lifecycle.LifecycleRegistry
import com.migrely.app.datasource.session.datasource.SessionSavesDataSource
import com.migrely.app.datasource.session.datasource.SessionSavesDataSourceImpl
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class SessionStartObserverTest {
    private val sessionSaves: SessionSavesDataSource = SessionSavesDataSourceImpl()
    private val owner = object : LifecycleOwner {
        override val lifecycle = LifecycleRegistry.createUnsafe(this)
    }

    init {
        owner.lifecycle.addObserver(SessionStartObserver(sessionSaves))
    }

    private fun move(event: Lifecycle.Event) = owner.lifecycle.handleLifecycleEvent(event)

    @Test
    fun `Given a save last session when the app comes to the foreground then none`() {
        move(Lifecycle.Event.ON_START)
        sessionSaves.reportSaved()
        move(Lifecycle.Event.ON_STOP)

        move(Lifecycle.Event.ON_START)

        assertFalse(sessionSaves.savedThisSession())
    }

    @Test
    fun `Given a save then pausing, resuming or going to the background keeps it`() {
        move(Lifecycle.Event.ON_START)
        sessionSaves.reportSaved()

        move(Lifecycle.Event.ON_RESUME)
        move(Lifecycle.Event.ON_PAUSE)
        move(Lifecycle.Event.ON_RESUME)
        move(Lifecycle.Event.ON_PAUSE)
        move(Lifecycle.Event.ON_STOP)

        assertTrue(sessionSaves.savedThisSession())
    }

    @Test
    fun `Given a save in the background then the next foreground clears it`() {
        move(Lifecycle.Event.ON_START)
        move(Lifecycle.Event.ON_STOP)
        sessionSaves.reportSaved()

        move(Lifecycle.Event.ON_START)

        assertFalse(sessionSaves.savedThisSession())
    }
}
