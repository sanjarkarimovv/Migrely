package com.migrely.app.datasource.widget.datasource

import android.appwidget.AppWidgetManager
import android.content.ComponentName

/**
 * Over [appWidgetManager], null on a phone without widgets. [provider] is the widget's provider, named by the app, so
 * this module never names an app class (design D6). No success callback: Migrely shows nothing either way.
 */
class HomeWidgetPinDataSourceImpl(
    private val appWidgetManager: AppWidgetManager?,
    private val provider: ComponentName
) : HomeWidgetPinDataSource {
    @Suppress("SwallowedException")
    override fun isPinSupported(): Boolean = try {
        appWidgetManager?.isRequestPinAppWidgetSupported == true
    } catch (exception: IllegalStateException) {
        false
    }

    /** Android throws when Migrely is not in the foreground or the user is locked; the row then does nothing. */
    @Suppress("SwallowedException")
    override fun requestPin() {
        try {
            appWidgetManager?.requestPinAppWidget(provider, null, null)
        } catch (exception: IllegalStateException) {
            Unit
        }
    }
}
