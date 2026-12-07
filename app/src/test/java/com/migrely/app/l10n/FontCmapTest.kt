package com.migrely.app.l10n

import java.io.File
import org.junit.Assert.assertEquals
import org.junit.Test

private val ROOT: File = generateSequence(File("").absoluteFile) { it.parentFile }
    .first { File(it, "settings.gradle.kts").isFile }
private val FIGTREE = FontCmap.codePoints(File(ROOT, "designsystem/src/main/res/font/figtree.ttf"))
private val FRAUNCES =
    FontCmap.codePoints(File(ROOT, "designsystem/src/main/res/font/fraunces.ttf"))

/**
 * The gate's cmap reader agrees with fontTools 4.60.2 `getBestCmap()` on the brand fonts (change
 * add-uzbek-localization design D2's facts, read 2026-12-07): the same number of code points, and the letters the
 * Uzbek alphabet decision weighs found or missing as there.
 */
class FontCmapTest {
    private fun missing(font: Set<Int>, codePoints: List<Int>) =
        codePoints.filterNot(font::contains).map { "U+%04X".format(it) }

    @Test
    fun `The fonts map as many code points as fontTools reads`() {
        assertEquals(FIGTREE_SIZE, FIGTREE.size)
        assertEquals(FRAUNCES_SIZE, FRAUNCES.size)
    }

    @Test
    fun `Figtree lacks the modifier letters, G and O with their marks`() {
        assertEquals(
            listOf("U+02BB", "U+02BC", "U+01F4", "U+01F5", "U+014E", "U+014F"),
            missing(FIGTREE, listOf(0x02BB, 0x02BC, 0x01F4, 0x01F5, 0x014E, 0x014F))
        )
    }

    @Test
    fun `Fraunces lacks the turned comma and G with acute, and has the rest`() {
        assertEquals(
            listOf("U+02BB", "U+01F4", "U+01F5"),
            missing(FRAUNCES, listOf(0x02BB, 0x02BC, 0x01F4, 0x01F5, 0x014E, 0x014F))
        )
    }

    @Test
    fun `Both fonts have the quotes and the letters of the other candidates`() {
        val candidates = listOf(
            0x2018, 0x2019, 0x0027, 0x015E, 0x015F, 0x00C7, 0x00E7, 0x00D1, 0x00F1, 0x00D3, 0x00F3,
            0x011E, 0x011F, 0x00D6, 0x00F6, 0x014C, 0x014D, 0x014A, 0x014B, 0x0020, 0x00A0
        )

        assertEquals(
            emptyList<String>(),
            missing(FIGTREE, candidates) + missing(FRAUNCES, candidates)
        )
    }

    @Test
    fun `Neither font maps the invisible breaks or the line feed`() {
        assertEquals(
            listOf("U+000A", "U+2060", "U+202F", "U+2011"),
            missing(FIGTREE, listOf(0x000A, 0x2060, 0x202F, 0x2011))
        )
        assertEquals(listOf("U+000A", "U+2060"), missing(FRAUNCES, listOf(0x000A, 0x2060, 0x2010)))
    }

    private companion object {
        const val FIGTREE_SIZE = 391
        const val FRAUNCES_SIZE = 624
    }
}
