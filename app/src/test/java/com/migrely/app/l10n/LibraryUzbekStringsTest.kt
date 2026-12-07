package com.migrely.app.l10n

import java.io.File
import javax.xml.parsers.DocumentBuilderFactory
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import org.w3c.dom.Element

// The release build's merged Uzbek values: the app's, its overrides and every library's (`mergeReleaseResources`).
private const val MERGED_UZBEK =
    "app/build/intermediates/merged-not-compiled-resources/release/values-uz/values-uz.xml"
private const val OVERRIDES = "app/src/main/res/values-uz/library_overrides.xml"
private const val EXCEPTIONS = "app/src/test/resources/l10n/uz/library-exceptions.txt"

// The 1995 spelling: sh or ch, or o or g with an apostrophe sign, U+02BC included (the sweep's rule, design D11).
private val OLD_LETTERS = Regex("""[SsCc][Hh]|[OoGg][ʻ‘'’`ʼ]""")

/**
 * Android and its libraries ship Uzbek in the 1995 spelling ("Oʻchiq", "Yopish"), and an app resource of the same name
 * wins over a library's, so `values-uz/library_overrides.xml` gives each such string in the new alphabet (BRD D312
 * (17) (a), EC-L10N-89, design D11). A library update that brings a new string in the old letters fails the gate here.
 * The app's own strings are judged by [LocalizationCompletenessTest]; this test reads only the names they do not use.
 */
class LibraryUzbekStringsTest {
    private val root: File = generateSequence(File("").absoluteFile) { it.parentFile }
        .first { File(it, "settings.gradle.kts").isFile }

    private val ownNames: Set<String> = root.walkTopDown()
        .onEnter { it.name !in setOf("build", ".git", ".gradle", "node_modules", "website") }
        .filter { it.path.endsWith("values-uz${File.separator}strings.xml") }
        .flatMap { names(it).asSequence() }
        .toSet()

    private val exceptions: Set<String> = File(root, EXCEPTIONS).readLines()
        .map(String::trim)
        .filter { it.isNotEmpty() && !it.startsWith("#") }
        .map { it.substringBefore('\t') }
        .toSet()

    private fun merged(): Map<String, String> {
        val file = File(root, MERGED_UZBEK)
        assertTrue("$MERGED_UZBEK is missing: run :app:mergeReleaseResources", file.isFile)
        return values(file)
    }

    @Test
    fun `No library string the app shows in Uzbek keeps an old letter unless reviewed`() {
        val old = merged().filterKeys { it.substringBefore('#') !in ownNames }
            .filter { (name, value) -> OLD_LETTERS.containsMatchIn(value) && name !in exceptions }
            .map { (name, value) -> "$name: \"$value\" (add it to $OVERRIDES)" }

        assertEquals(emptyList<String>(), old)
    }

    @Test
    fun `Every override replaces a library string, and no reviewed exception is stale`() {
        val merged = merged().keys.map { it.substringBefore('#') }.toSet()
        val overrides = names(File(root, OVERRIDES))
        val own = overrides.filter { it in ownNames }.map { "$it is the app's own string" }
        val gone = overrides.filter { it !in merged }.map { "$it is no longer in any library" }
        val stale = exceptions.filter { it !in merged }.map { "$it (exception) is in no library" }
        val problems = own + gone + stale

        assertEquals(emptyList<String>(), problems)
    }
}

/** The names of a values file's strings and plurals. */
private fun names(file: File): Set<String> = elements(file).map { it.getAttribute("name") }.toSet()

/** A values file's strings, and each plural form as "name#quantity", as written in the file. */
private fun values(file: File): Map<String, String> = elements(file).flatMap { element ->
    val name = element.getAttribute("name")
    when (element.tagName) {
        "string" -> listOf(name to element.textContent)
        "plurals" -> children(element).map {
            "$name#${it.getAttribute("quantity")}" to
                it.textContent
        }
        else -> emptyList()
    }
}.toMap()

private fun elements(file: File): List<Element> =
    children(DocumentBuilderFactory.newInstance().newDocumentBuilder().parse(file).documentElement)

private fun children(parent: Element): List<Element> =
    (0 until parent.childNodes.length).mapNotNull { parent.childNodes.item(it) as? Element }
