package com.migrely.app.widget

/** Whether a text fits whole, never cut or broken inside a word, in a box of the given size. */
fun interface LabelMeasure {
    fun fits(text: String, sizeSp: Float, widthDp: Float, heightDp: Float): Boolean
}

/**
 * The size of the "Migraine started" widget's label (design D5, ux W4): the largest of [LABEL_SIZES_SP] that fits whole
 * in the room the widget's padding, mark and gap leave, or null, and the mark shows alone. The room's numbers are those
 * of `layout/widget_start_attack.xml`.
 */
class LabelSizePicker(private val measure: LabelMeasure) {
    fun sizeSp(text: String, widgetWidthDp: Float, widgetHeightDp: Float): Float? {
        val widthDp = widgetWidthDp - 2 * WidgetRoom.PADDING_HORIZONTAL_DP - WidgetRoom.MARK_DP -
            WidgetRoom.GAP_DP
        val heightDp = widgetHeightDp - 2 * WidgetRoom.PADDING_VERTICAL_DP
        if (widthDp <= 0f || heightDp <= 0f) return null
        return LABEL_SIZES_SP.firstOrNull { measure.fits(text, it, widthDp, heightDp) }
    }

    private companion object {
        /** Largest first; 13 sp is the floor (ux W4). */
        val LABEL_SIZES_SP = listOf(18f, 16f, 14f, 13f)
    }
}

/** The widget layout's dimensions in dp, as `res/values/dimens.xml` declares them (ux W2). */
object WidgetRoom {
    const val PADDING_HORIZONTAL_DP = 10f
    const val PADDING_VERTICAL_DP = 8f
    const val MARK_DP = 32f
    const val GAP_DP = 8f

    /** At most two lines (ux W4). */
    const val MAX_LINES = 2
}
