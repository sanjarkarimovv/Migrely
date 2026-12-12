package com.migrely.app.widget

import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test

/**
 * The widget's label is shown whole at the largest size that fits, or not at all (design D5, ux W4): 18, 16, 14, then
 * 13 sp, measured in the room the mark and the padding leave.
 */
class LabelSizePickerTest {
    private val asked = mutableListOf<Ask>()

    private data class Ask(val sizeSp: Float, val widthDp: Float, val heightDp: Float)

    private fun picker(fitsFrom: Float?) = LabelSizePicker { _, sizeSp, widthDp, heightDp ->
        asked += Ask(sizeSp, widthDp, heightDp)
        fitsFrom != null && sizeSp <= fitsFrom
    }

    @Test
    fun `Given every size fits then the largest is picked`() {
        assertEquals(18f, picker(fitsFrom = 18f).sizeSp("Migraine started", 250f, 72f))
    }

    @Test
    fun `Given only the floor fits then 13 sp is picked after trying the larger sizes`() {
        val size = picker(fitsFrom = 13f).sizeSp("Migraine started", 150f, 72f)

        assertEquals(13f, size)
        assertEquals(listOf(18f, 16f, 14f, 13f), asked.map { it.sizeSp })
    }

    @Test
    fun `Given nothing fits then there is no label`() {
        assertNull(picker(fitsFrom = null).sizeSp("Migraine started", 70f, 72f))
    }

    /** 20 dp of padding, the 32 dp mark and the 8 dp gap across; 16 dp of padding down (ux W2). */
    @Test
    fun `When measuring then the room is the widget less the padding, the mark and the gap`() {
        picker(fitsFrom = 18f).sizeSp("Migraine started", 180f, 72f)

        assertEquals(Ask(18f, 120f, 56f), asked.single())
    }

    @Test
    fun `Given a widget too small for any room then nothing is measured and there is no label`() {
        assertNull(picker(fitsFrom = 18f).sizeSp("Migraine started", 60f, 72f))
        assertNull(picker(fitsFrom = 18f).sizeSp("Migraine started", 180f, 16f))
        assertEquals(emptyList<Ask>(), asked)
    }
}
