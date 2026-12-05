package com.migrely.app.attack.ui.view

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.selection.toggleable
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.unit.dp
import com.migrely.app.attack.ui.R
import com.migrely.app.attack.ui.mapper.AttackTimeUiFormatter
import com.migrely.app.attack.ui.model.TimeErrorReasonUiModel
import com.migrely.app.attack.ui.model.TimeErrorUiModel
import com.migrely.app.designsystem.layout.ownWords
import com.migrely.app.designsystem.layout.wordsShownOnly
import com.migrely.app.designsystem.picker.DatePickerLabels
import com.migrely.app.designsystem.picker.MigrelyDatePicker
import java.time.LocalDate

/** The first date the day picker offers, as the time pickers do (EARLIEST_START_MILLIS). */
private val EARLIEST_DATE: LocalDate = LocalDate.of(2000, 1, 1)

/**
 * The "All day" switch (BRD D308 (2), (11)): one row, one Tab stop, the whole row toggles. TalkBack hears the name, the
 * line under it, the role and the state. Disabled, the name keeps full contrast and the line under it gives the reason
 * (ux 326 section 3). An [error] from turning it on sits under it, with "Merge them" for an overlap.
 */
@Suppress("LongParameterList")
@Composable
internal fun AllDaySwitchRow(
    checked: Boolean,
    enabled: Boolean,
    error: TimeErrorUiModel?,
    zoneId: String,
    timeUiFormatter: AttackTimeUiFormatter,
    onCheckedChange: (Boolean) -> Unit,
    onMerge: ((TimeErrorReasonUiModel.Overlaps) -> Unit)? = null
) {
    val label = stringResource(R.string.time_all_day)
    Surface(
        shape = RoundedCornerShape(16.dp),
        color = MaterialTheme.colorScheme.surfaceContainer,
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 4.dp)
    ) {
        Column {
            Row(
                verticalAlignment = Alignment.Top,
                modifier = Modifier
                    .fillMaxWidth()
                    .heightIn(min = 56.dp)
                    .toggleable(
                        value = checked,
                        enabled = enabled,
                        role = Role.Switch,
                        onValueChange = onCheckedChange
                    )
                    .ownWords(label)
                    .padding(horizontal = 16.dp, vertical = 12.dp)
            ) {
                Column(
                    verticalArrangement = Arrangement.spacedBy(2.dp),
                    modifier = Modifier.weight(1f)
                ) {
                    Text(
                        text = label,
                        style = MaterialTheme.typography.bodyLarge,
                        color = MaterialTheme.colorScheme.onSurface,
                        modifier = Modifier.wordsShownOnly()
                    )
                    Text(
                        text = stringResource(
                            if (enabled) {
                                R.string.time_all_day_summary
                            } else {
                                R.string.time_all_day_not_today
                            }
                        ),
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
                Switch(
                    checked = checked,
                    onCheckedChange = null,
                    enabled = enabled,
                    modifier = Modifier.padding(start = 16.dp)
                )
            }
            if (error != null) TimeErrorLines(error, zoneId, timeUiFormatter, onMerge)
        }
    }
}

/** The day picker of an all-day migraine: from 1 January 2000 to [lastDate], yesterday (BRD D308 (3)). */
@Composable
internal fun AllDayDatePicker(
    date: LocalDate,
    lastDate: LocalDate,
    onConfirm: (LocalDate) -> Unit,
    onDismiss: () -> Unit
) {
    MigrelyDatePicker(
        initial = date.takeUnless { it.isAfter(lastDate) },
        firstDate = EARLIEST_DATE,
        lastDate = lastDate,
        labels = DatePickerLabels(
            title = stringResource(R.string.picker_date_title),
            confirm = stringResource(R.string.attack_picker_confirm),
            cancel = stringResource(R.string.attack_picker_cancel),
            none = stringResource(R.string.picker_date_none)
        ),
        onConfirm = onConfirm,
        onDismiss = onDismiss
    )
}
