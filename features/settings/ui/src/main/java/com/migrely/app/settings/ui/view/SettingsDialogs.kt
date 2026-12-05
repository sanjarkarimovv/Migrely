package com.migrely.app.settings.ui.view

import androidx.compose.runtime.Composable
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.tooling.preview.Preview
import com.migrely.app.designsystem.dialog.MigrelyChoiceDialog
import com.migrely.app.designsystem.theme.MigrelyTheme
import com.migrely.app.settings.ui.R
import com.migrely.app.settings.ui.model.AppLanguageUiModel
import com.migrely.app.settings.ui.model.ThemeUiModel

/** Dark, Light or Match the phone (BRD D94); a choice applies at once and closes the dialog. */
@Composable
internal fun ThemeDialog(
    current: ThemeUiModel,
    onChoose: (ThemeUiModel) -> Unit,
    onDismiss: () -> Unit
) {
    MigrelyChoiceDialog(
        title = stringResource(R.string.settings_theme),
        choices = ThemeUiModel.entries,
        chosen = current,
        label = { AnnotatedString(stringResource(it.label())) },
        cancelLabel = stringResource(R.string.settings_cancel),
        onChoose = onChoose,
        onDismiss = onDismiss,
        note = stringResource(R.string.settings_theme_note)
    )
}

/**
 * Match the phone, then the five languages by their own names (BRD D310, ux 170-language section 1). A pick applies at
 * once and closes the dialog; picking the current one changes nothing.
 */
@Composable
internal fun LanguageDialog(
    current: AppLanguageUiModel,
    onChoose: (AppLanguageUiModel) -> Unit,
    onDismiss: () -> Unit
) {
    MigrelyChoiceDialog(
        title = stringResource(R.string.settings_language),
        choices = AppLanguageUiModel.entries,
        chosen = current,
        label = { it.label() },
        cancelLabel = stringResource(R.string.settings_cancel),
        onChoose = onChoose,
        onDismiss = onDismiss
    )
}

@Preview(name = "Theme")
@Composable
private fun ThemeDialogPreview() {
    MigrelyTheme {
        ThemeDialog(current = ThemeUiModel.System, onChoose = {}, onDismiss = {})
    }
}

@Preview(name = "Language")
@Composable
private fun LanguageDialogPreview() {
    MigrelyTheme {
        LanguageDialog(current = AppLanguageUiModel.Spanish, onChoose = {}, onDismiss = {})
    }
}
