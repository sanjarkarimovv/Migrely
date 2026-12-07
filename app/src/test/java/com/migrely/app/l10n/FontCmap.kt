package com.migrely.app.l10n

import java.io.File
import java.nio.ByteBuffer

private const val TABLE_COUNT = 4
private const val TABLE_RECORDS = 12
private const val TABLE_RECORD_SIZE = 16
private const val TAG_SIZE = 4
private const val ENCODING_RECORDS = 4
private const val ENCODING_RECORD_SIZE = 8
private const val SEGMENT_COUNT_X2 = 6
private const val END_CODES = 14
private const val RESERVED_PAD = 2
private const val SEGMENT_MAP = 4
private const val LAST_SEGMENT_END = 0xFFFF
private const val SHORT_MASK = 0xFFFF

/** Unicode subtables in the order Android and fontTools prefer them: Windows Unicode BMP, then Unicode BMP. */
private val PREFERRED_SUBTABLES = listOf(3 to 1, 0 to 3)

/**
 * The code points a TrueType font maps to a glyph, read from its `cmap` table (BRD D312 (4), change
 * add-uzbek-localization design D2), so the gate knows what the brand fonts draw without asking a system font.
 * Figtree and Fraunces carry a segment-mapping subtable (format 4) only; any other font fails loudly here.
 */
internal object FontCmap {
    fun codePoints(font: File): Set<Int> {
        val data = ByteBuffer.wrap(font.readBytes())
        val cmap = tableOffset(data, "cmap")
        val subtables = (0 until data.u16(cmap + 2)).associate { index ->
            val record = cmap + ENCODING_RECORDS + index * ENCODING_RECORD_SIZE
            (data.u16(record) to data.u16(record + 2)) to cmap + data.getInt(record + TAG_SIZE)
        }
        val subtable = PREFERRED_SUBTABLES.firstNotNullOfOrNull { subtables[it] }
            ?: error("${font.name}: no Unicode cmap subtable in ${subtables.keys}")
        check(data.u16(subtable) == SEGMENT_MAP) {
            "${font.name}: cmap format ${data.u16(subtable)}, the gate reads format 4 only"
        }
        return segmentMap(data, subtable)
    }

    private fun tableOffset(data: ByteBuffer, tag: String): Int =
        (0 until data.u16(TABLE_COUNT)).map { TABLE_RECORDS + it * TABLE_RECORD_SIZE }
            .firstOrNull { record ->
                (0 until TAG_SIZE).all { data.get(record + it).toInt().toChar() == tag[it] }
            }
            ?.let { record -> data.getInt(record + 2 * TAG_SIZE) }
            ?: error("no $tag table")

    /** Format 4: segments of code points, each mapped by a delta or through the glyph id array. */
    private fun segmentMap(data: ByteBuffer, table: Int): Set<Int> {
        val segmentsX2 = data.u16(table + SEGMENT_COUNT_X2)
        val ends = table + END_CODES
        val starts = ends + segmentsX2 + RESERVED_PAD
        val deltas = starts + segmentsX2
        val rangeOffsets = deltas + segmentsX2
        return (0 until segmentsX2 step 2).flatMap { segment ->
            val start = data.u16(starts + segment)
            val end = data.u16(ends + segment)
            val delta = data.u16(deltas + segment)
            val rangeOffset = data.u16(rangeOffsets + segment)
            (start..end).filter { codePoint ->
                val glyph = when {
                    codePoint == LAST_SEGMENT_END -> 0
                    rangeOffset == 0 -> (codePoint + delta) and SHORT_MASK
                    else -> data.u16(rangeOffsets + segment + rangeOffset + 2 * (codePoint - start))
                        .let { if (it == 0) 0 else (it + delta) and SHORT_MASK }
                }
                glyph != 0
            }
        }.toSet()
    }

    private fun ByteBuffer.u16(at: Int): Int = getShort(at).toInt() and SHORT_MASK
}
