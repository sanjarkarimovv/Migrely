package com.migrely.app.l10n

import java.io.File
import org.junit.Assert.assertEquals
import org.junit.Test

private const val CALLERS = "app/src/test/resources/l10n/uz/converter-callers.txt"
private const val CONVERTER =
    "designsystem/src/main/java/com/migrely/app/designsystem/format/UzbekLetters.kt"
private val CALL = Regex("""\bUzbekLetters(\.|::)\w|\bdateForScreen\(""")
private val COMMENT = Regex("""^\s*(//|\*|/\*)""")

/**
 * Uzbek's letter converter rewrites Android's date text only, never what the user typed (BRD D312 (4), EC-L10N-92):
 * every source file that calls it is on a reviewed list with what it passes. A new caller is red here until someone
 * checks that it hands the converter Android's text and lists it.
 */
class UzbekConverterCallersTest {
    private val root: File = generateSequence(File("").absoluteFile) { it.parentFile }
        .first { File(it, "settings.gradle.kts").isFile }

    private val listed: Set<String> = File(root, CALLERS).readLines()
        .filter { it.isNotBlank() && !it.startsWith("#") }
        .map { it.substringBefore('\t') }
        .toSet()

    private val callers: Set<String> = root.walkTopDown()
        .onEnter { it.name !in setOf("build", ".git", ".gradle", "node_modules", "website", "ios") }
        .filter {
            it.isFile && it.extension == "kt" &&
                "${File.separator}src${File.separator}main${File.separator}" in it.path
        }
        .map { it.relativeTo(root).invariantSeparatorsPath }
        .filter { it != CONVERTER }
        .filter { path ->
            File(root, path).useLines { lines ->
                lines.any {
                    !COMMENT.containsMatchIn(it) &&
                        CALL.containsMatchIn(it)
                }
            }
        }
        .toSet()

    @Test
    fun `Only reviewed files call the Uzbek letter converter`() {
        assertEquals("Callers not on $CALLERS", emptySet<String>(), callers - listed)
    }

    @Test
    fun `Every reviewed caller still calls it`() {
        assertEquals(
            "Listed in $CALLERS but no longer a caller",
            emptySet<String>(),
            listed - callers
        )
    }
}
