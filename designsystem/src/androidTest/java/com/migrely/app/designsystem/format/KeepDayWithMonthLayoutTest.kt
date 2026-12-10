package com.migrely.app.designsystem.format

import androidx.compose.material3.MaterialTheme
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Canvas
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.drawscope.CanvasDrawScope
import androidx.compose.ui.graphics.toPixelMap
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.text.TextLayoutResult
import androidx.compose.ui.text.TextMeasurer
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.drawText
import androidx.compose.ui.text.rememberTextMeasurer
import androidx.compose.ui.text.style.LineBreak
import androidx.compose.ui.unit.Constraints
import androidx.compose.ui.unit.Density
import androidx.compose.ui.unit.LayoutDirection
import androidx.test.ext.junit.runners.AndroidJUnit4
import com.migrely.app.designsystem.theme.MigrelyTheme
import java.util.Locale
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith

// An Uzbek date as ICU writes it ("payshanba, 7-dekabr"), capitalised for a line start, and its two words.
private const val DATE = "Payshanba, 7-dekabr"
private val WORDS = listOf("Payshanba,", "7-dekabr")

// The day apart from its month by a space, where Android does break: the check's own control.
private const val SPACED = "Payshanba, 7 dekabr"
private const val FONT_SCALE = 2f

/**
 * On a phone, in both brand fonts at 200% font (BRD D312 (6), EC-L10N-70, change add-uzbek-localization design D4):
 * with [keepDayWithMonth]'s word joiner, no line ends on "7-" at any width where each word fits, in every line-break
 * style, and the joiner adds no width and no pixel. Android 16 keeps "7-dekabr" whole without the joiner too
 * (`migrely-work/l10n-180/break-probe-api36.log`); the joiner is for the Android versions whose line breaker does not.
 * A break forced inside a word that does not fit ignores every joiner, so narrower widths are not asked.
 */
@RunWith(AndroidJUnit4::class)
class KeepDayWithMonthLayoutTest {
    @get:Rule
    val composeTestRule = createComposeRule()

    private lateinit var measurer: TextMeasurer
    private lateinit var density: Density
    private lateinit var styles: Map<String, TextStyle>

    @Before
    fun setUp() {
        composeTestRule.setContent {
            MigrelyTheme {
                measurer = rememberTextMeasurer()
                density = Density(LocalDensity.current.density, FONT_SCALE)
                val fonts = mapOf(
                    "Fraunces headlineSmall" to MaterialTheme.typography.headlineSmall,
                    "Figtree bodyLarge" to MaterialTheme.typography.bodyLarge
                )
                val breaks = mapOf(
                    "default" to LineBreak.Unspecified,
                    "Simple" to LineBreak.Simple,
                    "Paragraph" to LineBreak.Paragraph,
                    "Heading" to LineBreak.Heading
                )
                styles = fonts.flatMap { (font, style) ->
                    breaks.map { (name, lineBreak) ->
                        "$font, $name" to style.copy(lineBreak = lineBreak)
                    }
                }.toMap()
            }
        }
        composeTestRule.waitForIdle()
    }

    private fun layout(text: String, style: TextStyle, width: Int = Constraints.Infinity) =
        measurer.measure(
            text = text,
            style = style,
            constraints = Constraints(maxWidth = width),
            density = density,
            layoutDirection = LayoutDirection.Ltr
        )

    /**
     * The widths, from one line down to the widest word, at which a line of [text] ends right after "7" and the
     * character that follows it (a joiner after it included), so the month starts the next line.
     */
    private fun widthsSplittingDayFromMonth(text: String, style: TextStyle): List<Int> {
        val afterDay = text.indexOf('7') + 2
        val widest = WORDS.maxOf { layout(it, style).size.width }
        return (layout(text, style).size.width downTo widest).filter { width ->
            val result = layout(text, style, width)
            (0 until result.lineCount - 1).any { result.getLineEnd(it) in afterDay..afterDay + 1 }
        }
    }

    @Test
    fun givenAnyWidthWhereEachWordFitsThenTheJoinedDateNeverEndsALineOnItsDay() {
        val joined = keepDayWithMonth(DATE, Locale.forLanguageTag("uz-UZ"))
        styles.forEach { (name, style) ->
            assertEquals(name, emptyList<Int>(), widthsSplittingDayFromMonth(joined, style))
        }
    }

    @Test
    fun givenASpaceAfterTheDayThenTheCheckFindsTheBreak() {
        // Greedy breaking fills the first line; balanced ones may never leave "7" at its end.
        styles.filterKeys { it.endsWith("Simple") }.forEach { (name, style) ->
            assertTrue(name, widthsSplittingDayFromMonth(SPACED, style).isNotEmpty())
        }
    }

    @Test
    fun givenTheJoinerThenNothingMoreIsDrawn() {
        val joined = keepDayWithMonth(DATE, Locale.forLanguageTag("uz-UZ"))
        styles.forEach { (name, style) ->
            val plain = layout(DATE, style)
            val withJoiner = layout(joined, style)

            assertEquals("$name: width", plain.size, withJoiner.size)
            assertTrue("$name: pixels", pixels(plain).contentEquals(pixels(withJoiner)))
        }
    }

    private fun pixels(result: TextLayoutResult): IntArray {
        val bitmap = ImageBitmap(result.size.width, result.size.height)
        CanvasDrawScope().draw(
            density,
            LayoutDirection.Ltr,
            Canvas(bitmap),
            Size(result.size.width.toFloat(), result.size.height.toFloat())
        ) { drawText(result) }
        return bitmap.toPixelMap().buffer
    }
}
