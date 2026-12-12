package com.migrely.app.widget

import android.appwidget.AppWidgetManager
import android.content.ComponentName
import android.content.Context
import com.migrely.app.locale.FormattingLocales

/**
 * Draws every "Migraine started" widget again in the app's language (design D4, BRD D310, EC-WID-15): at each process
 * start, when the app's or the phone's language changes, and for the widgets the launcher asks about. The label's size
 * is measured again too, so a new font scale is applied from then on (ux W4). With no widget it does nothing. It reads
 * nothing from the diary. Off the main thread where it can be: it asks the widget service.
 */
class HomeWidgetRefresher(
    private val context: Context,
    private val formattingLocales: FormattingLocales
) {
    fun refreshAll() {
        val manager = AppWidgetManager.getInstance(context) ?: return
        val ids = manager.getAppWidgetIds(
            ComponentName(context, StartAttackWidgetProvider::class.java)
        )
        refresh(manager, ids)
    }

    fun refresh(manager: AppWidgetManager, ids: IntArray) {
        if (ids.isEmpty()) return
        val views = StartAttackWidgetViews(formattingLocales.localizedContext(context))
        ids.forEach { id ->
            manager.updateAppWidget(id, views.forOptions(manager.getAppWidgetOptions(id)))
        }
    }
}
