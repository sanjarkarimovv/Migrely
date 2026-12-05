package com.migrely.app.datasource.attack.dao

import androidx.room.Room
import androidx.test.core.app.ApplicationProvider
import androidx.test.ext.junit.runners.AndroidJUnit4
import com.migrely.app.datasource.attack.model.AttackLocalModel
import com.migrely.app.datasource.attack.model.IntensityPointLocalModel
import com.migrely.app.datasource.database.MigrelyDatabase
import java.time.Instant
import java.util.concurrent.CountDownLatch
import java.util.concurrent.Executors
import java.util.concurrent.TimeUnit
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.runBlocking
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith

@RunWith(AndroidJUnit4::class)
class AttackDaoTest {
    private lateinit var database: MigrelyDatabase
    private lateinit var classUnderTest: AttackDao

    @Before
    fun setUp() {
        database = Room.inMemoryDatabaseBuilder(
            ApplicationProvider.getApplicationContext(),
            MigrelyDatabase::class.java
        ).build()
        classUnderTest = database.attackDao()
    }

    @After
    fun tearDown() {
        database.close()
    }

    @Test
    fun givenEightConcurrentStarts_thenExactlyOneAttackIsInProgress() {
        // Given
        val threads = 8
        val ready = CountDownLatch(1)
        val executor = Executors.newFixedThreadPool(threads)
        val outcomes = (1..threads).map { index ->
            executor.submit<AttackDao.StartOutcome> {
                ready.await()
                classUnderTest.startIfNoneInProgress(
                    attack(id = "attack-$index", start = 1_000L, end = null)
                )
            }
        }

        // When
        ready.countDown()
        val created = outcomes.map { it.get(10, TimeUnit.SECONDS) }.count { it.created }
        executor.shutdown()

        // Then
        assertEquals(1, created)
        assertEquals(1, count("SELECT COUNT(*) FROM attack WHERE end_epoch_millis IS NULL"))
    }

    @Test
    fun givenAnAttackWithPoints_whenDeleted_thenItsPointsAreDeletedToo() {
        // Given
        classUnderTest.insertAttack(attack(id = "a", start = 1_000L, end = null))
        classUnderTest.insertIntensityPoint(
            IntensityPointLocalModel(attackId = "a", atEpochMillis = 2_000L, value = 6)
        )
        classUnderTest.insertIntensityPoint(
            IntensityPointLocalModel(attackId = "a", atEpochMillis = 3_000L, value = 9)
        )

        // When
        classUnderTest.delete("a")

        // Then
        assertEquals(0, count("SELECT COUNT(*) FROM intensity_point"))
    }

    @Test
    fun givenAnOvernightAttack_whenAskingForTheSecondDay_thenItIsReturned() {
        // Given: 23:30 to 02:00 in UTC+5, day boundaries of the second day in UTC
        val secondDayStart = Instant.parse("2026-10-22T19:00:00Z").toEpochMilli()
        val secondDayEnd = Instant.parse("2026-10-23T19:00:00Z").toEpochMilli()
        classUnderTest.insertAttack(
            attack(
                id = "overnight",
                start = Instant.parse("2026-10-22T18:30:00Z").toEpochMilli(),
                end = Instant.parse("2026-10-22T21:00:00Z").toEpochMilli()
            )
        )
        classUnderTest.insertAttack(
            attack(id = "in-progress", start = secondDayStart + 1_000L, end = null)
        )
        classUnderTest.insertAttack(
            attack(id = "ended-at-midnight", start = secondDayStart - 5_000L, end = secondDayStart)
        )

        // When
        val actual = classUnderTest.endedTouching(secondDayStart, secondDayEnd).map { it.attack.id }

        // Then
        assertEquals(listOf("overnight"), actual)
    }

    @Test
    fun givenAttacks_whenAskingForTheLatestEnd_thenTheLatestOfThoseNotDeleted() {
        // Given: one going on, one deleted with a later end, and one dated in the future.
        classUnderTest.insertAttack(attack(id = "first", start = 1_000L, end = 2_000L))
        classUnderTest.insertAttack(attack(id = "future", start = 3_000L, end = 9_000L))
        classUnderTest.insertAttack(attack(id = "deleted", start = 3_000L, end = 12_000L))
        classUnderTest.softDelete("deleted", 13_000L)
        classUnderTest.insertAttack(attack(id = "current", start = 10_000L, end = null))

        // When
        val actual = classUnderTest.latestEnd()

        // Then
        assertEquals(9_000L, actual)
    }

    @Test
    fun givenOnlyAnAttackGoingOn_whenAskingForTheLatestEnd_thenNone() {
        classUnderTest.insertAttack(attack(id = "current", start = 10_000L, end = null))

        assertEquals(null, classUnderTest.latestEnd())
    }

    @Test
    fun givenEarlierAttacks_whenAskingForThePreviousEnd_thenReturnsTheLatestEndBeforeTheStart() {
        // Given
        classUnderTest.insertAttack(attack(id = "first", start = 1_000L, end = 2_000L))
        classUnderTest.insertAttack(attack(id = "second", start = 3_000L, end = 4_000L))
        classUnderTest.insertAttack(attack(id = "current", start = 5_000L, end = null))

        // When
        val actual = classUnderTest.previousEndBefore("current", 5_000L)

        // Then
        assertEquals(4_000L, actual)
    }

    @Test
    fun givenAPoint_whenReplacingTheLatest_thenUpdatesItInsteadOfAdding() {
        // Given
        classUnderTest.insertAttack(attack(id = "a", start = 1_000L, end = null))
        classUnderTest.insertIntensityPoint(
            IntensityPointLocalModel(attackId = "a", atEpochMillis = 2_000L, value = 9)
        )

        // When
        classUnderTest.replaceLatestIntensityPoint(
            IntensityPointLocalModel(attackId = "a", atEpochMillis = 2_060L, value = 6)
        )

        // Then
        val points = classUnderTest.byId("a")!!.intensityPoints
        assertEquals(1, points.size)
        assertEquals(6, points.single().value)
        assertEquals(2_060L, points.single().atEpochMillis)
    }

    /** QA #78: a past attack may end up to the clock tolerance after now, so a start may fall inside it. */
    @Test
    fun givenAnAttackEndingAfterTheNewStart_whenStarting_thenItEndsAtTheNewStart() {
        // Given
        classUnderTest.insertAttack(attack(id = "past", start = 1_000L, end = 5_000L))
        classUnderTest.insertIntensityPoint(
            IntensityPointLocalModel(attackId = "past", atEpochMillis = 2_000L, value = 4)
        )
        classUnderTest.insertIntensityPoint(
            IntensityPointLocalModel(attackId = "past", atEpochMillis = 4_500L, value = 7)
        )

        // When
        val outcome =
            classUnderTest.startIfNoneInProgress(attack(id = "new", start = 3_000L, end = null))

        // Then
        assertTrue(outcome.created)
        val past = classUnderTest.byId("past")!!
        assertEquals(3_000L, past.attack.endEpochMillis)
        assertEquals(3_000L, past.attack.updatedEpochMillis)
        assertEquals(
            listOf(2_000L to 4, 3_000L to 7),
            past.intensityPoints.map { it.atEpochMillis to it.value }.sortedBy { it.first }
        )
    }

    @Test
    fun givenAnAttackEndedBeforeOrAtTheNewStart_whenStarting_thenItIsUnchanged() {
        // Given
        classUnderTest.insertAttack(attack(id = "earlier", start = 1_000L, end = 2_000L))
        classUnderTest.insertAttack(attack(id = "touching", start = 2_000L, end = 3_000L))

        // When
        classUnderTest.startIfNoneInProgress(attack(id = "new", start = 3_000L, end = null))

        // Then
        assertEquals(2_000L, classUnderTest.byId("earlier")!!.attack.endEpochMillis)
        assertEquals(3_000L, classUnderTest.byId("touching")!!.attack.endEpochMillis)
        assertEquals(2_000L, classUnderTest.byId("touching")!!.attack.updatedEpochMillis)
    }

    @Test
    fun givenAttacksNotEndingWithinTheToleranceAfterTheStart_whenStarting_thenTheyStay() {
        // Given: a deleted attack in its undo window, one wholly after the start, and one ending more than the
        // 5-minute clock tolerance after the start (a phone clock moved back).
        val start = 1_000_000L
        val deleted = attack(id = "deleted", start = 1_000L, end = start + 60_000L)
        classUnderTest.insertAttack(deleted.copy(deletedEpochMillis = start))
        classUnderTest.insertAttack(
            attack(id = "later", start = start + 30_000L, end = start + 90_000L)
        )
        classUnderTest.insertAttack(attack(id = "far", start = 2_000L, end = start + 6 * 60_000L))
        listOf("deleted", "later", "far").forEach { id ->
            classUnderTest.insertIntensityPoint(
                IntensityPointLocalModel(attackId = id, atEpochMillis = start + 45_000L, value = 5)
            )
        }

        // When
        classUnderTest.startIfNoneInProgress(attack(id = "new", start = start, end = null))

        // Then
        assertEquals(start + 60_000L, classUnderTest.deletedById("deleted")!!.endEpochMillis)
        assertEquals(start + 90_000L, classUnderTest.byId("later")!!.attack.endEpochMillis)
        assertEquals(start + 6 * 60_000L, classUnderTest.byId("far")!!.attack.endEpochMillis)
        assertEquals(
            3,
            count(
                "SELECT COUNT(*) FROM intensity_point WHERE at_epoch_millis = ${start + 45_000L}"
            )
        )
    }

    @Test
    fun givenAnAttackInProgress_whenStartingAgain_thenNoEndMoves() {
        // Given
        classUnderTest.insertAttack(attack(id = "past", start = 1_000L, end = 5_000L))
        classUnderTest.insertAttack(attack(id = "current", start = 500L, end = null))

        // When
        val outcome =
            classUnderTest.startIfNoneInProgress(attack(id = "new", start = 3_000L, end = null))

        // Then
        assertFalse(outcome.created)
        assertEquals(5_000L, classUnderTest.byId("past")!!.attack.endEpochMillis)
    }

    @Test
    fun givenAnotherAttackInProgress_whenReopening_thenRefuses() {
        // Given
        classUnderTest.insertAttack(attack(id = "ended", start = 1_000L, end = 2_000L))
        classUnderTest.insertAttack(attack(id = "current", start = 3_000L, end = null))

        // When
        val reopened = classUnderTest.reopenIfNothingOverlaps("ended", 4_000L)

        // Then
        assertFalse(reopened)
        assertEquals(2_000L, classUnderTest.byId("ended")!!.attack.endEpochMillis)
    }

    @Test
    fun givenNothingOverlapping_whenReopening_thenTheAttackIsInProgressAgain() {
        // Given
        classUnderTest.insertAttack(attack(id = "ended", start = 1_000L, end = 2_000L))

        // When
        val reopened = classUnderTest.reopenIfNothingOverlaps("ended", 4_000L)

        // Then
        assertTrue(reopened)
        assertNotNull(classUnderTest.inProgress())
    }

    @Test
    fun givenAnEndedAttackAddedAfterTheStart_whenReopening_thenRefuses() {
        // Given
        classUnderTest.insertAttack(attack(id = "ended", start = 1_000L, end = 2_000L))
        classUnderTest.insertAttack(attack(id = "later", start = 3_000L, end = 4_000L))

        // When
        val reopened = classUnderTest.reopenIfNothingOverlaps("ended", 5_000L)

        // Then
        assertFalse(reopened)
        assertEquals(2_000L, classUnderTest.byId("ended")!!.attack.endEpochMillis)
        assertEquals(4_000L, classUnderTest.byId("later")!!.attack.endEpochMillis)
    }

    @Test
    fun givenAnAttackStartingAtTheEnd_whenReopening_thenRefuses() {
        // Given
        classUnderTest.insertAttack(attack(id = "ended", start = 1_000L, end = 2_000L))
        classUnderTest.insertAttack(attack(id = "later", start = 2_000L, end = 4_000L))

        // When
        val reopened = classUnderTest.reopenIfNothingOverlaps("ended", 5_000L)

        // Then
        assertFalse(reopened)
        assertEquals(2_000L, classUnderTest.byId("ended")!!.attack.endEpochMillis)
    }

    @Test
    fun givenAnotherAttackOnlyTouchingTheStart_whenReopening_thenReopens() {
        // Given
        classUnderTest.insertAttack(attack(id = "earlier", start = 500L, end = 1_000L))
        classUnderTest.insertAttack(attack(id = "ended", start = 1_000L, end = 2_000L))

        // When
        val reopened = classUnderTest.reopenIfNothingOverlaps("ended", 5_000L)

        // Then
        assertTrue(reopened)
        assertEquals("ended", classUnderTest.inProgress()!!.attack.id)
    }

    @Test
    fun givenADeletedAttackAfterTheStart_whenReopening_thenReopens() {
        // Given
        classUnderTest.insertAttack(attack(id = "ended", start = 1_000L, end = 2_000L))
        classUnderTest.insertAttack(attack(id = "deleted", start = 3_000L, end = 4_000L))
        classUnderTest.softDelete("deleted", nowEpochMillis = 4_500L)

        // When
        val reopened = classUnderTest.reopenIfNothingOverlaps("ended", 5_000L)

        // Then
        assertTrue(reopened)
        assertEquals("ended", classUnderTest.inProgress()!!.attack.id)
    }

    @Test
    fun givenNoSuchAttack_whenReopening_thenRefuses() {
        // When
        val reopened = classUnderTest.reopenIfNothingOverlaps("missing", 5_000L)

        // Then
        assertFalse(reopened)
    }

    private fun count(sql: String): Int =
        database.openHelper.readableDatabase.query(sql).use { cursor ->
            cursor.moveToFirst()
            cursor.getInt(0)
        }

    /** The app's theme follows it (change add-settings-and-safety, BRD D94). */
    @Test
    fun whenAnAttackStartsEndsOrIsDeleted_thenWhetherOneIsInProgressFollows() = runBlocking {
        assertEquals(false, classUnderTest.inProgressChanges().first())

        classUnderTest.startIfNoneInProgress(attack(id = "now", start = 1_000L, end = null))
        assertEquals(true, classUnderTest.inProgressChanges().first())

        classUnderTest.end("now", endEpochMillis = 2_000L, nowEpochMillis = 2_000L)
        assertEquals(false, classUnderTest.inProgressChanges().first())

        classUnderTest.clearEnd("now", nowEpochMillis = 3_000L)
        classUnderTest.softDelete("now", nowEpochMillis = 4_000L)
        assertEquals(false, classUnderTest.inProgressChanges().first())
    }

    private fun attack(id: String, start: Long, end: Long?) = AttackLocalModel(
        id = id,
        startEpochMillis = start,
        startZoneId = "Asia/Tashkent",
        endEpochMillis = end,
        longCheckConfirmedEpochMillis = null,
        longCheckDisabled = false,
        createdEpochMillis = start,
        updatedEpochMillis = start
    )
}
