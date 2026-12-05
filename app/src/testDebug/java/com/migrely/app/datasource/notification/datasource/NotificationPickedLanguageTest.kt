package com.migrely.app.datasource.notification.datasource

import android.app.Application
import android.app.Notification
import android.app.NotificationManager
import androidx.core.app.NotificationCompat
import com.migrely.app.locale.FormattingLocales
import com.migrely.app.locale.PhoneLanguages
import java.time.Instant
import java.time.LocalDate
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.RuntimeEnvironment
import org.robolectric.annotation.Config

/**
 * Android 8 to 12 has no per-app language: a language picked in Settings reaches the notifications, the reminders the
 * workers post and the channel names through the same localized context as the screens (BRD D310 (3), design D3,
 * EC-L10N-53). An English phone on Android 11.
 */
@RunWith(RobolectricTestRunner::class)
@Config(sdk = [30], application = Application::class, qualifiers = "en-rUS")
class NotificationPickedLanguageTest {
    private val context: Application = RuntimeEnvironment.getApplication()
    private val manager = context.getSystemService(NotificationManager::class.java)
    private var picked: String? = null
    private val classUnderTest = NotificationDataSourceImpl(
        context,
        FormattingLocales(phoneLanguages = { PhoneLanguages.of(it) { picked } })
    )

    private fun posted(): Notification = manager.activeNotifications.single().notification

    private fun Notification.title() =
        extras.getCharSequence(NotificationCompat.EXTRA_TITLE)?.toString()

    @Test
    fun `Given Deutsch picked when the daily reminder fires then its words are German`() {
        picked = "de"

        classUnderTest.showDailyReminder(LocalDate.parse("2026-12-10"), quiet = false)

        val notification = posted()
        assertEquals("Wie war dein Tag?", notification.title())
        assertEquals(
            listOf("Schmerzfreier Tag", "Migräne notieren"),
            notification.actions.map { it.title.toString() }
        )
        assertEquals("Tägliche Erinnerung", manager.getNotificationChannel("daily").name)
    }

    @Test
    fun `Given an English channel when Deutsch is picked then the refresh renames it`() {
        classUnderTest.isVisitChannelOff()
        assertEquals("Doctor visit", manager.getNotificationChannel("visit").name)

        picked = "de"
        classUnderTest.refreshChannelNames()

        assertEquals("Arzttermin", manager.getNotificationChannel("visit").name)
    }

    @Test
    fun `Given Français picked when the visit reminder fires then French words and date`() {
        picked = "fr"

        classUnderTest.showVisitReminder(
            LocalDate.parse("2099-11-20"),
            Instant.now().plusSeconds(3_600)
        )

        val title = requireNotNull(posted().title())
        assertTrue(title, title.startsWith("Votre rendez-vous est le ") && "nov." in title)
    }

    @Test
    fun `Given the phone matched again then English`() {
        picked = "de"
        picked = null

        classUnderTest.showDailyReminder(LocalDate.parse("2026-12-10"), quiet = false)

        assertEquals("How was today?", posted().title())
    }
}
