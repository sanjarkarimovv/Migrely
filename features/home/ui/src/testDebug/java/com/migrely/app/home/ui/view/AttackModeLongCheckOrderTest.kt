package com.migrely.app.home.ui.view

import androidx.activity.ComponentActivity
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.semantics.SemanticsActions
import androidx.compose.ui.semantics.SemanticsNode
import androidx.compose.ui.test.SemanticsNodeInteraction
import androidx.compose.ui.test.click
import androidx.compose.ui.test.hasContentDescription
import androidx.compose.ui.test.hasScrollAction
import androidx.compose.ui.test.hasText
import androidx.compose.ui.test.junit4.StateRestorationTester
import androidx.compose.ui.test.junit4.createAndroidComposeRule
import androidx.compose.ui.test.onRoot
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performSemanticsAction
import androidx.compose.ui.test.performTouchInput
import androidx.compose.ui.unit.Density
import androidx.compose.ui.unit.dp
import com.migrely.app.designsystem.theme.MigrelyTheme
import com.migrely.app.home.ui.R
import com.migrely.app.home.ui.model.AttackInProgressUiModel
import com.migrely.app.home.ui.model.IntensityLevelUiModel
import com.migrely.app.test.talkback.TalkBackTree
import com.migrely.app.test.talkback.mergedNodes
import com.migrely.app.test.talkback.mergedWords
import com.migrely.app.test.talkback.turnOnTalkBack
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config
import org.robolectric.annotation.GraphicsMode

private const val LARGEST_FONT = 2f
private const val CHECK_DUE_NOW = 73L * 60 * 60 * 1000

// Past the 200 ms move and the 500 ms tap guard.
private const val SETTLED_MILLIS = 1_000L
private const val QUICK_SECOND_TAP_MILLIS = 100L

// A 1080 x 2400 px phone at 420 dpi (411 x 914 dp) less its status and gesture bars, as on emulator-5570 where #318
// was seen (Robolectric draws no system bars). In landscape the bars take the same from the height.
private const val PORTRAIT = "w411dp-h856dp-port"
private const val LANDSCAPE = "w914dp-h353dp-land"

// The 360 x 640 dp phone of #274 less its bars: at 200 percent the whole page scrolls as one there.
private const val SMALL_PORTRAIT = "w360dp-h582dp-port"

// Short enough that the rain card alone overflows the guidance area at 200 percent, tall enough to keep the split.
private const val SHORT_SPLIT_PORTRAIT = "w411dp-h700dp-port"

// Further than any of these pages scroll: the scroll stops at its end.
private const val PAGE_SCROLL_PX = 5_000f

/**
 * The 72-hour "Still going?" card comes first whenever it is due (#318, ux F5): at 200 percent in portrait its title
 * and the urgent-advice line show with no swipe, the order is the same in every layout (BRD D305), and when the card
 * leaves the page goes back to its top and a quick second tap cannot land on Details. When it is not due, the rain
 * card leads as before.
 */
@RunWith(RobolectricTestRunner::class)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
@Config(sdk = [35])
class AttackModeLongCheckOrderTest {
    @get:Rule
    val rule = createAndroidComposeRule<ComponentActivity>()

    private var due by mutableStateOf(true)
    private var stillGoingTaps = 0
    private var detailsTaps = 0

    // Read only when the screen is composed, not as state: it changes while the screen is away (#318 review).
    private var dueWhenComposed = false

    private fun show(fontScale: Float, reduceMotion: Boolean = true) {
        rule.setContent { Screen(fontScale, reduceMotion, due) }
    }

    @Composable
    private fun Screen(fontScale: Float, reduceMotion: Boolean, checkDue: Boolean) {
        val density = LocalDensity.current
        CompositionLocalProvider(LocalDensity provides Density(density.density, fontScale)) {
            MigrelyTheme {
                AttackModeContents(
                    attack = AttackInProgressUiModel(
                        id = "a",
                        startEpochMillis = 0L,
                        startZoneId = "Europe/Berlin",
                        currentLevel = IntensityLevelUiModel.Moderate,
                        longAttackCheckDue = checkDue
                    ),
                    nowMillis = CHECK_DUE_NOW,
                    reduceMotion = reduceMotion,
                    messageBottom = { 0.dp },
                    timeUiFormatter = previewFormatter,
                    actions = previewActions.copy(
                        onStillGoing = {
                            stillGoingTaps++
                            due = false
                        },
                        onAttackDetails = { detailsTaps++ }
                    )
                )
            }
        }
    }

    /** Scrolls the first scroll area of the screen, the guidance's or the whole page's, down by [px] or to its end. */
    private fun scrollPageBy(px: Float) {
        rule.onAllNodes(hasScrollAction())[0].performSemanticsAction(SemanticsActions.ScrollBy) {
            it(0f, px)
        }
        rule.waitForIdle()
    }

    private fun scrollingAncestor(id: Int): Boolean = generateSequence(node(id).parent) {
        it.parent
    }
        .any { SemanticsActions.ScrollBy in it.config }

    private fun words(id: Int) = rule.activity.getString(id)

    private fun on(id: Int): SemanticsNodeInteraction =
        rule.onNode(hasText(words(id)) or hasContentDescription(words(id)))

    private fun node(id: Int): SemanticsNode = on(id).fetchSemanticsNode()

    private fun top(id: Int) = node(id).positionInRoot.y

    private fun assertComesBefore(first: Int, then: Int) = assertTrue(
        "\"${words(
            first
        )}\" at ${top(first)} px should come before \"${words(then)}\" at ${top(then)} px",
        top(first) < top(then)
    )

    /** Each text shows whole where the screen opens, with no swipe. */
    private fun assertOnFirstView(vararg ids: Int) = ids.forEach { id ->
        val shown = node(id)
        assertTrue(
            "\"${words(
                id
            )}\" shows ${shown.boundsInRoot.height} of ${shown.size.height} px with no swipe",
            shown.size.height > 0 && shown.boundsInRoot.height >= shown.size.height - 1f
        )
    }

    private fun assertCardGone() = assertEquals(
        "cards shown (\"Still going\" tapped $stillGoingTaps times)",
        0,
        rule.onAllNodes(hasText(words(R.string.long_check_title))).fetchSemanticsNodes().size
    )

    private fun assertDueCardLeads() {
        assertComesBefore(R.string.long_check_title, R.string.attack_rest)
        assertOnFirstView(R.string.long_check_title, R.string.long_check_body)
    }

    @Test
    @Config(qualifiers = "en-rUS-$PORTRAIT")
    fun `English at 200 percent in portrait, the due card leads on first view`() {
        show(LARGEST_FONT)
        assertDueCardLeads()
    }

    @Test
    @Config(qualifiers = "de-rDE-$PORTRAIT")
    fun `German at 200 percent in portrait, the due card leads on first view`() {
        show(LARGEST_FONT)
        assertDueCardLeads()
    }

    @Test
    @Config(qualifiers = "es-rES-$PORTRAIT")
    fun `Spanish at 200 percent in portrait, the due card leads on first view`() {
        show(LARGEST_FONT)
        assertDueCardLeads()
    }

    @Test
    @Config(qualifiers = "pt-rBR-$PORTRAIT")
    fun `Portuguese at 200 percent in portrait, the due card leads on first view`() {
        show(LARGEST_FONT)
        assertDueCardLeads()
    }

    @Test
    @Config(qualifiers = "fr-rFR-$PORTRAIT")
    fun `French at 200 percent in portrait, the due card leads on first view`() {
        show(LARGEST_FONT)
        assertDueCardLeads()
    }

    @Test
    @Config(qualifiers = "en-rUS-$PORTRAIT")
    fun `100 percent in portrait, the due card and the rain card both show`() {
        show(1f)
        assertDueCardLeads()
        assertOnFirstView(R.string.attack_rest, R.string.attack_details_description)
    }

    @Test
    @Config(qualifiers = "en-rUS-$SMALL_PORTRAIT")
    fun `Whole page scrolling, the due card is at its top`() {
        show(LARGEST_FONT)
        assertDueCardLeads()
    }

    @Test
    @Config(qualifiers = "en-rUS-$LANDSCAPE")
    fun `200 percent in landscape, the due card leads its column on first view`() {
        show(LARGEST_FONT)
        assertDueCardLeads()
        assertComesBefore(R.string.long_check_title, R.string.move_start_label)
    }

    @Test
    @Config(qualifiers = "en-rUS-$PORTRAIT")
    fun `Not due, the rain card leads and no card shows`() {
        due = false
        show(LARGEST_FONT)
        assertCardGone()
        assertOnFirstView(R.string.attack_rest)
    }

    @Test
    @Config(qualifiers = "en-rUS-$LANDSCAPE")
    fun `Not due in landscape, the guidance leads its column`() {
        due = false
        show(LARGEST_FONT)
        assertComesBefore(R.string.attack_rest, R.string.move_start_label)
        assertOnFirstView(R.string.attack_rest)
    }

    @Test
    @Config(qualifiers = "en-rUS-$PORTRAIT")
    fun `TalkBack reads the due card first`() {
        rule.runOnUiThread { rule.activity.turnOnTalkBack() }
        show(LARGEST_FONT)
        var order = emptyList<Int>()
        rule.runOnUiThread { order = TalkBackTree(rule.activity).order(rule.mergedNodes().keys) }
        val nodes = rule.mergedNodes()
        // The rain card follows below the visible part at 200 percent, so it is not a stop until scrolled to.
        assertEquals(
            listOf(words(R.string.long_check_title), words(R.string.long_check_body)),
            order.take(2).map { nodes[it]?.mergedWords() }
        )
        val rain = node(R.string.attack_rest).id
        assertTrue("the rain card comes after the card", rain !in order || order.indexOf(rain) > 1)
    }

    /** "Still going" tapped with the page scrolled as far as it goes toward it, as a person reading down reaches it. */
    private fun answerStillGoing(): Offset {
        val page = rule.onAllNodes(hasScrollAction())[0]
        val pageTop = page.fetchSemanticsNode().boundsInRoot.top
        page.performSemanticsAction(SemanticsActions.ScrollBy) {
            it(0f, top(R.string.long_check_still_going) - pageTop)
        }
        val tapped = node(R.string.long_check_still_going).boundsInRoot.center
        rule.mainClock.autoAdvance = false
        on(R.string.long_check_still_going).performClick()
        // Hands the answer's state change to Compose; the paused clock still decides when it is drawn.
        rule.waitForIdle()
        return tapped
    }

    @Test
    @Config(qualifiers = "en-rUS-$PORTRAIT")
    fun `After Still going the page is at its top and a quick second tap does nothing`() =
        assertStillGoingSettles()

    // Here the page still scrolls once the card has gone, so only going back to the top shows the rain card whole.
    @Test
    @Config(qualifiers = "en-rUS-$SMALL_PORTRAIT")
    fun `Whole page scrolling, after Still going the page is at its top`() =
        assertStillGoingSettles()

    /**
     * After "Still going" the card leaves, a quick second tap where it was or on Details does nothing, and once the
     * page settles the rain card shows whole and Details answers again.
     */
    private fun assertStillGoingSettles() {
        show(LARGEST_FONT)
        val tapped = answerStillGoing()
        rule.mainClock.advanceTimeBy(QUICK_SECOND_TAP_MILLIS)

        assertCardGone()
        rule.onRoot().performTouchInput { click(tapped) }
        on(R.string.attack_details_description).performClick()
        rule.mainClock.advanceTimeByFrame()
        assertEquals("taps within the move", listOf(1, 0), listOf(stillGoingTaps, detailsTaps))

        rule.mainClock.advanceTimeBy(SETTLED_MILLIS)
        assertOnFirstView(R.string.attack_rest, R.string.attack_details_description)
        // The control: once the move has ended, Details answers a tap.
        on(R.string.attack_details_description).performClick()
        rule.mainClock.advanceTimeByFrame()
        assertEquals("a tap after the move", 1, detailsTaps)
    }

    /** Where the rain card's line is a moment after "Still going" and once the page has settled. */
    private fun restLineMoments(reduceMotion: Boolean): Pair<Float, Float> {
        show(LARGEST_FONT, reduceMotion)
        answerStillGoing()
        rule.mainClock.advanceTimeByFrame()
        rule.mainClock.advanceTimeByFrame()
        val moment = top(R.string.attack_rest)
        rule.mainClock.advanceTimeBy(SETTLED_MILLIS)
        return moment to top(R.string.attack_rest)
    }

    @Test
    @Config(qualifiers = "en-rUS-$PORTRAIT")
    fun `Reduced motion, the rain card is in place at once as the card leaves`() {
        val (moment, settled) = restLineMoments(reduceMotion = true)
        assertEquals(settled, moment, 0.5f)
    }

    @Test
    @Config(qualifiers = "en-rUS-$PORTRAIT")
    fun `Motion, the rain card eases into place as the card leaves`() {
        val (moment, settled) = restLineMoments(reduceMotion = false)
        assertTrue("a moment after: $moment px, settled: $settled px", moment > settled + 1f)
    }

    // Scrolled while not due, then the screen goes away (process death, or Details opened) and comes back once the
    // check is due: the saved scroll must not leave the card above the view.
    @Test
    @Config(qualifiers = "en-rUS-$SMALL_PORTRAIT")
    fun `Restored scrolled once the check became due, the card shows on first view`() {
        val restoration = StateRestorationTester(rule)
        dueWhenComposed = false
        restoration.setContent {
            Screen(LARGEST_FONT, reduceMotion = true, checkDue = dueWhenComposed)
        }
        scrollPageBy(PAGE_SCROLL_PX)
        assertTrue("the control: the page did scroll", top(R.string.attack_rest) < 0f)

        dueWhenComposed = true
        restoration.emulateSavedInstanceStateRestore()
        rule.waitForIdle()

        assertDueCardLeads()
    }

    // A split layout whose guidance scrolls without the card: a shorter phone at 200 percent.
    @Test
    @Config(qualifiers = "en-rUS-$SHORT_SPLIT_PORTRAIT")
    fun `Scrolled when the check becomes due, the split layout shows the card on first view`() {
        due = false
        show(LARGEST_FONT)
        assertTrue("the controls stay out of the scroll", !scrollingAncestor(R.string.end_attack))
        scrollPageBy(PAGE_SCROLL_PX)
        assertTrue("the control: the guidance did scroll", top(R.string.attack_rest) < 0f)

        due = true
        rule.waitForIdle()

        assertDueCardLeads()
    }
}
