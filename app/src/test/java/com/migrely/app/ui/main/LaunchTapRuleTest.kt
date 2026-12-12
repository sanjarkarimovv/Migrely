package com.migrely.app.ui.main

import android.content.Intent
import com.migrely.app.ACTION_START_ATTACK
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

/** What the launcher shortcut sends on API 36: NEW_TASK, CLEAR_TASK and the launcher's own flag. */
private const val SHORTCUT_FLAGS = 0x1000c000

/** What the app's first intent asks for (issue #385). */
class LaunchTapRuleTest {
    private val classUnderTest = LaunchTapRule()

    @Test
    fun `Given the shortcut before the start is decided then an attack starts`() {
        assertTrue(
            classUnderTest.startsAttack(ACTION_START_ATTACK, SHORTCUT_FLAGS, startDecided = false)
        )
    }

    @Test
    fun `Given the shortcut with no flags then an attack starts`() {
        assertTrue(
            classUnderTest.startsAttack(ACTION_START_ATTACK, flags = 0, startDecided = false)
        )
    }

    @Test
    fun `Given the shortcut after the start is decided then a recreation starts nothing`() {
        assertFalse(
            classUnderTest.startsAttack(ACTION_START_ATTACK, SHORTCUT_FLAGS, startDecided = true)
        )
    }

    @Test
    fun `Given the shortcut's intent replayed from Recents then no attack starts`() {
        val replayed = SHORTCUT_FLAGS or Intent.FLAG_ACTIVITY_LAUNCHED_FROM_HISTORY

        assertFalse(
            classUnderTest.startsAttack(ACTION_START_ATTACK, replayed, startDecided = false)
        )
    }

    @Test
    fun `Given a launch from the app icon then no attack starts`() {
        assertFalse(
            classUnderTest.startsAttack(Intent.ACTION_MAIN, SHORTCUT_FLAGS, startDecided = false)
        )
    }

    @Test
    fun `Given no action then no attack starts`() {
        assertFalse(classUnderTest.startsAttack(action = null, flags = 0, startDecided = false))
    }

    @Test
    fun `Given a tap then it is a tap`() {
        assertTrue(classUnderTest.isTap(SHORTCUT_FLAGS))
    }

    @Test
    fun `Given an intent replayed from Recents then it is not a tap`() {
        assertFalse(
            classUnderTest.isTap(SHORTCUT_FLAGS or Intent.FLAG_ACTIVITY_LAUNCHED_FROM_HISTORY)
        )
    }
}
