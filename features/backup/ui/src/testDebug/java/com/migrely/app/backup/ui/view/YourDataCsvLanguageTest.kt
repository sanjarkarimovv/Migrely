package com.migrely.app.backup.ui.view

import android.app.Application
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onAllNodesWithText
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performScrollTo
import com.migrely.app.designsystem.theme.MigrelyTheme
import org.junit.Assert.assertEquals
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

/** ux's text (docs/ux/170-language.md section 3), written here so a drift fails. */
private const val ENGLISH = "One row per migraine, to read or share"
private const val GERMAN =
    "Eine Zeile pro Migräne, zum Lesen oder Teilen. Die Datei ist auf Englisch, " +
        "außer dem, was du selbst eingegeben hast."
private const val FRENCH =
    "Une ligne par migraine, à lire ou à partager. Le fichier est en anglais, " +
        "sauf ce que vous avez saisi."
private const val UZBEK =
    "Har bir migren u\u00E7un bitta qator, \u00F6qi\u015F yoki ula\u015Fi\u015F u\u00E7un. " +
        "Fayl inglizça, siz yozgan matnlardan ta\u015Fqari."

/** The CSV row says the file stays English in any app language but English (BRD D309, EC-REP-25). */
@RunWith(RobolectricTestRunner::class)
@Config(sdk = [35], application = Application::class, qualifiers = "w360dp-h640dp")
class YourDataCsvLanguageTest {
    @get:Rule
    val rule = createComposeRule()

    private fun show() = rule.setContent {
        MigrelyTheme {
            YourDataContents(
                working = false,
                automaticCopy = null,
                actions = YourDataActions({}, {}, {}, {}, {}),
                messages = {}
            )
        }
    }

    @Test
    fun `In English the row is as before, with no line about the language`() {
        show()

        rule.onNodeWithText(ENGLISH, substring = true).performScrollTo()
        assertEquals(
            0,
            rule.onAllNodesWithText("in English", substring = true).fetchSemanticsNodes().size
        )
    }

    @Test
    @Config(qualifiers = "de-w360dp-h640dp")
    fun `In German the row says the file stays English`() {
        show()

        rule.onNodeWithText(GERMAN, substring = true).performScrollTo()
    }

    @Test
    @Config(qualifiers = "fr-w360dp-h640dp")
    fun `In French the row says the file stays English`() {
        show()

        rule.onNodeWithText(FRENCH, substring = true).performScrollTo()
    }

    @Test
    @Config(qualifiers = "uz-w360dp-h640dp")
    fun `In Uzbek the row says the file stays English`() {
        show()

        rule.onNodeWithText(UZBEK, substring = true).performScrollTo()
    }

    /** A phone language Migrely lacks shows English, so the English summary stays. */
    @Test
    @Config(qualifiers = "ru-w360dp-h640dp")
    fun `In a language Migrely lacks the row stays English, as before`() {
        show()

        rule.onNodeWithText(ENGLISH, substring = true).performScrollTo()
        assertEquals(
            0,
            rule.onAllNodesWithText("in English", substring = true).fetchSemanticsNodes().size
        )
    }
}
