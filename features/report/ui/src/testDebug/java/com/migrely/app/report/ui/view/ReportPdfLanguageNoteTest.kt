package com.migrely.app.report.ui.view

import android.app.Application
import android.content.res.Configuration
import android.os.LocaleList
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.test.assertCountEquals
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onAllNodesWithText
import androidx.compose.ui.test.onNodeWithText
import com.migrely.app.designsystem.theme.MigrelyTheme
import com.migrely.app.report.ui.mapper.PdfLanguageNoteShownResolver
import com.migrely.app.report.ui.model.ReportOptionsUiModel
import com.migrely.app.report.ui.model.ReportPeriodUiModel
import com.migrely.app.report.ui.model.ReportViewStateUiModel
import java.util.Locale
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

/**
 * The PDF stays English, so the report screen says so in one line when the app's language is not English, and shows
 * no such line in English (BRD D195, EC-L10N-09). The app's language is the one `:app` resolves from the phone's list,
 * never the configuration's first locale (BRD D304, change add-es-pt-fr-localization design D2, D4).
 */
@RunWith(RobolectricTestRunner::class)
@Config(sdk = [35], application = Application::class)
class ReportPdfLanguageNoteTest {
    @get:Rule
    val rule = createComposeRule()

    private fun showReport(appLocale: Locale, phoneLocales: LocaleList? = null) {
        val pdfLanguageNoted = PdfLanguageNoteShownResolver { appLocale }.resolve()
        rule.setContent {
            val configuration = phoneLocales?.let { locales ->
                Configuration(LocalConfiguration.current).apply { setLocales(locales) }
            } ?: LocalConfiguration.current
            CompositionLocalProvider(LocalConfiguration provides configuration) {
                MigrelyTheme {
                    ReportContents(
                        viewState = ReportViewStateUiModel.Ready(
                            ReportOptionsUiModel(20_660, 20_751, anythingLogged = true)
                        ),
                        pdfLanguageNoted = pdfLanguageNoted,
                        period = ReportPeriodUiModel.Default,
                        includeNotes = false,
                        actions = ReportActions({}, {}, {}, {}, {}, {}),
                        messages = {}
                    )
                }
            }
        }
    }

    @Test
    @Config(qualifiers = "de-rDE")
    fun `Given German then the screen says the PDF is in English`() {
        showReport(Locale.GERMANY)

        rule.onNodeWithText("Das PDF ist auf Englisch.").assertExists()
    }

    @Test
    @Config(qualifiers = "en-rUS")
    fun `Given English then no line about the PDF's language`() {
        showReport(Locale.US)

        rule.onAllNodesWithText("The PDF is in English.").assertCountEquals(0)
        rule.onNodeWithText("Create report").assertExists()
    }

    /** Russian, then English (United States): the app is English (en-RU), its first locale Russian. */
    @Test
    @Config(qualifiers = "en-rUS")
    fun `Given Russian then English then no line, although the first locale is not English`() {
        showReport(
            appLocale = Locale.forLanguageTag("en-RU"),
            phoneLocales = LocaleList.forLanguageTags("ru-RU,en-US")
        )

        rule.onAllNodesWithText("The PDF is in English.").assertCountEquals(0)
        rule.onNodeWithText("Create report").assertExists()
    }
}
