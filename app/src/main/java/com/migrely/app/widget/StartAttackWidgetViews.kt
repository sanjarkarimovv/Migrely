package com.migrely.app.widget

import android.app.PendingIntent
import android.appwidget.AppWidgetManager
import android.content.Context
import android.content.Intent
import android.os.Build
import android.os.Bundle
import android.util.SizeF
import android.util.TypedValue
import android.view.View
import android.widget.RemoteViews
import androidx.core.os.BundleCompat
import com.migrely.app.ACTION_START_ATTACK
import com.migrely.app.MainActivity
import com.migrely.app.R

/**
 * What the "Migraine started" widget shows (BRD D316, design D2 to D5, ux W4, W6). [context] is in the app's language.
 * Every widget is the same: the mark, the label in the largest size that fits whole or none, and one Button named by
 * the label that sends the launcher shortcut's intent. It reads nothing from the diary, so it never shows or changes
 * with an attack.
 */
class StartAttackWidgetViews(private val context: Context) {
    private val label = context.getString(R.string.shortcut_start_attack)
    private val metrics = context.resources.displayMetrics
    private val labelSizePicker = LabelSizePicker(StaticLayoutLabelMeasure(metrics))
    private val startAttack = startAttackIntent()

    /**
     * On Android 12 and newer, one layout for each size the launcher may show; below it, one for the smallest box the
     * widget gets, its portrait width by its landscape height (ux W4).
     */
    fun forOptions(options: Bundle): RemoteViews {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
            val sizes = BundleCompat.getParcelableArrayList(
                options,
                AppWidgetManager.OPTION_APPWIDGET_SIZES,
                SizeF::class.java
            )
            if (!sizes.isNullOrEmpty()) {
                return RemoteViews(sizes.associateWith { forSize(it.width, it.height) })
            }
        }
        val widthDp = options.getInt(AppWidgetManager.OPTION_APPWIDGET_MIN_WIDTH)
            .takeIf { it > 0 } ?: DEFAULT_WIDTH_DP
        val heightDp = options.getInt(AppWidgetManager.OPTION_APPWIDGET_MIN_HEIGHT)
            .takeIf { it > 0 } ?: DEFAULT_HEIGHT_DP
        return forSize(widthDp.toFloat(), heightDp.toFloat())
    }

    fun forSize(widthDp: Float, heightDp: Float): RemoteViews =
        RemoteViews(context.packageName, R.layout.widget_start_attack).apply {
            setOnClickPendingIntent(R.id.widget_button, startAttack)
            // Set even when the label is hidden: TalkBack always says the full name (ux W6).
            setContentDescription(R.id.widget_button, label)
            setTextViewText(R.id.widget_label, label)
            val sizeSp = labelSizePicker.sizeSp(label, widthDp, heightDp)
            if (sizeSp == null) {
                setViewVisibility(R.id.widget_label, View.GONE)
            } else {
                setViewVisibility(R.id.widget_label, View.VISIBLE)
                // In px, so a later font scale change cannot grow it past what was measured (ux W4).
                setTextViewTextSize(
                    R.id.widget_label,
                    TypedValue.COMPLEX_UNIT_PX,
                    TypedValue.applyDimension(TypedValue.COMPLEX_UNIT_SP, sizeSp, metrics)
                )
            }
        }

    /**
     * The launcher shortcut's intent with the flags the launcher gives the static shortcut (design D2; Pixel launcher on
     * API 36 sends `flg=0x1000c000`: new task, clear task, task on home), so a tap takes the shortcut's tested path in
     * `MainActivity`. One request code: every widget is the same.
     */
    private fun startAttackIntent(): PendingIntent = PendingIntent.getActivity(
        context,
        REQUEST_CODE,
        Intent(ACTION_START_ATTACK)
            .setClass(context, MainActivity::class.java)
            .addFlags(SHORTCUT_FLAGS),
        PendingIntent.FLAG_IMMUTABLE or PendingIntent.FLAG_UPDATE_CURRENT
    )

    companion object {
        const val SHORTCUT_FLAGS = Intent.FLAG_ACTIVITY_NEW_TASK or
            Intent.FLAG_ACTIVITY_CLEAR_TASK or
            Intent.FLAG_ACTIVITY_TASK_ON_HOME

        private const val REQUEST_CODE = 0

        /** `minWidth` and `minHeight` of `xml/start_attack_widget.xml`, for a launcher that gives no size. */
        private const val DEFAULT_WIDTH_DP = 110
        private const val DEFAULT_HEIGHT_DP = 40
    }
}
