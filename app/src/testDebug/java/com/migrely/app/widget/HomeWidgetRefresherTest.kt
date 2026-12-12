package com.migrely.app.widget

import android.app.Application
import android.appwidget.AppWidgetManager
import android.content.ComponentName
import android.os.Bundle
import android.view.View
import android.widget.Button
import android.widget.TextView
import com.migrely.app.R
import com.migrely.app.locale.FormattingLocales
import com.migrely.app.locale.PhoneLanguages
import org.junit.Assert.assertEquals
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.RuntimeEnvironment
import org.robolectric.Shadows.shadowOf
import org.robolectric.annotation.Config
import org.robolectric.annotation.GraphicsMode

/**
 * Every widget follows the app's language (BRD D310, D316, design D4, EC-WID-15). Android 11, where the language
 * picked in Migrely is the app's own setting; an English phone.
 */
@RunWith(RobolectricTestRunner::class)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
@Config(sdk = [30], application = Application::class, qualifiers = "en-rUS-xxhdpi")
class HomeWidgetRefresherTest {
    private val context: Application = RuntimeEnvironment.getApplication()
    private val manager = AppWidgetManager.getInstance(context)
    private var picked: String? = null
    private val classUnderTest = HomeWidgetRefresher(
        context,
        FormattingLocales(phoneLanguages = { PhoneLanguages.of(it) { picked } })
    )

    private fun addWidget(id: Int) {
        shadowOf(manager).bindAppWidgetId(
            id,
            ComponentName(context, StartAttackWidgetProvider::class.java)
        )
        manager.updateAppWidgetOptions(
            id,
            Bundle().apply {
                putInt(AppWidgetManager.OPTION_APPWIDGET_MIN_WIDTH, 180)
                putInt(AppWidgetManager.OPTION_APPWIDGET_MIN_HEIGHT, 72)
            }
        )
    }

    private fun widget(id: Int): View = shadowOf(manager).getViewFor(id)

    @Test
    fun `Given two widgets when Deutsch is picked then both read Migraene beginnt`() {
        addWidget(1)
        addWidget(2)
        classUnderTest.refreshAll()
        assertEquals("Migraine started", widget(1).findViewById<TextView>(R.id.widget_label).text)

        picked = "de"
        classUnderTest.refreshAll()

        listOf(1, 2).forEach { id ->
            assertEquals(
                "Migräne beginnt",
                widget(id).findViewById<TextView>(R.id.widget_label).text
            )
            assertEquals(
                "Migräne beginnt",
                widget(id).findViewById<Button>(R.id.widget_button).contentDescription
            )
        }
    }

    @Test
    fun `Given no widget when refreshed then nothing happens`() {
        classUnderTest.refreshAll()

        assertEquals(
            0,
            manager.getAppWidgetIds(
                ComponentName(context, StartAttackWidgetProvider::class.java)
            ).size
        )
    }
}
