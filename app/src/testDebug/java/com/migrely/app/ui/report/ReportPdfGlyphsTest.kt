package com.migrely.app.ui.report

import android.app.Application
import android.content.Context
import android.content.res.Configuration
import android.graphics.Paint
import android.graphics.Typeface
import com.migrely.app.di.reportDateTimeFormatter
import com.migrely.app.locale.ResourceReportStrings
import com.migrely.app.report.data.strings.ReportCount
import com.migrely.app.report.data.strings.ReportText
import com.migrely.app.report.domain.model.ReportBuiltInTagDomainModel
import java.time.LocalDate
import java.util.Locale
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.RuntimeEnvironment
import org.robolectric.annotation.Config
import org.robolectric.annotation.GraphicsMode

private val LANGUAGES = listOf("en", "de", "es", "pt", "fr", "uz")

/** The quantities that pick each plural form in the five languages: one, many (1,000,000) and other. */
private val QUANTITIES = listOf(0, 1, 2, 1_000_000)

/**
 * Every character the PDF can print, in every language, has a glyph in the PDF's typefaces (BRD D309 (4), design D4):
 * the `pdf_` texts, plurals and built-in tag names, drawn with `Typeface.DEFAULT` and its bold.
 */
@RunWith(RobolectricTestRunner::class)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
@Config(sdk = [35], application = Application::class)
class ReportPdfGlyphsTest {
    private val context: Context = RuntimeEnvironment.getApplication()
    private val paints = listOf(Typeface.DEFAULT, Typeface.DEFAULT_BOLD).map {
        Paint().apply {
            typeface =
                it
        }
    }

    private fun strings(language: String): ResourceReportStrings {
        val locale = Locale.forLanguageTag(language)
        val configuration = Configuration(context.resources.configuration).apply {
            setLocale(locale)
        }
        return ResourceReportStrings(
            context.createConfigurationContext(configuration).resources,
            locale
        )
    }

    /** Every text of [language] with its placeholders filled by digits, which every font has. */
    private fun texts(language: String): List<String> {
        val strings = strings(language)
        val arguments = Array<Any>(4) { 1 }
        return ReportText.entries.map { strings.text(it, *arguments) } +
            ReportCount.entries.flatMap { count ->
                QUANTITIES.map { strings.count(count, it, *arguments) }
            } +
            ReportBuiltInTagDomainModel.entries.map(strings::tag)
    }

    private fun missing(text: String): List<String> = text.codePoints().toArray().distinct()
        .map { String(Character.toChars(it)) }
        .filterNot { character -> character == " " || paints.all { it.hasGlyph(character) } }

    @Test
    fun `Every character of every PDF text in every language has a glyph`() {
        val missing = LANGUAGES.flatMap { language ->
            texts(language).flatMap { text ->
                missing(text).map { "$language U+%04X in \"$text\"".format(it.codePointAt(0)) }
            }
        }.distinct()

        assertEquals(emptyList<String>(), missing)
    }

    /** The no-break spaces the PDF prints, in French and in 12-hour times, are checked too (review M2). */
    @Test
    fun `The no-break spaces have glyphs, and are not skipped`() {
        assertEquals(emptyList<String>(), missing("2:30\u00A0PM 12:27\u202FPM « a »"))
        assertTrue(texts("fr").any { it.contains('\u00A0') })
    }

    /**
     * A month in part is one no-break word (D315 (3), ux M2): its U+00A0 and, in Uzbek, U+2011 must have glyphs, never
     * a box. One range cell per language, made as the app makes it.
     */
    @Test
    fun `Every month-in-part range cell has its glyphs, no-break spaces and hyphen too`() {
        val formatter = reportDateTimeFormatter { true }
        val ranges = LANGUAGES.associateWith {
            formatter.formatMonthPart(
                LocalDate.of(2026, 9, 12),
                LocalDate.of(2026, 9, 30),
                Locale.forLanguageTag(it)
            )
        }

        val missing = ranges.flatMap { (language, range) ->
            missing(range).map { "$language U+%04X in \"$range\"".format(it.codePointAt(0)) }
        }

        assertEquals(emptyList<String>(), missing)
        assertTrue(ranges.toString(), ranges.values.all { it.contains('\u00A0') })
        assertTrue(ranges.toString(), ranges.getValue("uz").contains('\u2011'))
    }

    /** The check can fail: a private-use character has no glyph in any system font. */
    @Test
    fun `A character with no glyph is found`() {
        assertFalse(missing("Auswirkung").isEmpty())
    }
}
