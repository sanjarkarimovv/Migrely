package com.migrely.app.datasource.session.datasource

import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class SessionSavesDataSourceImplTest {
    private val classUnderTest = SessionSavesDataSourceImpl()

    @Test
    fun `Given a new process then nothing is saved`() {
        assertFalse(classUnderTest.savedThisSession())
    }

    @Test
    fun `Given a save then this session has one, however often it is read`() {
        classUnderTest.reportSaved()

        assertTrue(classUnderTest.savedThisSession())
        assertTrue(classUnderTest.savedThisSession())
    }

    @Test
    fun `Given a save when a new session starts then nothing is saved in it`() {
        classUnderTest.reportSaved()

        classUnderTest.startSession()

        assertFalse(classUnderTest.savedThisSession())
    }

    @Test
    fun `Given a new session then a save in it counts again`() {
        classUnderTest.startSession()

        classUnderTest.reportSaved()

        assertTrue(classUnderTest.savedThisSession())
    }
}
