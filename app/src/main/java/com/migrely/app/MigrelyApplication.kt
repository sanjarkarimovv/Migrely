package com.migrely.app

import android.app.Application
import android.content.Context
import android.content.res.Configuration
import android.os.LocaleList
import android.util.Log
import androidx.lifecycle.ProcessLifecycleOwner
import com.migrely.app.activity.CurrentActivityHolder
import com.migrely.app.datasource.notification.datasource.NotificationDataSource
import com.migrely.app.datasource.session.datasource.SessionSavesDataSource
import com.migrely.app.locale.FormattingLocales
import com.migrely.app.locale.LocaleEntryPoint
import com.migrely.app.premium.PurchaseUpdatesWatcher
import com.migrely.app.reminder.ReminderEntryPoint
import com.migrely.app.reminders.domain.model.RescheduleRemindersRequestDomainModel
import com.migrely.app.start.SessionStartObserver
import com.migrely.app.start.StartEntryPoint
import com.migrely.app.storage.CodeCacheMark
import com.migrely.app.storage.ContextCodeCacheFolder
import com.migrely.app.widget.HomeWidgetRefresher
import dagger.hilt.android.EntryPointAccessors
import dagger.hilt.android.HiltAndroidApp
import javax.inject.Inject
import kotlin.concurrent.thread

private const val LOG_TAG = "Migrely"

@HiltAndroidApp
class MigrelyApplication : Application() {
    @Inject
    lateinit var currentActivityHolder: CurrentActivityHolder

    @Inject
    lateinit var purchaseUpdatesWatcher: PurchaseUpdatesWatcher

    @Inject
    lateinit var notificationDataSource: NotificationDataSource

    @Inject
    lateinit var sessionSavesDataSource: SessionSavesDataSource

    @Inject
    lateinit var homeWidgetRefresher: HomeWidgetRefresher

    // The formatters' own instance, so a refresh here reaches them (T23 review of 2d99dabd). From an entry point, not
    // injected: the locale is applied before `super.onCreate()`, where Hilt injects.
    private val formattingLocales: FormattingLocales by lazy {
        EntryPointAccessors.fromApplication(this, LocaleEntryPoint::class.java).formattingLocales()
    }

    /** The language list the channel names and the widgets were last written in (BRD D195, D316). */
    private var channelLocales: LocaleList? = null

    override fun attachBaseContext(base: Context) {
        super.attachBaseContext(base)
        // Before any content provider makes a folder, so an update after Clear storage empties only `code_cache`, never
        // the diary or the reminders (BRD D170, EC-STO-06). Runs at every process start, whatever component starts it.
        CodeCacheMark(ContextCodeCacheFolder(base)) { Log.w(LOG_TAG, it) }.keep()
    }

    override fun onCreate() {
        // A language picked on an older Android moves to the system first, so the app starts in it (BRD D310, EC-L10N-56).
        EntryPointAccessors.fromApplication(this, LocaleEntryPoint::class.java)
            .appLanguageMigration()
            .migrate()
        // Dates and times in the app's language (BRD D117, D195), before anything formats one.
        formattingLocales.refresh(this)
        formattingLocales.applyToProcess(this)
        super.onCreate()
        // Google Play's purchase sheet and messages open over the activity on screen (design D1).
        registerActivityLifecycleCallbacks(currentActivityHolder)
        // Each time the app comes to the foreground a session starts with nothing saved; a rotation is not one (D306).
        ProcessLifecycleOwner.get().lifecycle.addObserver(
            SessionStartObserver(sessionSavesDataSource)
        )
        // A payment completed while the app runs unlocks Premium at once (review I1).
        purchaseUpdatesWatcher.start()
        followLanguage(resources.configuration)
        // The reminders are planned here, at every process start, whatever starts it: a restored backup or a lost
        // WorkManager store brings the settings back but no planned run (BRD D66, D175, EC-REM-22). A daily run already
        // planned is kept, even a late one, so the start never loses today's reminder (D176, EC-REM-24).
        thread {
            EntryPointAccessors.fromApplication(this, ReminderEntryPoint::class.java)
                .rescheduleRemindersUseCase()
                .executeInBackground(RescheduleRemindersRequestDomainModel.AppStart)
            val start = EntryPointAccessors.fromApplication(this, StartEntryPoint::class.java)
            // A report cut off by the app closing leaves a partial file; it goes now (BRD EC-REP-03).
            start.cleanUpReportsUseCase().executeInBackground(Unit)
            // A deleted attack whose undo has run out goes for good now, not with the next deletion (BRD D23, D118).
            start.purgeExpiredDeletionsUseCase().executeInBackground(Unit)
        }
    }

    /**
     * The system or per-app language can change while the app runs; the formatters, the default and channel names
     * follow (BRD D117, D195).
     */
    override fun onConfigurationChanged(newConfig: Configuration) {
        super.onConfigurationChanged(newConfig)
        formattingLocales.refresh(this)
        formattingLocales.applyToProcess(this)
        followLanguage(newConfig)
    }

    // Android's notification settings name Migrely's existing channels in the app's language; none is created here
    // (EC-L10N-07). The home-screen widgets are drawn again in it, and at every process start (BRD D316, EC-WID-15).
    // Off the main thread: both ask a system service.
    private fun followLanguage(configuration: Configuration) {
        if (configuration.locales == channelLocales) return
        channelLocales = configuration.locales
        thread {
            notificationDataSource.refreshChannelNames()
            homeWidgetRefresher.refreshAll()
        }
    }
}
