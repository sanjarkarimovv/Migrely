package com.migrely.app.ui.report

import android.app.Application
import com.migrely.app.report.data.mapper.REPORT_CREDIT
import com.migrely.app.report.ui.R as ReportR
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.RuntimeEnvironment
import org.robolectric.annotation.Config

/**
 * The credit switch's summary quotes the line the PDF prints, word for word (BRD REP-F5, D186; medical-reviewer W6).
 * The summary is a string of the report's ui module and the line a constant of its data module, which do not see each
 * other, so only `:app` can compare them.
 */
@RunWith(RobolectricTestRunner::class)
@Config(sdk = [35], application = Application::class)
class ReportCreditSummaryTest {
    private val summary
        get() = RuntimeEnvironment.getApplication().resources
            .getString(ReportR.string.report_credit_switch_summary)

    @Test
    fun `The switch's summary contains the PDF's credit line exactly`() {
        assertTrue(
            "\"$summary\" should quote \"$REPORT_CREDIT\"",
            summary.contains("\"$REPORT_CREDIT\"")
        )
    }

    @Test
    fun `The summary is the approved text, and nothing more`() {
        assertEquals("One small line on the last page: \"$REPORT_CREDIT\"", summary)
    }

    /**
     * The PDF stays English in 1.4.0 (EC-REP-10), so the German summary quotes the English line,
     * in German quotes.
     */
    @Test
    @Config(qualifiers = "de")
    fun `The German summary quotes the PDF's English credit line exactly`() {
        assertTrue(
            "\"$summary\" should quote \"$REPORT_CREDIT\" in „…“",
            summary.contains("„$REPORT_CREDIT“")
        )
    }

    /** The PDF stays English for Spanish too (BRD D304), so the summary quotes it in “…”. */
    @Test
    @Config(qualifiers = "es")
    fun `The Spanish summary quotes the PDF's English credit line exactly`() {
        assertTrue(
            "\"$summary\" should quote \"$REPORT_CREDIT\" in “…”",
            summary.contains("“$REPORT_CREDIT”")
        )
    }

    /** The PDF stays English for Portuguese too (BRD D304), so the summary quotes it in “…”. */
    @Test
    @Config(qualifiers = "pt-rBR")
    fun `The Portuguese summary quotes the PDF's English credit line exactly`() {
        assertTrue(
            "\"$summary\" should quote \"$REPORT_CREDIT\" in “…”",
            summary.contains("“$REPORT_CREDIT”")
        )
    }

    /** The PDF stays English for French too (BRD D304), so the summary quotes it in « … » with U+00A0 inside. */
    @Test
    @Config(qualifiers = "fr-rFR")
    fun `The French summary quotes the PDF's English credit line exactly`() {
        assertTrue(
            "\"$summary\" should quote \"$REPORT_CREDIT\" in «\u00A0…\u00A0»",
            summary.contains("«\u00A0$REPORT_CREDIT\u00A0»")
        )
    }
}
