package com.migrely.app.backup

import com.migrely.app.datasource.preferences.datasource.PreferencesDataSourceImpl
import java.io.File
import javax.xml.parsers.DocumentBuilderFactory
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import org.w3c.dom.Element

private const val SHARED_PREFERENCES = "sharedpref"
private const val DATABASE = "database"
private const val BACKUP_RULES = "backup_rules.xml"
private const val ANDROID_8 = "xml"
private const val ANDROID_9_TO_11 = "xml-v28"
private const val CLOUD_ENCRYPTED = "clientSideEncryption"
private const val DEVICE_TRANSFER = "deviceToDeviceTransfer"

/** Google datatransport's database of the Play Billing library's usage logs (review M12). */
private val BILLING_LOGS = listOf("", "-journal", "-wal", "-shm")
    .map { "com.google.android.datatransport.events$it" }

/**
 * The premium entitlement is never backed up or moved to a new phone (BRD D115): a purchase belongs
 * to a Google account, and a new install asks Google Play for the account signed in there.
 */
class BackupRulesTest {
    private val entitlementFile = PreferencesDataSourceImpl.ENTITLEMENT_FILE + ".xml"

    private fun rules(name: String, folder: String = "xml"): Element = DocumentBuilderFactory
        .newInstance()
        .apply { isNamespaceAware = true }
        .newDocumentBuilder()
        .parse(File("src/main/res/$folder/$name"))
        .documentElement

    /** The Android 8 file (xml/) and the Android 9 to 11 file (xml-v28/), as the manifest resolves them. */
    private fun bothBackupRules() =
        listOf(ANDROID_8, ANDROID_9_TO_11).map { folder -> rules(BACKUP_RULES, folder) }

    private fun Element.rows(tag: String) = children(tag)
        .map { it.getAttribute("domain") to it.getAttribute("path") }

    private fun Element.children(tag: String): List<Element> =
        (0 until childNodes.length).map(childNodes::item).filterIsInstance<Element>()
            .filter { it.tagName == tag }

    private fun Element.excludesEntitlement() = children("exclude").any {
        it.getAttribute("domain") == SHARED_PREFERENCES &&
            it.getAttribute("path") == entitlementFile
    }

    @Test
    fun `Given Android 11 and older then each preferences include has the entitlement's exclude`() {
        bothBackupRules().forEach { content ->
            val includes = content.children("include")
                .filter { it.getAttribute("domain") == SHARED_PREFERENCES }
            val excludes = content.children("exclude").filter {
                it.getAttribute("domain") == SHARED_PREFERENCES &&
                    it.getAttribute("path") == entitlementFile
            }

            assertTrue(includes.isNotEmpty())
            assertEquals(includes.size, excludes.size)
        }
    }

    /** Android 8's parser takes only domain and path and drops the whole file otherwise (#349). */
    @Test
    fun `Given Android 8 then every rule has only a domain and a path`() {
        val content = rules(BACKUP_RULES, ANDROID_8)

        listOf("include", "exclude").flatMap { content.children(it) }.forEach { rule ->
            val names = (0 until rule.attributes.length).map { rule.attributes.item(it).localName }
            assertEquals(rule.getAttribute("path"), setOf("domain", "path"), names.toSet())
        }
    }

    @Test
    fun `Given Android 8 then it keeps and leaves out what Android 9 to 11 does`() {
        val (android8, newer) = bothBackupRules()

        assertEquals(newer.rows("include").toSet(), android8.rows("include").toSet())
        assertEquals(newer.rows("exclude").toSet(), android8.rows("exclude").toSet())
    }

    /** From Android 9 each include is written twice: encrypted cloud only, and moving phones (D74). */
    @Test
    fun `Given Android 9 to 11 then each include asks for encryption or a phone move`() {
        val content = rules(BACKUP_RULES, ANDROID_9_TO_11)
        val includes = content.children("include").map {
            val flags = it.getAttribute("requireFlags")
            Triple(it.getAttribute("domain"), it.getAttribute("path"), flags)
        }

        assertEquals(
            listOf(DATABASE, SHARED_PREFERENCES, "file").flatMap { domain ->
                val path = if (domain == "file") "backups/" else "."
                listOf(CLOUD_ENCRYPTED, DEVICE_TRANSFER).map { Triple(domain, path, it) }
            },
            includes
        )
    }

    @Test
    fun `Given Android 12 and later then cloud backup and device transfer leave it out`() {
        val rules = rules("data_extraction_rules.xml")

        listOf("cloud-backup", "device-transfer").forEach { section ->
            val element = rules.children(section).single()
            assertTrue(section, element.excludesEntitlement())
        }
    }

    /**
     * The PDF language (D309) and, on Android 8 to 12, the app language (D310) are kept in the settings file, so
     * every backup rule set carries them like the other settings (privacy policy, data-safety, task 3.4).
     */
    @Test
    fun `Given every rule set then the settings file with both languages is backed up and moved`() {
        val settingsFile = PreferencesDataSourceImpl.FILE + ".xml"
        val extraction = rules("data_extraction_rules.xml")
        val ruleSets = bothBackupRules() +
            listOf("cloud-backup", "device-transfer").map { extraction.children(it).single() }

        ruleSets.forEach { rules ->
            val included = rules.children("include").filter {
                it.getAttribute("domain") ==
                    SHARED_PREFERENCES
            }
                .map { it.getAttribute("path") }
            val excluded = rules.children("exclude").filter {
                it.getAttribute("domain") ==
                    SHARED_PREFERENCES
            }
                .map { it.getAttribute("path") }

            assertTrue("$included", included.any { it == "." || it == settingsFile })
            assertTrue("$excluded", settingsFile !in excluded)
        }
        assertTrue(settingsFile != entitlementFile)
    }

    private fun Element.excludedDatabases() = children("exclude")
        .filter { it.getAttribute("domain") == DATABASE }
        .map { it.getAttribute("path") }

    @Test
    fun `Given Android 11 and older then billing logs are left out beside each database include`() {
        bothBackupRules().forEach { content ->
            val includes = content.children("include")
                .count { it.getAttribute("domain") == DATABASE }

            assertTrue(includes > 0)
            BILLING_LOGS.forEach { file ->
                assertEquals(file, includes, content.excludedDatabases().count { it == file })
            }
        }
    }

    @Test
    fun `Given Android 12 and later then both sections leave the billing logs out`() {
        val rules = rules("data_extraction_rules.xml")

        listOf("cloud-backup", "device-transfer").forEach { section ->
            assertEquals(
                section,
                BILLING_LOGS,
                rules.children(section).single().excludedDatabases()
            )
        }
    }
}
