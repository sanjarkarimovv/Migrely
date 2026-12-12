package com.migrely.app.widget

import android.app.Application
import android.content.Context
import android.content.res.Configuration
import com.migrely.app.R
import com.migrely.app.settings.ui.R as SettingsR
import java.util.Locale
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.RuntimeEnvironment
import org.robolectric.annotation.Config

/**
 * Settings' widget row quotes the widget's label exactly, so the person finds it again on the home screen (ux W11, W12),
 * in each of the app's languages.
 */
@RunWith(RobolectricTestRunner::class)
@Config(sdk = [35], application = Application::class)
class WidgetRowSummaryTest {
    private val context: Application = RuntimeEnvironment.getApplication()

    private fun inLanguage(language: String): Context = context.createConfigurationContext(
        Configuration(context.resources.configuration).apply {
            setLocale(Locale.forLanguageTag(language))
        }
    )

    @Test
    fun `The row's summary quotes the widget's label in every language`() {
        listOf("en", "de", "es", "pt", "fr", "uz").forEach { language ->
            val localized = inLanguage(language)
            val label = localized.getString(R.string.shortcut_start_attack)
            val summary = localized.getString(SettingsR.string.settings_widget_summary)

            assertTrue("$language: $summary", label in summary)
        }
    }
}
