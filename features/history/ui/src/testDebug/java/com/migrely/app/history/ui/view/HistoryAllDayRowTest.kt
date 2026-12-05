package com.migrely.app.history.ui.view

import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.performScrollTo
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

/** An all-day migraine's row says its date and "all day", never 00:00 to 23:59 (BRD D308 (6), (11), EC-ATK-34). */
@RunWith(RobolectricTestRunner::class)
@Config(sdk = [35], qualifiers = "w411dp-h891dp")
class HistoryAllDayRowTest {
    @get:Rule
    val rule = createComposeRule()

    @Test
    fun `An all-day row is read as its date, all day, its peak`() {
        rule.setContent { historyScreens.getValue("History, all day")() }

        rule.onNodeWithContentDescription(
            "Saturday, 10 October, all day, peak 6 of 10. Opens its details."
        ).performScrollTo().assertExists()
    }

    /** Negative control: the timed row of the same day is read with its times, not as all day. */
    @Test
    fun `A timed row is read with its start and end`() {
        rule.setContent { historyScreens.getValue("History")() }

        rule.onNodeWithContentDescription(
            "Saturday, 10 October, 09:00 to 10:00, peak 6 of 10. Opens its details."
        ).performScrollTo().assertExists()
        rule.onNodeWithContentDescription("all day", substring = true).assertDoesNotExist()
    }
}
