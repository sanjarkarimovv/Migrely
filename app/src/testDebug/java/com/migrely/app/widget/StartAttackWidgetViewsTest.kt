package com.migrely.app.widget

import android.app.Application
import android.app.PendingIntent
import android.content.ComponentName
import android.content.Intent
import android.util.TypedValue
import android.view.View
import android.widget.Button
import android.widget.FrameLayout
import android.widget.TextView
import com.migrely.app.ACTION_START_ATTACK
import com.migrely.app.MainActivity
import com.migrely.app.R
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.RuntimeEnvironment
import org.robolectric.Shadows.shadowOf
import org.robolectric.annotation.Config
import org.robolectric.annotation.GraphicsMode

/**
 * The "Migraine started" widget (BRD D316, design D2, D5, ux W4, W6): one Button named by the label that sends the
 * launcher shortcut's intent, and the label whole at the largest size that fits, or hidden. Real text measurement
 * (native graphics), on an xxhdpi phone at 100% font.
 *
 * SDK 35: Robolectric's Android 16 sandbox needs a JDK internals export.
 */
@RunWith(RobolectricTestRunner::class)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
@Config(sdk = [35], application = Application::class, qualifiers = "en-rUS-xxhdpi")
class StartAttackWidgetViewsTest {
    private val context: Application = RuntimeEnvironment.getApplication()

    private fun shown(widthDp: Float, heightDp: Float): View =
        StartAttackWidgetViews(context).forSize(widthDp, heightDp)
            .apply(context, FrameLayout(context))

    private fun View.label(): TextView = findViewById(R.id.widget_label)

    private fun View.button(): Button = findViewById(R.id.widget_button)

    private fun sp(value: Float) = TypedValue.applyDimension(
        TypedValue.COMPLEX_UNIT_SP,
        value,
        context.resources.displayMetrics
    )

    @Test
    fun `Given a 3x1 widget then the English label shows whole at 18 sp`() {
        val label = shown(180f, 72f).label()

        assertEquals(View.VISIBLE, label.visibility)
        assertEquals("Migraine started", label.text.toString())
        assertEquals(sp(18f), label.textSize, 0.01f)
    }

    @Test
    fun `Given a 1x1 widget then only the mark shows`() {
        assertEquals(View.GONE, shown(70f, 72f).label().visibility)
    }

    @Test
    fun `Given a 1x1 widget then the Button still has the full name`() {
        assertEquals("Migraine started", shown(70f, 72f).button().contentDescription)
    }

    @Test
    @Config(qualifiers = "de-rDE-xxhdpi")
    fun `Given German then the Button and the label say Migraene beginnt`() {
        val widget = shown(180f, 72f)

        assertEquals("Migräne beginnt", widget.button().contentDescription)
        assertEquals("Migräne beginnt", widget.label().text.toString())
    }

    /** TalkBack reads one node: the content under the Button is hidden from it (ux W6). */
    @Test
    fun `Then the mark and the label are hidden from accessibility`() {
        val content = shown(180f, 72f).findViewById<View>(R.id.widget_content)

        assertEquals(
            View.IMPORTANT_FOR_ACCESSIBILITY_NO_HIDE_DESCENDANTS,
            content.importantForAccessibility
        )
    }

    @Test
    fun `When the Button is tapped then MainActivity gets the shortcut's intent`() {
        shown(180f, 72f).button().performClick()

        val started = requireNotNull(shadowOf(context).nextStartedActivity)
        assertEquals(ACTION_START_ATTACK, started.action)
        assertEquals(ComponentName(context, MainActivity::class.java), started.component)
        assertEquals(
            Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK,
            started.flags and (Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK)
        )
    }

    @Test
    fun `Then the tap's PendingIntent is immutable`() {
        StartAttackWidgetViews(context).forSize(180f, 72f)

        val pendingIntent = PendingIntent.getActivity(
            context,
            0,
            Intent(ACTION_START_ATTACK).setClass(context, MainActivity::class.java),
            PendingIntent.FLAG_NO_CREATE or PendingIntent.FLAG_IMMUTABLE
        )
        assertNotNull(pendingIntent)
        assertTrue(shadowOf(pendingIntent).flags and PendingIntent.FLAG_IMMUTABLE != 0)
        assertTrue(shadowOf(pendingIntent).isActivity)
    }
}
