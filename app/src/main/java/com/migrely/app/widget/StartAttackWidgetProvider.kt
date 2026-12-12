package com.migrely.app.widget

import android.appwidget.AppWidgetManager
import android.appwidget.AppWidgetProvider
import android.content.Context
import android.content.Intent
import android.os.Bundle
import com.migrely.app.locale.LocaleEntryPoint
import dagger.hilt.android.EntryPointAccessors
import kotlin.concurrent.thread

/**
 * The "Migraine started" home-screen widget (BRD D316, design D3). Stateless: it draws the same widget whenever the
 * launcher asks, a size changes or the phone's language changes, and has no timer. A tap opens Migrely as the launcher
 * shortcut does; nothing here reads or writes the diary. The drawing runs off the main thread: it reads the app's
 * language and asks the widget service.
 */
class StartAttackWidgetProvider : AppWidgetProvider() {
    override fun onReceive(context: Context, intent: Intent) {
        if (intent.action == Intent.ACTION_LOCALE_CHANGED) {
            inBackground { refresher(context).refreshAll() }
        } else {
            super.onReceive(context, intent)
        }
    }

    override fun onUpdate(
        context: Context,
        appWidgetManager: AppWidgetManager,
        appWidgetIds: IntArray
    ) {
        inBackground { refresher(context).refresh(appWidgetManager, appWidgetIds) }
    }

    override fun onAppWidgetOptionsChanged(
        context: Context,
        appWidgetManager: AppWidgetManager,
        appWidgetId: Int,
        newOptions: Bundle
    ) {
        inBackground { refresher(context).refresh(appWidgetManager, intArrayOf(appWidgetId)) }
    }

    private fun inBackground(work: () -> Unit) {
        val pending = goAsync()
        thread {
            try {
                work()
            } finally {
                pending.finish()
            }
        }
    }

    private fun refresher(context: Context): HomeWidgetRefresher =
        EntryPointAccessors.fromApplication(
            context.applicationContext,
            LocaleEntryPoint::class.java
        )
            .homeWidgetRefresher()
}
