package com.migrely.app.attack.ui.view

import android.text.format.DateFormat
import androidx.compose.ui.semantics.SemanticsNode
import androidx.compose.ui.semantics.SemanticsProperties
import androidx.compose.ui.semantics.getOrNull
import androidx.compose.ui.test.SemanticsNodeInteraction
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onAllNodesWithText
import androidx.compose.ui.test.onRoot
import com.migrely.app.attack.ui.mapper.AttackTimeUiFormatter
import com.migrely.app.attack.ui.model.AttackDetailsViewStateUiModel
import com.migrely.app.attack.ui.model.AttackIntakeUiModel
import com.migrely.app.attack.ui.model.CustomTagUiModel
import com.migrely.app.attack.ui.model.SymptomUiModel
import com.migrely.app.attack.ui.model.TagKindUiModel
import com.migrely.app.attack.ui.model.TriggerUiModel
import com.migrely.app.designsystem.theme.MigrelyTheme
import java.time.ZoneId
import java.util.Locale
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

private const val DAY = 86_400_000L
private const val SHOKOLAD = "Shokolad"
private const val CHOY = "Choy"
private const val NOTE = "o'z uyimda, oʻz vaqtida"
private const val MEDICATION = "Shifo"

/**
 * In the Uzbek app, Attack details writes Android's dates in the new letters and leaves what the user typed alone: a
 * tag, a note and a medication name in the 1995 letters show as typed (BRD D312 (4), EC-L10N-92). The attack starts on
 * a Saturday, "shanba" in Android's Uzbek, so the converter has a word to change beside the typed ones.
 */
@RunWith(RobolectricTestRunner::class)
@Config(sdk = [35], qualifiers = "uz-w400dp-h3000dp")
class AttackTypedTextUzbekTest {
    @get:Rule
    val rule = createComposeRule()

    private val uzbek = Locale.forLanguageTag("uz-UZ")
    private val formatter = AttackTimeUiFormatter(
        locale = { uzbek },
        is24HourFormat = { true },
        deviceZone = { ZoneId.of("Asia/Tashkent") },
        bestDateTimePattern = { locale, skeleton ->
            DateFormat.getBestDateTimePattern(locale, skeleton)
        }
    )

    private fun typedDetails() = previewDetails().let { details ->
        val chocolate = TriggerUiModel.Custom(
            CustomTagUiModel("s", TagKindUiModel.Trigger, SHOKOLAD, archived = false)
        )
        val tea = SymptomUiModel.Custom(
            CustomTagUiModel("c", TagKindUiModel.Symptom, CHOY, archived = false)
        )
        val start = details.startEpochMillis + DAY
        details.copy(
            startEpochMillis = start,
            endEpochMillis = details.endEpochMillis?.plus(DAY),
            nowEpochMillis = details.nowEpochMillis + DAY,
            intensityPoints = emptyList(),
            symptomChoices = details.symptomChoices + tea,
            selectedSymptoms = setOf(tea),
            triggerChoices = details.triggerChoices + chocolate,
            selectedTriggers = setOf(chocolate),
            note = NOTE,
            intakes = listOf(
                AttackIntakeUiModel(
                    "i",
                    "m",
                    MEDICATION,
                    "o'z dozasi",
                    start + 60_000L,
                    "Asia/Tashkent"
                )
            )
        )
    }

    @Test
    fun `Given the Uzbek app then dates in the new letters and typed text as typed`() {
        rule.setContent {
            MigrelyTheme {
                AttackDetailsContents(
                    viewState = AttackDetailsViewStateUiModel.Ready(typedDetails()),
                    timeUiFormatter = formatter,
                    labels = AttackLabels.Default,
                    localState = AttackDetailsLocalState(
                        timeError = null,
                        safetyCardVisible = false,
                        onDismissSafetyCard = {},
                        onTimeErrorShown = {},
                        safetyCardArrivals = 0
                    ),
                    actions = previewActions
                )
            }
        }

        val texts = rule.onRoot(useUnmergedTree = true).allTexts()
        listOf(SHOKOLAD, CHOY, NOTE, MEDICATION, "o'z dozasi").forEach { typed ->
            assertTrue("$typed in $texts", texts.any { it.contains(typed) })
        }
        assertTrue(texts.toString(), texts.any { it.contains("şanba", ignoreCase = true) })
        assertFalse(texts.toString(), texts.any { it.contains("shanba", ignoreCase = true) })
        assertTrue(rule.onAllNodesWithText(NOTE).fetchSemanticsNodes().isNotEmpty())
    }
}

private fun SemanticsNodeInteraction.allTexts(): List<String> {
    val texts = mutableListOf<String>()
    fun visit(node: SemanticsNode) {
        node.config.getOrNull(SemanticsProperties.Text)?.forEach { texts += it.text }
        node.config.getOrNull(SemanticsProperties.EditableText)?.let { texts += it.text }
        node.config.getOrNull(SemanticsProperties.ContentDescription)?.let { texts += it }
        node.children.forEach(::visit)
    }
    visit(fetchSemanticsNode())
    return texts
}
