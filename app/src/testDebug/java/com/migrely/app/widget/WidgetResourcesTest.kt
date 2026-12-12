package com.migrely.app.widget

import android.app.Application
import androidx.compose.material3.ColorScheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.test.junit4.createComposeRule
import com.migrely.app.R
import com.migrely.app.designsystem.theme.MigrelyColors
import com.migrely.app.designsystem.theme.MigrelyTheme
import org.junit.Assert.assertEquals
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.RuntimeEnvironment
import org.robolectric.annotation.Config

/**
 * The widget's resources copy the design system's dark colours (ux W1) and the room [LabelSizePicker] measures (W2),
 * since RemoteViews read neither Compose colours nor Kotlin constants.
 */
@RunWith(RobolectricTestRunner::class)
@Config(sdk = [35], application = Application::class, qualifiers = "mdpi")
class WidgetResourcesTest {
    @get:Rule
    val compose = createComposeRule()

    private val context: Application = RuntimeEnvironment.getApplication()

    private fun color(id: Int) = context.getColor(id)

    private fun dp(id: Int) = context.resources.getDimension(id)

    @Test
    fun `Then the colours are the dark scheme's and attack mode's`() {
        lateinit var scheme: ColorScheme
        compose.setContent { MigrelyTheme(dark = true) { scheme = MaterialTheme.colorScheme } }
        compose.waitForIdle()

        assertEquals(MigrelyColors.AttackModeSurface.toArgb(), color(R.color.widget_surface))
        assertEquals(scheme.onSurface.toArgb(), color(R.color.widget_label))
        assertEquals(scheme.primaryContainer.toArgb(), color(R.color.widget_mark_disc))
        assertEquals(scheme.primary.toArgb(), color(R.color.widget_mark))
        assertEquals(
            scheme.primary.copy(alpha = PRESSED_ALPHA).toArgb(),
            color(R.color.widget_pressed)
        )
    }

    @Test
    fun `Then the layout's dimensions are those the label is measured in`() {
        assertEquals(WidgetRoom.PADDING_HORIZONTAL_DP, dp(R.dimen.widget_padding_horizontal))
        assertEquals(WidgetRoom.PADDING_VERTICAL_DP, dp(R.dimen.widget_padding_vertical))
        assertEquals(WidgetRoom.MARK_DP, dp(R.dimen.widget_mark))
        assertEquals(WidgetRoom.GAP_DP, dp(R.dimen.widget_gap))
    }

    private companion object {
        /** 0x29 of 0xFF. */
        const val PRESSED_ALPHA = 0x29 / 255f
    }
}
