package com.migrely.app.datasource.entry.dao

import androidx.room.Room
import androidx.test.core.app.ApplicationProvider
import androidx.test.ext.junit.runners.AndroidJUnit4
import com.migrely.app.datasource.attack.dao.AttackDao
import com.migrely.app.datasource.attack.model.AttackLocalModel
import com.migrely.app.datasource.database.MigrelyDatabase
import com.migrely.app.datasource.daymark.dao.DayMarkDao
import com.migrely.app.datasource.medication.dao.MedicationDao
import com.migrely.app.datasource.medication.model.MedicationIntakeLocalModel
import com.migrely.app.datasource.medication.model.MedicationLocalModel
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith

private const val NO_LIMIT = Long.MAX_VALUE

/** The latest save across attacks, intakes and day marks (BRD D306, EC-REV-17, EC-REV-18, EC-REV-23). */
@RunWith(AndroidJUnit4::class)
class EntrySaveDaoTest {
    private lateinit var database: MigrelyDatabase
    private lateinit var classUnderTest: EntrySaveDao
    private lateinit var attackDao: AttackDao
    private lateinit var medicationDao: MedicationDao
    private lateinit var dayMarkDao: DayMarkDao

    @Before
    fun setUp() {
        database = Room.inMemoryDatabaseBuilder(
            ApplicationProvider.getApplicationContext(),
            MigrelyDatabase::class.java
        ).build()
        classUnderTest = database.entrySaveDao()
        attackDao = database.attackDao()
        medicationDao = database.medicationDao()
        dayMarkDao = database.dayMarkDao()
        medicationDao.insert(
            MedicationLocalModel("m", "Med", "med", "ACUTE", null, null, false, 1L, 1L)
        )
    }

    @After
    fun tearDown() {
        database.close()
    }

    private fun attack(id: String, created: Long, deleted: Long? = null) = attackDao.insertAttack(
        AttackLocalModel(
            id = id,
            startEpochMillis = 0L,
            startZoneId = "UTC",
            endEpochMillis = 10L,
            longCheckConfirmedEpochMillis = null,
            longCheckDisabled = false,
            createdEpochMillis = created,
            updatedEpochMillis = created,
            deletedEpochMillis = deleted
        )
    )

    private fun intake(id: String, created: Long, attackId: String? = null) =
        medicationDao.insertIntake(
            MedicationIntakeLocalModel(id, "m", attackId, 0L, "UTC", null, created)
        )

    @Test
    fun givenNothingSaved_thenNoSave() {
        assertNull(classUnderTest.latestSaveBefore(NO_LIMIT))
    }

    @Test
    fun givenAnAttackAnIntakeAndADayMark_thenTheLatestOfTheThree() {
        attack("a", created = 100L)
        intake("i", created = 300L)
        dayMarkDao.update("2026-11-20", 200L) { it.copy(period = true) }

        assertEquals(300L, classUnderTest.latestSaveBefore(NO_LIMIT))
        assertEquals(200L, classUnderTest.latestSaveBefore(300L))
        assertEquals(100L, classUnderTest.latestSaveBefore(200L))
        assertNull(classUnderTest.latestSaveBefore(100L))
    }

    @Test
    fun givenADayMark_thenItsLastChangeCounts_notItsDate() {
        dayMarkDao.update("2026-01-01", 500L) { it.copy(painFree = true) }

        assertEquals(500L, classUnderTest.latestSaveBefore(NO_LIMIT))
    }

    @Test
    fun givenADeletedAttack_thenNeitherItNorItsIntakesCount() {
        attack("kept", created = 100L)
        attack("gone", created = 400L, deleted = 450L)
        intake("ofGone", created = 420L, attackId = "gone")

        assertEquals(100L, classUnderTest.latestSaveBefore(NO_LIMIT))
    }

    @Test
    fun givenAnIntakeOfAnAttackNotDeleted_thenItCounts() {
        attack("a", created = 100L)
        intake("i", created = 150L, attackId = "a")

        assertEquals(150L, classUnderTest.latestSaveBefore(NO_LIMIT))
    }

    @Test
    fun givenADayMarkRemoved_thenItNoLongerCounts() {
        dayMarkDao.update("2026-11-20", 200L) { it.copy(period = true) }
        dayMarkDao.update("2026-11-20", 300L) { it.copy(period = false) }

        assertNull(classUnderTest.latestSaveBefore(NO_LIMIT))
    }
}
