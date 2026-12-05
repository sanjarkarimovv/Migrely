package com.migrely.app.attack.ui.model

import java.time.LocalDate
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test

private const val MINUTE = 60_000L
private const val HOUR = 60 * MINUTE
private const val NOW = 100 * HOUR

/** NOW is 9:00 on 5 January 1970 in Tashkent (UTC+5). */
private val LATEST: LocalDate = LocalDate.parse("1970-01-04")

class PastAttackDraftUiModelTest {
    private val draft = PastAttackDraftUiModel(NOW - 2 * HOUR, NOW, "Asia/Tashkent", LATEST)

    @Test
    fun `Given an earlier start when moving it then the end follows and the duration stays`() {
        val actual = draft.withStart(NOW - 20 * HOUR, latestEndEpochMillis = NOW)

        assertEquals(
            PastAttackDraftUiModel(NOW - 20 * HOUR, NOW - 18 * HOUR, "Asia/Tashkent", LATEST),
            actual
        )
    }

    @Test
    fun `Given a later start when moving it then the end stops at the latest end`() {
        val actual = draft.withStart(NOW - 42 * MINUTE, latestEndEpochMillis = NOW)

        assertEquals(NOW, actual.endEpochMillis)
        assertEquals(NOW - 42 * MINUTE, actual.startEpochMillis)
    }

    @Test
    fun `Given a start in the last minute when moving it then the end stays a minute after`() {
        val actual = draft.withStart(NOW, latestEndEpochMillis = NOW)

        assertEquals(NOW + MINUTE, actual.endEpochMillis)
    }

    @Test
    fun `Given a start today when turning all day on then yesterday`() {
        assertEquals(LATEST, draft.withAllDayOn().allDayDate)
    }

    @Test
    fun `Given a start on an earlier day when turning all day on then that day`() {
        // From History with 2 January chosen (BRD D30): 2 January, 7:00 in Tashkent.
        val earlier = draft.withStart(NOW - 74 * HOUR, latestEndEpochMillis = NOW)

        assertEquals(LocalDate.parse("1970-01-02"), earlier.withAllDayOn().allDayDate)
    }

    @Test
    fun `Given all day on when the draft is kept then the times stay underneath`() {
        val allDay = draft.withAllDayOn()

        assertEquals(draft.startEpochMillis, allDay.startEpochMillis)
        assertEquals(draft.endEpochMillis, allDay.endEpochMillis)
        assertNull(draft.allDayDate)
    }
}
