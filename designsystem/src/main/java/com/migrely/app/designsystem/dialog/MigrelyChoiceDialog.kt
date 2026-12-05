package com.migrely.app.designsystem.dialog

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.selection.selectableGroup
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.RadioButton
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.migrely.app.designsystem.language.OwnLanguageName
import com.migrely.app.designsystem.layout.PageScroll
import com.migrely.app.designsystem.theme.MigrelyTheme

/**
 * One choice of a few (ux 170-language section 1): the theme, the app's language and the PDF's language. Each choice is
 * one radio row, selectable as a whole, which TalkBack calls selected or not, and Tab and Enter pick. A pick applies at
 * once: [onChoose] runs once, however fast a second tap follows, and the caller closes the dialog (EC-L10N-60);
 * [cancelLabel] and Back change nothing. The choices scroll at
 * 200% font or in landscape while the title and the button stay ([note] scrolls with them). A [label] can carry its own
 * language for TalkBack ([OwnLanguageName.annotated]).
 */
@Composable
fun <T> MigrelyChoiceDialog(
    title: String,
    choices: List<T>,
    chosen: T?,
    label: @Composable (T) -> AnnotatedString,
    cancelLabel: String,
    onChoose: (T) -> Unit,
    onDismiss: () -> Unit,
    note: String? = null
) {
    // Read and written on the main thread, in the click itself, so a second click in the same frame finds it.
    val chose = remember { BooleanArray(1) }
    MigrelyAlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(title) },
        paneTitle = title,
        text = {
            // Through the page scroll, with exact bounds, so TalkBack moves through the choices and on (#255, D193).
            PageScroll {
                Column(Modifier.pageScroll(rememberScrollState())) {
                    Column(Modifier.selectableGroup()) {
                        choices.forEach { choice ->
                            ChoiceRow(label(choice), selected = choice == chosen) {
                                if (!chose[0]) {
                                    chose[0] = true
                                    onChoose(choice)
                                }
                            }
                        }
                    }
                    if (note != null) {
                        Text(
                            text = note,
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            modifier = Modifier.padding(top = 12.dp)
                        )
                    }
                }
            }
        },
        confirmButton = { TextButton(onClick = onDismiss) { Text(cancelLabel) } }
    )
}

@Composable
private fun ChoiceRow(label: AnnotatedString, selected: Boolean, onClick: () -> Unit) {
    Row(
        verticalAlignment = Alignment.CenterVertically,
        modifier = Modifier
            .fillMaxWidth()
            .heightIn(min = 48.dp)
            .selectable(selected = selected, role = Role.RadioButton, onClick = onClick)
    ) {
        RadioButton(selected = selected, onClick = null)
        Text(
            text = label,
            style = MaterialTheme.typography.bodyLarge,
            modifier = Modifier.padding(start = 16.dp)
        )
    }
}

@Preview(name = "Choice, own language names")
@Composable
private fun MigrelyChoiceDialogPreview() {
    MigrelyTheme {
        MigrelyChoiceDialog(
            title = "Language",
            choices = listOf(null) + OwnLanguageName.entries,
            chosen = OwnLanguageName.English,
            label = { it?.annotated() ?: AnnotatedString("Match the phone") },
            cancelLabel = "Cancel",
            onChoose = {},
            onDismiss = {}
        )
    }
}
