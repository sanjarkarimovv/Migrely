package com.migrely.app.datasource.backupfile.datasource

import com.migrely.app.datasource.attack.mapper.AttackTagLocalMapper
import com.migrely.app.datasource.backup.model.BackupCustomTagDataModel
import com.migrely.app.datasource.backup.model.BackupRecordsDataModel
import com.migrely.app.datasource.backupfile.RECORDS
import com.migrely.app.datasource.backupfile.mapper.BackupFileMapper
import com.migrely.app.datasource.backupfile.model.AutomaticCopyDataModel
import com.migrely.app.datasource.backupfile.model.BackupDecodedDataModel
import com.migrely.app.datasource.backupfile.validator.BackupRecordsValidator
import com.migrely.app.datasource.medication.mapper.MedicationLocalMapper
import com.migrely.app.datasource.tag.mapper.CustomTagLocalMapper
import com.migrely.app.datasource.tag.model.CustomTagKindDataModel
import java.io.File
import java.time.Instant
import org.junit.Assert.assertArrayEquals
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.rules.TemporaryFolder

private val EXPORTED_AT = Instant.parse("2026-10-25T08:00:00Z")
private val EMPTY_RECORDS =
    BackupRecordsDataModel(emptyList(), emptyList(), emptyList(), emptyList(), emptyList())

class BackupFileDataSourceImplTest {
    @get:Rule
    val folder = TemporaryFolder()

    private val classUnderTest by lazy {
        BackupFileDataSourceImpl(
            folder.root,
            BackupFileMapper(
                AttackTagLocalMapper(),
                CustomTagLocalMapper(),
                MedicationLocalMapper()
            ),
            BackupRecordsValidator()
        )
    }

    private fun backupText(records: BackupRecordsDataModel = RECORDS) =
        classUnderTest.encode(records, EXPORTED_AT)

    @Test
    fun `When a backup is written and read back then every record is as it was`() {
        val text = classUnderTest.encode(RECORDS, EXPORTED_AT)

        assertTrue(text.contains("\"format\":\"migrely-backup\""))
        assertTrue(text.contains("\"schemaVersion\":7"))
        assertTrue(text.contains("\"doctorVisits\":[{\"id\":\"v1\",\"date\":\"2026-08-20\"}"))
        // A visit reminder's shown state is device state, never part of a backup (BRD D168).
        assertFalse(text.contains("reminded"))
        assertTrue(text.contains("\"exportedAt\":\"2026-10-25T08:00:00Z\""))
        assertEquals(BackupDecodedDataModel.Records(RECORDS, 7), classUnderTest.decode(text))
    }

    /**
     * Names in the new Uzbek letters, the 1995 sign U+02BB, ’ and an NFD ö (o + U+0308) come back as typed: decoded
     * equal, and encoded again to the same UTF-8 bytes, so nothing normalises or rewrites them (EC-L10N-96).
     */
    @Test
    fun `Given Uzbek names in any letters when written and read back then the same bytes`() {
        val made = Instant.parse("2026-10-20T04:00:00Z")
        val names = listOf(
            "\u00D6zbek \u00C7oyi",
            "\u011Eo\u015Ft",
            "Ça\u2019y",
            "O\u02BBzbek",
            "O\u0308zbek"
        )
        val records = RECORDS.copy(
            customTags = names.mapIndexed { index, name ->
                val kind = CustomTagKindDataModel.Trigger
                BackupCustomTagDataModel("u$index", kind, name, false, made)
            },
            medications = RECORDS.medications.map { it.copy(name = it.name + " " + names.last()) }
        )

        val bytes = classUnderTest.encode(records, EXPORTED_AT).toByteArray(Charsets.UTF_8)
        val decoded = classUnderTest.decode(String(bytes, Charsets.UTF_8))

        assertEquals(BackupDecodedDataModel.Records(records, 7), decoded)
        val read = (decoded as BackupDecodedDataModel.Records).records
        val again = classUnderTest.encode(read, EXPORTED_AT)
        assertArrayEquals(bytes, again.toByteArray(Charsets.UTF_8))
        assertTrue(String(bytes, Charsets.UTF_8).contains("O\u0308zbek"))
    }

    @Test
    fun `Given a byte-order mark when reading then it is ignored`() {
        val text = Char(0xFEFF) + classUnderTest.encode(RECORDS, EXPORTED_AT)

        assertEquals(BackupDecodedDataModel.Records(RECORDS, 7), classUnderTest.decode(text))
    }

    @Test
    fun `Given text that is not a Migrely backup when reading then not a backup`() {
        listOf(
            "",
            "hello",
            "[1, 2]",
            "{\"format\":\"other\",\"schemaVersion\":1}",
            "{\"schemaVersion\":6}",
            "{\"format\":\"migrely-backup\"}",
            "{\"format\":\"migrely-backup\",\"schemaVersion\":0,\"exportedAt\":\"x\"}",
            "{\"format\":\"migrely-backup\",\"schemaVersion\":6}",
            "{\"format\":\"migrely-backup\",\"schemaVersion\":\"six\",\"exportedAt\":\"x\"}"
        ).forEach {
            assertEquals(it, BackupDecodedDataModel.NotABackup, classUnderTest.decode(it))
        }
    }

    @Test
    fun `Given a newer version wrote it when reading then newer, whatever it holds`() {
        assertEquals(
            BackupDecodedDataModel.Newer,
            classUnderTest.decode(
                "{\"format\":\"migrely-backup\",\"schemaVersion\":8,\"attacks\":{\"new\":true}}"
            )
        )
    }

    @Test
    fun `Given an older backup without newer fields when reading then they take defaults`() {
        val text = """
            {"format":"migrely-backup","schemaVersion":4,"exportedAt":"2026-01-01T00:00:00Z",
             "attacks":[{"id":"a","startEpochMillis":1000,"startZoneId":"Asia/Tashkent",
               "createdEpochMillis":1000,"updatedEpochMillis":1000}],
             "medications":[{"id":"m","name":" Ibuprofen ","kind":"ACUTE",
               "createdEpochMillis":1,"updatedEpochMillis":1}],
             "intakes":[{"id":"i","medicationId":"m","takenEpochMillis":5,"takenZoneId":"UTC",
               "createdEpochMillis":5}],
             "unknownField":1}
        """.trimIndent()

        val decoded = classUnderTest.decode(text) as BackupDecodedDataModel.Records

        assertEquals(4, decoded.schemaVersion)
        val attack = decoded.records.attacks.single()
        assertEquals(null, attack.end)
        assertEquals(emptyList<Any>(), attack.tags)
        assertEquals(null, attack.functionalImpact)
        assertEquals("Ibuprofen", decoded.records.medications.single().name)
        assertEquals(null, decoded.records.intakes.single().effect)
        assertEquals(emptyList<Any>(), decoded.records.dayMarks)
        assertEquals(emptyList<Any>(), decoded.records.doctorVisits)
    }

    @Test
    fun `Given a schema 6 backup when reading then it imports with no visit`() {
        val text = """
            {"format":"migrely-backup","schemaVersion":6,"exportedAt":"2026-11-01T00:00:00Z",
             "attacks":[{"id":"a","startEpochMillis":1000,"startZoneId":"Asia/Tashkent",
               "endEpochMillis":5000,"createdEpochMillis":1000,"updatedEpochMillis":5000}],
             "dayMarks":[{"date":"2026-10-20","painFree":true,"updatedEpochMillis":1}]}
        """.trimIndent()

        val decoded = classUnderTest.decode(text) as BackupDecodedDataModel.Records

        assertEquals(6, decoded.schemaVersion)
        assertEquals(1, decoded.records.attacks.size)
        assertEquals(emptyList<Any>(), decoded.records.doctorVisits)
    }

    @Test
    fun `Given a value this version cannot store when reading then not a backup`() {
        val text = classUnderTest.encode(RECORDS, EXPORTED_AT)
        listOf(
            "\"key\":\"nausea\"" to "\"key\":\"sneezing\"",
            "\"startZoneId\":\"Asia/Tashkent\"" to "\"startZoneId\":\"Mars/Base\"",
            "\"date\":\"2026-10-18\"" to "\"date\":\"18.10.2026\"",
            "\"kind\":\"ACUTE\"" to "\"kind\":\"RESCUE\"",
            "\"effect\":\"A_LOT\"" to "\"effect\":\"SOMEWHAT\"",
            "\"medicationId\":\"m1\"" to "\"medicationId\":\"missing\"",
            "\"date\":\"2026-11-20\"" to "\"date\":\"20.11.2026\"",
            "\"date\":\"2026-11-20\"" to "\"date\":\"2026-08-20\""
        ).forEach { (from, to) ->
            assertTrue(from, text.contains(from))
            assertEquals(
                to,
                BackupDecodedDataModel.NotABackup,
                classUnderTest.decode(text.replaceFirst(from, to))
            )
        }
    }

    @Test
    fun `When automatic backups are saved then the newest three stay and none is partial`() {
        (1..5).forEach {
            classUnderTest.saveAutomatic("backup $it", Instant.ofEpochMilli(it * 1_000L))
        }

        val names = File(folder.root, "backups").list().orEmpty().sorted()
        assertEquals(
            listOf("migrely-auto-3000.json", "migrely-auto-4000.json", "migrely-auto-5000.json"),
            names
        )
        assertEquals("backup 5", File(folder.root, "backups/migrely-auto-5000.json").readText())
    }

    @Test
    fun `Given the clock moved back when a copy is saved then that copy stays`() {
        (3..5).forEach {
            classUnderTest.saveAutomatic("backup $it", Instant.ofEpochMilli(it * 1_000L))
        }

        classUnderTest.saveAutomatic("after the clock moved back", Instant.ofEpochMilli(1_000L))

        assertEquals(
            listOf("migrely-auto-1000.json", "migrely-auto-4000.json", "migrely-auto-5000.json"),
            File(folder.root, "backups").list().orEmpty().sorted()
        )
    }

    @Test
    fun `Given no automatic backup then there is no newest one`() {
        assertNull(classUnderTest.newestAutomatic())

        File(folder.root, "backups/notes.txt").apply { parentFile?.mkdirs() }.writeText("x")
        assertNull(classUnderTest.newestAutomatic())
    }

    @Test
    fun `When asked for the newest automatic backup then its time and records`() {
        listOf(4_000L, 9_000L, 6_000L).forEach {
            classUnderTest.saveAutomatic(backupText(), Instant.ofEpochMilli(it))
        }

        assertEquals(
            AutomaticCopyDataModel(Instant.ofEpochMilli(9_000L), RECORDS),
            classUnderTest.newestAutomatic()
        )
    }

    @Test
    fun `Given the newest copies cannot be read or restored then the newest that can`() {
        classUnderTest.saveAutomatic(backupText(), Instant.ofEpochMilli(4_000L))
        // Written directly, so saving does not prune the good copy: a folder where a file should be, which cannot be
        // read, a damaged file, and one from a newer version.
        File(folder.root, "backups/migrely-auto-9000.json").mkdirs()
        File(folder.root, "backups/migrely-auto-8000.json").writeText("damaged")
        File(folder.root, "backups/migrely-auto-7000.json")
            .writeText("{\"format\":\"migrely-backup\",\"schemaVersion\":99}")

        assertEquals(
            AutomaticCopyDataModel(Instant.ofEpochMilli(4_000L), RECORDS),
            classUnderTest.newestAutomatic()
        )
    }

    @Test
    fun `When asked for the copy made at a time then exactly that one, or none`() {
        classUnderTest.saveAutomatic(backupText(), Instant.ofEpochMilli(4_000L))
        classUnderTest.saveAutomatic(backupText(EMPTY_RECORDS), Instant.ofEpochMilli(9_000L))
        File(folder.root, "backups/migrely-auto-6000.json").writeText("damaged")

        assertEquals(
            AutomaticCopyDataModel(Instant.ofEpochMilli(4_000L), RECORDS),
            classUnderTest.automatic(Instant.ofEpochMilli(4_000L))
        )
        assertNull(classUnderTest.automatic(Instant.ofEpochMilli(6_000L)))
        assertNull(classUnderTest.automatic(Instant.ofEpochMilli(5_000L)))
    }

    @Test
    fun `When deleting every automatic backup then none is left, and again is fine`() {
        (1..3).forEach { classUnderTest.saveAutomatic(backupText(), Instant.ofEpochMilli(it * 1L)) }

        classUnderTest.deleteAll()
        classUnderTest.deleteAll()

        assertFalse(File(folder.root, "backups").exists())
        assertNull(classUnderTest.newestAutomatic())
    }

    @Test
    fun `The schema version is the database's latest`() {
        val latest = File(
            "schemas/com.migrely.app.datasource.database.MigrelyDatabase"
        ).list().orEmpty()
            .mapNotNull { it.removeSuffix(".json").toIntOrNull() }
            .max()

        assertEquals(latest, BACKUP_SCHEMA_VERSION)
    }

    @Test
    fun `Given nothing on the phone when written and read then an empty backup`() {
        val empty =
            BackupRecordsDataModel(emptyList(), emptyList(), emptyList(), emptyList(), emptyList())

        assertEquals(
            BackupDecodedDataModel.Records(empty, 7),
            classUnderTest.decode(classUnderTest.encode(empty, EXPORTED_AT))
        )
    }
}
