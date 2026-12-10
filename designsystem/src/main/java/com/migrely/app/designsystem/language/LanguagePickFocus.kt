package com.migrely.app.designsystem.language

import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.MutableState
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.focus.FocusRequester

/**
 * Brings focus back to the Language row ([LanguageRow]) once its screen, Settings or onboarding's step 1, is recreated
 * in a language just picked, so the person lands where they were and hears the new value (ux 170-language section 1,
 * 180-uzbek U6). The mark is kept in the saved state; only a composition restored from it moves focus, once the row is
 * shown ([ready]), never the one that made the pick. A pick that is not applied clears it, so a later rotation does not
 * move focus.
 */
class LanguagePickFocus(private val mark: MutableState<Boolean>) {
    fun onPicked() {
        mark.value = true
    }

    fun onNotApplied() {
        mark.value = false
    }
}

@Composable
fun rememberLanguagePickFocus(ready: Boolean, row: FocusRequester): LanguagePickFocus {
    val mark = rememberSaveable { mutableStateOf(false) }
    val restoredAfterPick = remember { mark.value }
    LaunchedEffect(restoredAfterPick, ready) {
        if (restoredAfterPick && ready) {
            mark.value = false
            row.requestFocus()
        }
    }
    return remember(mark) { LanguagePickFocus(mark) }
}
