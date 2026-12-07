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
 * German's card says the sign with "sind" inside it, as German word order needs (medical-reviewer, 2026-12-07,
 * option (a)): the card must hold this phrase, and the phrase without " sind" must be the page's first sign, so the
 * card stays tied to the page if the sign changes.
 */
private const val GERMAN_CARD_SIGN = "extrem starke schmerzen sind, die plötzlich eingesetzt haben"
private const val GERMAN_VERB = " sind"
private const val GERMAN = "de"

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

    /** Both sides in lower case by the root rule, so a German noun such as "Schmerzen" matches (medical, 2026-12-07). */
    @Test
    fun `In every app language the card's sentence contains the page's first emergency sign`() {
        val missing = APP_LANGUAGES.sorted().flatMap { language ->
            val resources = resources(language)
            val card = resources.getString(AttackR.string.safety_body).lowercase(Locale.ROOT)
            val sign = resources.getStringArray(SettingsR.array.settings_warning_signs_list).first()
                .lowercase(Locale.ROOT)
            if (language == GERMAN) {
                listOfNotNull(
                    "de: \"$card\" should contain \"$GERMAN_CARD_SIGN\""
                        .takeUnless { GERMAN_CARD_SIGN in card },
                    "de: the card's phrase without \"$GERMAN_VERB\" should be the page's sign \"$sign\""
                        .takeUnless { GERMAN_CARD_SIGN.replace(GERMAN_VERB, "") == sign }
                )
            } else {
                val problem = "$language: \"$card\" should contain \"$sign\""
                listOfNotNull(problem.takeUnless { sign in card })
            }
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
