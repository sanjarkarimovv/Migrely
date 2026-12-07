package com.migrely.app.datasource.session.datasource

import com.migrely.app.datasource.attack.datasource.AttackDataSource
import com.migrely.app.datasource.attack.datasource.SessionReportingAttackDataSource
import com.migrely.app.datasource.attack.model.AttackDataModel
import com.migrely.app.datasource.attack.model.AttackStartDataModel
import com.migrely.app.datasource.attack.model.AttackTagDataModel
import com.migrely.app.datasource.attack.model.CreateEndedDataModel
import com.migrely.app.datasource.attack.model.IntensityPointDataModel
import com.migrely.app.datasource.attack.model.ReopenDataModel
import com.migrely.app.datasource.attack.model.RestoreDataModel
import com.migrely.app.datasource.backup.datasource.BackupDataSource
import com.migrely.app.datasource.backup.datasource.SessionReportingBackupDataSource
import com.migrely.app.datasource.backup.model.AddedRecordsDataModel
import com.migrely.app.datasource.backup.model.BackupRecordsDataModel
import com.migrely.app.datasource.daymark.datasource.DayMarkDataSource
import com.migrely.app.datasource.daymark.datasource.SessionReportingDayMarkDataSource
import com.migrely.app.datasource.exception.DatabaseDataException
import com.migrely.app.datasource.medication.datasource.MedicationDataSource
import com.migrely.app.datasource.medication.datasource.SessionReportingMedicationDataSource
import com.migrely.app.datasource.medication.model.IntakeDataModel
import com.migrely.app.datasource.medication.model.IntakeEffectDataModel
import com.migrely.app.datasource.medication.model.MedicationKindDataModel
import com.migrely.app.datasource.medication.model.OveruseCategoryDataModel
import com.migrely.app.datasource.medication.model.OveruseLevelDataModel
import java.time.Instant
import java.time.LocalDate
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertThrows
import org.junit.Assert.assertTrue
import org.junit.Test
import org.mockito.kotlin.any
import org.mockito.kotlin.anyOrNull
import org.mockito.kotlin.doThrow
import org.mockito.kotlin.given
import org.mockito.kotlin.mock
import org.mockito.kotlin.whenever

private val AT: Instant = Instant.parse("2026-11-20T18:00:00Z")
private val DAY: LocalDate = LocalDate.parse("2026-11-20")
private val KIND = MedicationKindDataModel.entries.first()

/**
 * Which datasource calls count as a save this session (BRD D306, design D2). Every method of each interface is listed
 * as reporting or not, so a method added later fails here until it is placed.
 */
class SessionReportingDataSourcesTest {
    private val sessionSaves = SessionSavesDataSourceImpl()
    private val attackDelegate: AttackDataSource = mock()
    private val medicationDelegate: MedicationDataSource = mock()
    private val dayMarkDelegate: DayMarkDataSource = mock()
    private val backupDelegate: BackupDataSource = mock()
    private val attacks = SessionReportingAttackDataSource(attackDelegate, sessionSaves)
    private val medications = SessionReportingMedicationDataSource(medicationDelegate, sessionSaves)
    private val dayMarks = SessionReportingDayMarkDataSource(dayMarkDelegate, sessionSaves)
    private val backups = SessionReportingBackupDataSource(backupDelegate, sessionSaves)
    private val point = IntensityPointDataModel(AT, 5)
    private val records: BackupRecordsDataModel = mock()

    private val attackWrites: Map<String, () -> Unit> = mapOf(
        "createEnded" to { attacks.createEnded(AT, "UTC", AT) },
        "merge" to { attacks.merge("a", listOf("b"), AT, "UTC", AT, null, "") },
        "startIfNoneInProgress" to { attacks.startIfNoneInProgress(AT, "UTC") },
        "addIntensityPoint" to { attacks.addIntensityPoint("a", AT, 5) },
        "replaceLatestIntensityPoint" to { attacks.replaceLatestIntensityPoint("a", AT, 5) },
        "removeIntensityPoint" to { attacks.removeIntensityPoint("a", point) },
        "updateStart" to { attacks.updateStart("a", AT) },
        "updateTimes" to { attacks.updateTimes("a", AT, AT, emptyList()) },
        "restoreTimes" to { attacks.restoreTimes("a", AT, AT, emptyList()) },
        "end" to { attacks.end("a", AT) },
        "reopen" to { attacks.reopen("a") },
        "delete" to { attacks.delete("a") },
        "softDelete" to { attacks.softDelete("a") },
        "restore" to { attacks.restore("a") },
        "updateLongAttackCheck" to { attacks.updateLongAttackCheck("a", AT, false) },
        "setTag" to { attacks.setTag("a", AttackTagDataModel.CustomSymptom("t"), true) },
        "setFunctionalImpact" to { attacks.setFunctionalImpact("a", 1) },
        "setNote" to { attacks.setNote("a", "n") }
    )
    private val attackOthers: Map<String, () -> Unit> = mapOf(
        "inProgress" to { attacks.inProgress() },
        "inProgressChanges" to { attacks.inProgressChanges() },
        "latestEnd" to { attacks.latestEnd() },
        "byId" to { attacks.byId("a") },
        "endedTouching" to { attacks.endedTouching(AT, AT) },
        "earliestStart" to { attacks.earliestStart() },
        "overlapping" to { attacks.overlapping(null, AT, AT) },
        "maximumRecorded" to { attacks.maximumRecorded() },
        "previousEndBefore" to { attacks.previousEndBefore("a", AT) },
        "recentlyDeleted" to { attacks.recentlyDeleted(AT) },
        // Runs on its own at every start, so it is not the user's save.
        "purgeExpiredDeletions" to { attacks.purgeExpiredDeletions() }
    )
    private val medicationWrites: Map<String, () -> Unit> = mapOf(
        "addIntake" to { medications.addIntake("m", null, AT, "UTC", null) },
        "restoreIntake" to { medications.restoreIntake(mock<IntakeDataModel>()) },
        "deleteIntake" to { medications.deleteIntake("i") },
        "setIntakeEffect" to
            { medications.setIntakeEffect("i", IntakeEffectDataModel.entries.first()) },
        "closeEffectQuestion" to { medications.closeEffectQuestion("i") }
    )
    private val medicationOthers: Map<String, () -> Unit> = mapOf(
        "activeMedications" to { medications.activeMedications() },
        "medications" to { medications.medications() },
        "medication" to { medications.medication("m") },
        "medicationByNameKey" to { medications.medicationByNameKey("k") },
        "activeMedicationCount" to { medications.activeMedicationCount() },
        "createMedication" to { medications.createMedication("n", "k", KIND, null, null) },
        "updateMedication" to { medications.updateMedication("m", "n", "k", KIND, null, null) },
        "setArchived" to { medications.setArchived("m", true) },
        "intakesOfAttack" to { medications.intakesOfAttack("a") },
        "pendingEffectQuestion" to { medications.pendingEffectQuestion(AT, AT) },
        "pendingEffectQuestionOf" to { medications.pendingEffectQuestionOf("i", AT, AT) },
        "acuteIntakesTakenBetween" to { medications.acuteIntakesTakenBetween(AT, AT) },
        "earliestAcuteIntake" to { medications.earliestAcuteIntake() },
        "overuseNotices" to { medications.overuseNotices() },
        "acknowledgeOveruse" to {
            medications.acknowledgeOveruse(
                OveruseCategoryDataModel.entries.first(),
                OveruseLevelDataModel.entries.first(),
                AT
            )
        }
    )
    private val dayMarkWrites: Map<String, () -> Unit> = mapOf(
        "setPeriod" to { dayMarks.setPeriod(DAY, true) },
        "setPainFree" to { dayMarks.setPainFree(DAY, false) }
    )
    private val dayMarkOthers: Map<String, () -> Unit> = mapOf(
        "marksBetween" to { dayMarks.marksBetween(DAY, DAY) },
        "earliestMark" to { dayMarks.earliestMark() }
    )
    private val backupWrites: Map<String, () -> Unit> = mapOf(
        "replaceAll" to { backups.replaceAll(records) },
        "add" to { backups.add(records) }
    )
    private val backupOthers: Map<String, () -> Unit> = mapOf(
        "records" to { backups.records() },
        "hasRecords" to { backups.hasRecords() },
        // Leaves nothing to ask about.
        "deleteAll" to { backups.deleteAll() }
    )

    private fun reports(call: () -> Unit): Boolean {
        sessionSaves.startSession()
        call()
        return sessionSaves.savedThisSession()
    }

    private fun assertEveryMethodPlaced(
        type: Class<*>,
        writes: Map<String, *>,
        others: Map<String, *>
    ) {
        assertEquals(
            type.simpleName,
            type.methods.map { it.name }.toSortedSet(),
            (writes.keys + others.keys).toSortedSet()
        )
    }

    @Test
    fun `Every method of the four datasources is placed as a save or not`() {
        assertEveryMethodPlaced(AttackDataSource::class.java, attackWrites, attackOthers)
        assertEveryMethodPlaced(
            MedicationDataSource::class.java,
            medicationWrites,
            medicationOthers
        )
        assertEveryMethodPlaced(DayMarkDataSource::class.java, dayMarkWrites, dayMarkOthers)
        assertEveryMethodPlaced(BackupDataSource::class.java, backupWrites, backupOthers)
    }

    @Test
    fun `Every diary write, restore and import that succeeds reports a save`() {
        (attackWrites + medicationWrites + dayMarkWrites + backupWrites).forEach { (name, call) ->
            assertTrue(name, reports(call))
        }
    }

    @Test
    fun `Reads, the start-up purge, medications, the overuse mark and Delete all report nothing`() {
        (attackOthers + medicationOthers + dayMarkOthers + backupOthers).forEach { (name, call) ->
            assertFalse(name, reports(call))
        }
    }

    @Test
    fun `Given a write fails then it reports nothing and the failure goes on`() {
        doThrow(DatabaseDataException()).whenever(attackDelegate).end(any(), any())
        doThrow(DatabaseDataException()).whenever(medicationDelegate)
            .addIntake(any(), anyOrNull(), any(), any(), anyOrNull())
        doThrow(DatabaseDataException()).whenever(dayMarkDelegate).setPeriod(any(), any())
        doThrow(DatabaseDataException()).whenever(backupDelegate).replaceAll(any())

        listOf(
            attackWrites.getValue("end"),
            medicationWrites.getValue("addIntake"),
            dayMarkWrites.getValue("setPeriod"),
            backupWrites.getValue("replaceAll")
        ).forEach { call ->
            sessionSaves.startSession()
            assertThrows(DatabaseDataException::class.java) { call() }
            assertFalse(sessionSaves.savedThisSession())
        }
    }

    @Test
    fun `A write passes its answer through unchanged`() {
        val started = AttackStartDataModel.Started(mock<AttackDataModel>())
        val created = CreateEndedDataModel.Created("a")
        val added: AddedRecordsDataModel = mock()
        given(attackDelegate.startIfNoneInProgress(AT, "UTC")).willReturn(started)
        given(attackDelegate.createEnded(AT, "UTC", AT)).willReturn(created)
        given(attackDelegate.reopen("a")).willReturn(ReopenDataModel.NotPossible)
        given(attackDelegate.restore("a")).willReturn(RestoreDataModel.Restored)
        given(medicationDelegate.addIntake("m", null, AT, "UTC", null)).willReturn("intake")
        given(backupDelegate.add(records)).willReturn(added)

        assertEquals(started, attacks.startIfNoneInProgress(AT, "UTC"))
        assertEquals(created, attacks.createEnded(AT, "UTC", AT))
        assertEquals(ReopenDataModel.NotPossible, attacks.reopen("a"))
        assertEquals(RestoreDataModel.Restored, attacks.restore("a"))
        assertEquals("intake", medications.addIntake("m", null, AT, "UTC", null))
        assertEquals(added, backups.add(records))
    }
}
