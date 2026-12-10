package com.migrely.app.designsystem.language

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.migrely.app.designsystem.icon.MigrelyIcons
import com.migrely.app.designsystem.layout.ownWords
import com.migrely.app.designsystem.layout.wordsShownOnly
import com.migrely.app.designsystem.theme.MigrelyTheme

private val ROW_MIN_HEIGHT = 56.dp

/**
 * The Language row of Settings and of onboarding's step 1 (BRD D310, ux 170-language section 1, 180-uzbek U6): the
 * globe and the language's own name let a person who cannot read the screen find it. The whole row is one button that
 * says [title], then [value] in its own language ([OwnLanguageName.annotated]); with no [value] yet it shows and says
 * [title] alone. It opens a dialog, so it has no chevron. [horizontalPadding] lines the globe up with the page's edge.
 */
@Composable
fun LanguageRow(
    title: String,
    value: AnnotatedString?,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    horizontalPadding: Dp = 16.dp
) {
    Row(
        verticalAlignment = Alignment.CenterVertically,
        modifier = modifier
            .fillMaxWidth()
            .heightIn(min = ROW_MIN_HEIGHT)
            .clickable(role = Role.Button, onClick = onClick)
            .ownWords(title)
            .padding(horizontal = horizontalPadding, vertical = 12.dp)
    ) {
        Icon(
            MigrelyIcons.Language,
            contentDescription = null,
            tint = MaterialTheme.colorScheme.onSurfaceVariant,
            modifier = Modifier.padding(end = 16.dp)
        )
        Column(Modifier.weight(1f)) {
            // The row says both from its own node (#255).
            Text(
                text = title,
                style = MaterialTheme.typography.bodyLarge,
                color = MaterialTheme.colorScheme.onSurface,
                modifier = Modifier.wordsShownOnly()
            )
            if (value != null) {
                Text(
                    text = value,
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }
    }
}

@Preview(name = "Language row")
@Composable
private fun LanguageRowPreview() {
    MigrelyTheme {
        LanguageRow(title = "Language", value = OwnLanguageName.Uzbek.annotated(), onClick = {})
    }
}
