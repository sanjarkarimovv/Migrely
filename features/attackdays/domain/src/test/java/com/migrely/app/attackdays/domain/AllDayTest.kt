package com.migrely.app.attackdays.domain

import java.time.Instant
import java.time.LocalDate
import java.time.ZoneId
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

private val TASHKENT = ZoneId.of("Asia/Tashkent")
private val BERLIN = ZoneId.of("Europe/Berlin")

/** Santiago moves its clocks at midnight, so some dates there begin at 01:00. */
private val SANTIAGO = ZoneId.of("America/Santiago")

class AllDayTest {
    private fun date(text: String) = LocalDate.parse(text)

    private fun at(text: String) = Instant.parse(text)

    @Test
    fun `Given a normal day when reading its range then midnight to one minute before the next`() {
        // Tashkent is UTC+5 all year.
        assertEquals(
            at("2026-10-22T19:00:00Z")..at("2026-10-23T18:59:00Z"),
            AllDay.range(date("2026-10-23"), TASHKENT)
        )
    }

    @Test
    fun `Given a day of 23 hours when reading its range then it ends one minute before the next day`() {
        // Berlin moved to summer time on 29 March 2026: 23 hours long.
        val range = AllDay.range(date("2026-03-29"), BERLIN)

        assertEquals(at("2026-03-28T23:00:00Z")..at("2026-03-29T21:59:00Z"), range)
        assertTrue(AllDay.isAllDay(range.start, range.endInclusive, BERLIN))
    }

    @Test
    fun `Given a day of 25 hours when reading its range then it ends one minute before the next day`() {
        // Berlin moved back to winter time on 25 October 2026: 25 hours long.
        val range = AllDay.range(date("2026-10-25"), BERLIN)

        assertEquals(at("2026-10-24T22:00:00Z")..at("2026-10-25T22:59:00Z"), range)
        assertTrue(AllDay.isAllDay(range.start, range.endInclusive, BERLIN))
    }

    @Test
    fun `Given a zone whose clocks move at midnight when reading the range then the first minute of the day`() {
        // On 6 September 2026 Santiago skips from 00:00 to 01:00, so the date starts at 01:00 (UTC-3).
        val range = AllDay.range(date("2026-09-06"), SANTIAGO)

        assertEquals(at("2026-09-06T04:00:00Z"), range.start)
        assertEquals(at("2026-09-07T02:59:00Z"), range.endInclusive)
        assertTrue(AllDay.isAllDay(range.start, range.endInclusive, SANTIAGO))
    }

    @Test
    fun `Given an all-day attack read in another zone when checking then it is still all day`() {
        val range = AllDay.range(date("2026-10-23"), TASHKENT)

        assertTrue(AllDay.isAllDay(range.start, range.endInclusive, TASHKENT))
        // The stored zone decides, never the phone's: in Berlin these times are 21:00 to 20:59.
        assertFalse(AllDay.isAllDay(range.start, range.endInclusive, BERLIN))
    }

    @Test
    fun `Given 00_00 to 23_59 picked by hand when checking then it is all day`() {
        assertTrue(
            AllDay.isAllDay(at("2026-10-22T19:00:00Z"), at("2026-10-23T18:59:00Z"), TASHKENT)
        )
    }

    @Test
    fun `Given an end of 23_58 when checking then it is not all day`() {
        assertFalse(
            AllDay.isAllDay(at("2026-10-22T19:00:00Z"), at("2026-10-23T18:58:00Z"), TASHKENT)
        )
    }

    @Test
    fun `Given an end at midnight when checking then it is not all day`() {
        assertFalse(
            AllDay.isAllDay(at("2026-10-22T19:00:00Z"), at("2026-10-23T19:00:00Z"), TASHKENT)
        )
    }

    @Test
    fun `Given an end with seconds after 23_59 when checking then it is not all day`() {
        assertFalse(
            AllDay.isAllDay(at("2026-10-22T19:00:00Z"), at("2026-10-23T18:59:30Z"), TASHKENT)
        )
    }

    @Test
    fun `Given a start one minute after midnight when checking then it is not all day`() {
        assertFalse(
            AllDay.isAllDay(at("2026-10-22T19:01:00Z"), at("2026-10-23T18:59:00Z"), TASHKENT)
        )
    }

    @Test
    fun `Given an attack in progress when checking then it is not all day`() {
        assertFalse(AllDay.isAllDay(at("2026-10-22T19:00:00Z"), null, TASHKENT))
    }

    @Test
    fun `Given two days from midnight to 23_59 of the next when checking then it is not all day`() {
        assertFalse(
            AllDay.isAllDay(at("2026-10-21T19:00:00Z"), at("2026-10-23T18:59:00Z"), TASHKENT)
        )
    }

    @Test
    fun `Given all-day ranges of two dates in a row when comparing then they do not overlap`() {
        val first = AllDay.range(date("2026-10-22"), TASHKENT)
        val second = AllDay.range(date("2026-10-23"), TASHKENT)

        assertTrue(first.endInclusive.isBefore(second.start))
    }
}
