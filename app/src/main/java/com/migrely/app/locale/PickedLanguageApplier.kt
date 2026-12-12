package com.migrely.app.locale

import android.app.Activity
import android.content.Context
import android.os.Handler
import android.os.Looper
import com.migrely.app.datasource.notification.datasource.NotificationDataSource

/**
 * Applies a language just picked in Settings on Android 8 to 12, where Android has no per-app language to do it (BRD
 * D310, design D1, D3): the channel names in Android's settings and the home-screen widgets (D316) follow, then, on the
 * main thread, the formatters and the process's default, and the screen on show is recreated, which keeps its state as a
 * rotation does (EC-L10N-06). With no screen resumed, the activity finds the language changed when it starts again
 * (`StaleLocaleRecreation`).
 *
 * Called off the main thread, as the pick is kept.
 */
class PickedLanguageApplier(
    private val context: Context,
    private val formattingLocales: FormattingLocales,
    private val notificationDataSource: NotificationDataSource,
    private val refreshWidgets: () -> Unit,
    private val resumedActivity: () -> Activity?,
    private val mainThread: (() -> Unit) -> Unit = { Handler(Looper.getMainLooper()).post(it) }
) {
    fun apply() {
        notificationDataSource.refreshChannelNames()
        refreshWidgets()
        mainThread {
            formattingLocales.refresh(context)
            formattingLocales.applyToProcess(context)
            resumedActivity()?.recreate()
        }
    }
}
