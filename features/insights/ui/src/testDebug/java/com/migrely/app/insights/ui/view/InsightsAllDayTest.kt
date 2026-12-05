package com.migrely.app.insights.ui.view

import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.onNodeWithText
import com.migrely.app.designsystem.theme.MigrelyTheme
import com.migrely.app.insights.ui.model.InsightsPatternsUiModel
import com.migrely.app.insights.ui.model.InsightsTimeOfDayBarUiModel
import com.migrely.app.insights.ui.model.InsightsTimeOfDayUiModel
import com.migrely.app.insights.ui.model.InsightsWeekdayBarUiModel
import java.time.DayOfWeek
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

private const val NOTE = "All-day migraines are not counted by time of day."

/** [migraines] in the period, [allDay] of them all day, the timed ones all in the morning. */
private fun patterns(migraines: Int, allDay: Int): InsightsPatternsUiModel.Enough {
    val timed = migraines - allDay
    return InsightsPatternsUiModel.Enough(
        migraines = migraines,
        triggers = emptyList(),
        weekdays = DayOfWeek.entries.map {
            InsightsWeekdayBarUiModel(it, if (it == DayOfWeek.MONDAY) migraines else 0, 0f)
        },
        busiestWeekday = DayOfWeek.MONDAY,
        timesOfDay = InsightsTimeOfDayUiModel.entries.map {
            val count = if (it == InsightsTimeOfDayUiModel.Morning) timed else 0
            InsightsTimeOfDayBarUiModel(it, count, if (count > 0) 1f else 0f)
        },
        busiestTimeOfDay = InsightsTimeOfDayUiModel.Morning.takeIf { timed > 0 },
        cycle = null,
        medications = emptyList(),
        allDayMigraines = allDay
    )
}

/** The times of day count timed migraines only and say so when any is all day (BRD D308 (5), EC-ATK-30). */
@RunWith(RobolectricTestRunner::class)
@Config(sdk = [35], qualifiers = "w411dp-h2000dp")
class InsightsAllDayTest {
    @get:Rule
    val rule = createComposeRule()

    @Test
    fun `Given some all-day migraines then the times count the rest and the line shows`() {
        rule.setContent { MigrelyTheme { WhenSection(patterns(migraines = 5, allDay = 2)) } }

        rule.onNodeWithText("Most often in the morning: 3 of 3").assertExists()
        rule.onNodeWithContentDescription("Morning, 06–12: 3 of 3 migraines").assertExists()
        rule.onNodeWithText(NOTE).assertExists()
        // The weekdays still count every migraine.
        rule.onNodeWithText("Most often on Mondays: 5 of 5").assertExists()
    }

    @Test
    fun `Given only all-day migraines then no bars and no busiest time, only the line`() {
        rule.setContent { MigrelyTheme { WhenSection(patterns(migraines = 3, allDay = 3)) } }

        rule.onNodeWithText("By time of day").assertExists()
        rule.onNodeWithText(NOTE).assertExists()
        rule.onNodeWithText("No single time of day stands out").assertDoesNotExist()
        rule.onNodeWithContentDescription("Morning, 06–12", substring = true).assertDoesNotExist()
    }

    /** Negative control: with no all-day migraine nothing changes and the line stays away. */
    @Test
    fun `Given no all-day migraine then the times count all and no line`() {
        rule.setContent { MigrelyTheme { WhenSection(patterns(migraines = 4, allDay = 0)) } }

        rule.onNodeWithText("Most often in the morning: 4 of 4").assertExists()
        rule.onNodeWithText(NOTE).assertDoesNotExist()
    }
}
