package com.migrely.app.locale

import android.app.Activity
import android.content.Context
import com.migrely.app.datasource.notification.datasource.NotificationDataSource
import org.junit.Test
import org.mockito.kotlin.inOrder
import org.mockito.kotlin.mock
import org.mockito.kotlin.never
import org.mockito.kotlin.verify

/** Android 8 to 12 has no per-app language, so the app applies a pick as Android 13 does (D310, EC-L10N-47, 53). */
class PickedLanguageApplierTest {
    private val context: Context = mock()
    private val formattingLocales: FormattingLocales = mock()
    private val notificationDataSource: NotificationDataSource = mock()
    private val activity: Activity = mock()
    private val onMainThread = mutableListOf<() -> Unit>()

    private fun applier(resumed: Activity?) = PickedLanguageApplier(
        context = context,
        formattingLocales = formattingLocales,
        notificationDataSource = notificationDataSource,
        resumedActivity = { resumed },
        mainThread = { onMainThread += it }
    )

    @Test
    fun `When applied then the channel names, then on the main thread the formatters and the screen`() {
        applier(activity).apply()
        verify(activity, never()).recreate()

        onMainThread.forEach { it() }

        inOrder(notificationDataSource, formattingLocales, activity) {
            verify(notificationDataSource).refreshChannelNames()
            verify(formattingLocales).refresh(context)
            verify(formattingLocales).applyToProcess(context)
            verify(activity).recreate()
        }
    }

    /** The activity, when it starts again, finds its language changed and is recreated then (EC-L10N-06). */
    @Test
    fun `Given no screen is resumed then the formatters follow, and nothing is recreated now`() {
        applier(resumed = null).apply()
        onMainThread.forEach { it() }

        verify(formattingLocales).refresh(context)
        verify(notificationDataSource).refreshChannelNames()
    }
}
