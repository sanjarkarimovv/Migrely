package com.migrely.app.ui.safety

import android.app.Application
import android.content.res.Configuration
import android.content.res.Resources
import com.migrely.app.attack.ui.R as AttackR
import com.migrely.app.locale.APP_LANGUAGES
import com.migrely.app.settings.ui.R as SettingsR
import java.util.Locale
import org.junit.Assert.assertEquals
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.RuntimeEnvironment
import org.robolectric.annotation.Config

private val OLD_WORDS = listOf("worst", "emergency services")

/**
 * TEMPORARY, MUST NOT SHIP (T98 PR 2 is blocked on it, lead 2026-12-07): German's card says "wenn es extrem starke
 * Schmerzen sind, die plötzlich eingesetzt haben", so the page's first sign is not word for word in its sentence.
 * medical-reviewer decides between a German-specific required phrase and a rewritten German safety_body; this
 * exemption is then removed and the verdict implemented.
 */
private val SAID_IN_ITS_OWN_ORDER = setOf("de")

/**
 * The first-10 safety card and the Warning signs page name the same sign in the same words
 * (BRD SAF-F1, SAF-F2, D173 (1), EC-SAF-11). The two string sets live in features that do not
 * depend on each other, so only `:app` can compare them.
 */
@RunWith(RobolectricTestRunner::class)
@Config(sdk = [35], application = Application::class)
class SafetyCopyParityTest {
    private val application = RuntimeEnvironment.getApplication()

    /** The app's resources in [language], as a phone set to it reads them. */
    private fun resources(language: String): Resources = application.createConfigurationContext(
        Configuration(application.resources.configuration).apply {
            setLocale(Locale.forLanguageTag(language))
        }
    ).resources

    @Test
    fun `In every app language the card's sentence contains the page's first emergency sign`() {
        val missing = (APP_LANGUAGES - SAID_IN_ITS_OWN_ORDER).sorted().mapNotNull { language ->
            val resources = resources(language)
            val locale = Locale.forLanguageTag(language)
            val sentence = resources.getString(AttackR.string.safety_body)
            val sign = resources.getStringArray(SettingsR.array.settings_warning_signs_list).first()
                .lowercase(locale)
            "$language: \"$sentence\" should contain \"$sign\"".takeUnless { sign in sentence }
        }

        assertEquals(emptyList<String>(), missing)
    }

    @Test
    fun `Neither card string carries the old words`() {
        val resources = resources("en")
        val cardStrings = listOf(
            resources.getString(AttackR.string.safety_title),
            resources.getString(AttackR.string.safety_body)
        )

        val found = cardStrings.flatMap { text ->
            OLD_WORDS.filter { text.contains(it, ignoreCase = true) }.map { "\"$it\" in \"$text\"" }
        }
        assertEquals(emptyList<String>(), found)
    }
}
