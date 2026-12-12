package com.migrely.app.widget

import android.graphics.Typeface
import android.text.Layout
import android.text.StaticLayout
import android.text.TextPaint
import android.util.DisplayMetrics
import android.util.TypedValue

/**
 * Measures the label as the widget's `TextView` lays it out (ux W4): `sans-serif-medium`, simple line breaks, no
 * hyphenation, at most [WidgetRoom.MAX_LINES] lines. A word wider than the room would be broken inside, so it does not
 * fit. Sizes in sp follow the phone's font scale, Android 14's non-linear scaling included.
 */
class StaticLayoutLabelMeasure(private val metrics: DisplayMetrics) : LabelMeasure {
    override fun fits(text: String, sizeSp: Float, widthDp: Float, heightDp: Float): Boolean {
        val paint = TextPaint(TextPaint.ANTI_ALIAS_FLAG).apply {
            typeface = LABEL_TYPEFACE
            textSize = TypedValue.applyDimension(TypedValue.COMPLEX_UNIT_SP, sizeSp, metrics)
        }
        // The pixels the layout gives the text, rounded down as a view's measured width is.
        val widthPx = px(widthDp).toInt()
        val heightPx = px(heightDp)
        if (widthPx <= 0 || text.split(WHITESPACE).any { paint.measureText(it) > widthPx }) {
            return false
        }
        val layout = StaticLayout.Builder.obtain(text, 0, text.length, paint, widthPx)
            .setAlignment(Layout.Alignment.ALIGN_NORMAL)
            // The builder breaks lines simply by default, as the layout's TextView does.
            .setHyphenationFrequency(Layout.HYPHENATION_FREQUENCY_NONE)
            .setIncludePad(true)
            .build()
        return layout.lineCount <= WidgetRoom.MAX_LINES && layout.height <= heightPx
    }

    private fun px(dp: Float) = TypedValue.applyDimension(TypedValue.COMPLEX_UNIT_DIP, dp, metrics)

    companion object {
        /** The label's font in `layout/widget_start_attack.xml`. */
        val LABEL_TYPEFACE: Typeface = Typeface.create("sans-serif-medium", Typeface.NORMAL)

        private val WHITESPACE = Regex("\\s+")
    }
}
