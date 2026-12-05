package com.migrely.app.attack.ui.view

import androidx.compose.animation.animateContentSize
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.pluralStringResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.LiveRegionMode
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.liveRegion
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.dp
import com.migrely.app.attack.ui.R
import com.migrely.app.attack.ui.mapper.AttackTimeUiFormatter
import com.migrely.app.attack.ui.model.AllDaySwitchUiModel
import com.migrely.app.attack.ui.model.AttackDetailsUiModel
import com.migrely.app.attack.ui.model.AttackRangeUiModel
import com.migrely.app.attack.ui.model.TimeErrorReasonUiModel
import com.migrely.app.attack.ui.model.TimeErrorUiModel
import com.migrely.app.attack.ui.model.TimeFieldUiModel
import com.migrely.app.designsystem.format.capitalizedStart
import com.migrely.app.designsystem.motion.rememberReduceMotion
import com.migrely.app.designsystem.picker.DateTimePickerLabels
import com.migrely.app.designsystem.picker.MigrelyDateTimePicker
import java.time.LocalDate
import java.time.ZoneId

internal const val MILLIS_PER_MINUTE = 60_000L
private const val MINUTES_PER_HOUR = 60L
private const val MINUTES_PER_DAY = 24 * 60L

/** The clock tolerance of the domain (BRD EC-ATK-03), so the pickers allow what the domain accepts. */
internal const val CLOCK_TOLERANCE_MILLIS = 5 * MILLIS_PER_MINUTE

/** The earliest start a picker offers; attacks are never logged this far back. */
internal val EARLIEST_START_MILLIS = LocalDate.of(
    2000,
    1,
    1
).atStartOfDay(ZoneId.of("UTC")).toInstant().toEpochMilli()

/**
 * Start, end and duration (BRD EC-ATK-03, EC-ATK-04). The pickers keep each time inside what the domain accepts; a
 * rejection the pickers cannot foresee, such as an overlap, shows as an inline error under the time.
 */
@Composable
internal fun TimeSection(
    details: AttackDetailsUiModel,
    timeUiFormatter: AttackTimeUiFormatter,
    timeError: TimeErrorUiModel?,
    actions: AttackDetailsActions
) {
    var picking by rememberSaveable(details.id) { mutableStateOf<TimeFieldUiModel?>(null) }
    // Read when a picker opens, so a screen left open for a while still allows the current time.
    val openedAt = remember(picking) { System.currentTimeMillis() }
    val allDay = details.allDay
    val onMerge: (TimeErrorReasonUiModel.Overlaps) -> Unit = { overlap ->
        actions.onMerge(overlap.requestedStartEpochMillis, overlap.requestedEndEpochMillis)
    }
    // The rows under the switch change with a gentle ease, at once with reduced motion (ux 326 section 2).
    val ease = if (rememberReduceMotion()) Modifier else Modifier.animateContentSize()
    Column(modifier = ease) {
        SectionTitle(stringResource(R.string.section_time))
        if (allDay != AllDaySwitchUiModel.NotOffered) {
            AllDaySwitchRow(
                checked = allDay is AllDaySwitchUiModel.On,
                enabled = allDay != AllDaySwitchUiModel.NotYet,
                // While on, its errors sit under the date it is about.
                error = timeError?.takeIf {
                    it.field == TimeFieldUiModel.AllDay && allDay !is AllDaySwitchUiModel.On
                },
                zoneId = details.startZoneId,
                timeUiFormatter = timeUiFormatter,
                onCheckedChange = actions.onAllDay,
                onMerge = onMerge
            )
        }
        if (allDay is AllDaySwitchUiModel.On) {
            val dateText = timeUiFormatter.formatDate(allDay.date)
            TimeRow(
                label = stringResource(R.string.time_date),
                value = dateText,
                description = stringResource(R.string.time_change_date, dateText),
                error = timeError,
                zoneId = details.startZoneId,
                timeUiFormatter = timeUiFormatter,
                onClick = { picking = TimeFieldUiModel.AllDay },
                onMerge = onMerge
            )
        } else {
            TimedRows(details, timeUiFormatter, timeError, onMerge) { picking = it }
        }
    }
    TimePicker(picking, details, openedAt, actions) { picking = null }
}

/** Started, Ended and the duration, as before "All day" (BRD EC-ATK-03, EC-ATK-04). */
@Composable
private fun TimedRows(
    details: AttackDetailsUiModel,
    timeUiFormatter: AttackTimeUiFormatter,
    timeError: TimeErrorUiModel?,
    onMerge: (TimeErrorReasonUiModel.Overlaps) -> Unit,
    onPick: (TimeFieldUiModel) -> Unit
) {
    val end = details.endEpochMillis
    val startText = timeUiFormatter.formatDateTime(details.startEpochMillis, details.startZoneId)
    TimeRow(
        label = stringResource(R.string.time_started),
        value = startText,
        description = stringResource(R.string.time_change_start, startText),
        error = timeError?.takeIf { it.field == TimeFieldUiModel.Start },
        zoneId = details.startZoneId,
        timeUiFormatter = timeUiFormatter,
        onClick = { onPick(TimeFieldUiModel.Start) },
        onMerge = onMerge
    )
    if (end == null) {
        TimeRow(
            label = stringResource(R.string.time_ended),
            value = stringResource(R.string.time_in_progress),
            description = null,
            error = null,
            zoneId = details.startZoneId,
            timeUiFormatter = timeUiFormatter,
            onClick = null
        )
    } else {
        val endText = timeUiFormatter.formatDateTime(end, details.startZoneId)
        TimeRow(
            label = stringResource(R.string.time_ended),
            value = endText,
            description = stringResource(R.string.time_change_end, endText),
            error = timeError?.takeIf { it.field == TimeFieldUiModel.End },
            zoneId = details.startZoneId,
            timeUiFormatter = timeUiFormatter,
            onClick = { onPick(TimeFieldUiModel.End) },
            onMerge = onMerge
        )
    }
    val duration = durationText((end ?: details.nowEpochMillis) - details.startEpochMillis)
    Text(
        text = stringResource(
            if (end == null) R.string.time_duration_so_far else R.string.time_duration,
            duration
        ),
        style = MaterialTheme.typography.bodyMedium.copy(fontFeatureSettings = "tnum"),
        color = MaterialTheme.colorScheme.onSurfaceVariant,
        modifier = Modifier.padding(top = 8.dp, start = 4.dp)
    )
}

/** The picker of [picking]: a start, an end, or the date of an all-day migraine. */
@Composable
private fun TimePicker(
    picking: TimeFieldUiModel?,
    details: AttackDetailsUiModel,
    openedAt: Long,
    actions: AttackDetailsActions,
    onClose: () -> Unit
) {
    val end = details.endEpochMillis
    val zone = zoneOf(details.startZoneId)
    when (picking) {
        TimeFieldUiModel.Start -> MigrelyDateTimePicker(
            initialEpochMillis = details.startEpochMillis,
            minEpochMillis = EARLIEST_START_MILLIS,
            // Strictly before the end: the picker works in whole minutes, the stored end may have seconds. Never after
            // now: the clock tolerance is for ends only (QA #89).
            maxEpochMillis = minOf(end?.minus(1) ?: Long.MAX_VALUE, openedAt),
            zoneId = zone,
            // The message names whichever limit applies: the end, or now (review finding).
            labels = pickerLabels(
                R.string.picker_start_title,
                if (end != null && end - 1 <= openedAt) {
                    R.string.picker_start_out_of_range
                } else {
                    R.string.picker_past_start_out_of_range
                }
            ),
            onConfirm = { start ->
                onClose()
                // Confirming the minute already shown keeps the stored time and its seconds.
                if (!sameMinute(start, details.startEpochMillis)) actions.onStartPicked(start)
            },
            onDismiss = onClose
        )

        TimeFieldUiModel.End -> MigrelyDateTimePicker(
            initialEpochMillis = end ?: openedAt,
            minEpochMillis = details.startEpochMillis + 1,
            maxEpochMillis = openedAt + CLOCK_TOLERANCE_MILLIS,
            zoneId = zone,
            labels = pickerLabels(R.string.picker_end_title, R.string.picker_end_out_of_range),
            onConfirm = { newEnd ->
                onClose()
                if (end == null || !sameMinute(newEnd, end)) actions.onEndPicked(newEnd)
            },
            onDismiss = onClose
        )

        TimeFieldUiModel.AllDay -> {
            val allDay = details.allDay
            if (allDay is AllDaySwitchUiModel.On) {
                AllDayDatePicker(
                    date = allDay.date,
                    lastDate = allDay.latestDate,
                    onConfirm = { date ->
                        onClose()
                        // The same date again changes nothing (EC-ATK-37).
                        if (date != allDay.date) actions.onAllDayDatePicked(date)
                    },
                    onDismiss = onClose
                )
            } else {
                // The attack stopped being all day while the picker was open, for example by Undo.
                LaunchedEffect(Unit) { onClose() }
            }
        }

        null -> Unit
    }
}

/**
 * One time with its label, shared by the details and add screens. An inline [error] sits under it and is announced;
 * an overlap offers "Merge them" when [onMerge] is given (BRD EC-ATK-05).
 */
@Suppress("LongParameterList")
@Composable
internal fun TimeRow(
    label: String,
    value: String,
    description: String?,
    error: TimeErrorUiModel?,
    zoneId: String,
    timeUiFormatter: AttackTimeUiFormatter,
    onClick: (() -> Unit)?,
    onMerge: ((TimeErrorReasonUiModel.Overlaps) -> Unit)? = null,
    rowModifier: Modifier = Modifier
) {
    Surface(
        shape = RoundedCornerShape(16.dp),
        color = MaterialTheme.colorScheme.surfaceContainer,
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 4.dp)
    ) {
        Column {
            Column(
                modifier = rowModifier
                    .then(
                        if (onClick == null) {
                            Modifier
                        } else {
                            Modifier.clickable(role = Role.Button, onClick = onClick)
                        }
                    )
                    .then(
                        if (description == null) {
                            Modifier
                        } else {
                            Modifier.semantics { contentDescription = description }
                        }
                    )
                    .fillMaxWidth()
                    .heightIn(min = 56.dp)
                    .padding(horizontal = 16.dp, vertical = 12.dp)
            ) {
                // One spoken name (BRD D181 (2)): a row with a description says only that ("Change when
                // it started, now …"); a row without one, the Ended row of an attack in progress, is
                // read by its texts.
                val shown = if (description == null) Modifier else Modifier.clearAndSetSemantics { }
                // The label sits above the value, so a long date never squeezes the label at large font sizes.
                Text(
                    text = label,
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = shown
                )
                // The value opens its line, so a Spanish weekday starts upper case (design D3).
                Text(
                    text = capitalizedStart(value),
                    style = MaterialTheme.typography.bodyLarge.copy(fontFeatureSettings = "tnum"),
                    color = if (onClick == null) {
                        MaterialTheme.colorScheme.onSurfaceVariant
                    } else {
                        MaterialTheme.colorScheme.primary
                    },
                    modifier = shown.padding(top = 2.dp)
                )
            }
            if (error != null) TimeErrorLines(error, zoneId, timeUiFormatter, onMerge)
        }
    }
}

/**
 * An inline error under a row, announced; an overlap offers "Merge them" when [onMerge] is given and the overlap is
 * mergeable (BRD EC-ATK-05; a new all-day date never merges, EC-ATK-37).
 */
@Composable
internal fun TimeErrorLines(
    error: TimeErrorUiModel,
    zoneId: String,
    timeUiFormatter: AttackTimeUiFormatter,
    onMerge: ((TimeErrorReasonUiModel.Overlaps) -> Unit)?
) {
    Column(modifier = Modifier.padding(start = 16.dp, end = 16.dp, bottom = 12.dp)) {
        Text(
            text = errorText(error.reason, zoneId, timeUiFormatter),
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.error,
            modifier = Modifier.semantics { liveRegion = LiveRegionMode.Polite }
        )
        val reason = error.reason
        if (onMerge != null && reason is TimeErrorReasonUiModel.Overlaps && reason.mergeable) {
            TextButton(
                onClick = { onMerge(reason) },
                modifier = Modifier.heightIn(min = 48.dp)
            ) {
                Text(
                    text = stringResource(R.string.time_merge),
                    style = MaterialTheme.typography.labelLarge
                )
            }
        }
    }
}

@Composable
private fun errorText(
    reason: TimeErrorReasonUiModel,
    zone: String,
    timeUiFormatter: AttackTimeUiFormatter
): String = when (reason) {
    TimeErrorReasonUiModel.InFuture -> stringResource(R.string.time_error_in_future)
    TimeErrorReasonUiModel.EndBeforeStart ->
        stringResource(R.string.time_error_end_before_start)
    is TimeErrorReasonUiModel.Overlaps -> overlapText(reason.attacks, zone, timeUiFormatter)
}

/** Names every overlapping attack in [zone], like every other time on the screen (BRD EC-ATK-15). */
@Composable
internal fun overlapText(
    attacks: List<AttackRangeUiModel>,
    zone: String,
    timeUiFormatter: AttackTimeUiFormatter
): String {
    val single = attacks.singleOrNull()
    if (single != null) {
        val start = timeUiFormatter.formatDateTime(single.startEpochMillis, zone)
        val end = single.endEpochMillis
        return if (end == null) {
            stringResource(R.string.time_error_overlaps_in_progress, start)
        } else {
            stringResource(
                R.string.time_error_overlaps,
                start,
                timeUiFormatter.formatWithinAttack(end, single.startEpochMillis, zone)
            )
        }
    }
    val ranges = attacks.map { attack ->
        val start = timeUiFormatter.formatDateTime(attack.startEpochMillis, zone)
        val end = attack.endEpochMillis
        if (end == null) {
            stringResource(R.string.overlap_range_in_progress, start)
        } else {
            stringResource(
                R.string.overlap_range,
                start,
                timeUiFormatter.formatWithinAttack(end, attack.startEpochMillis, zone)
            )
        }
    }
    return pluralStringResource(
        R.plurals.time_error_overlaps_many,
        attacks.size,
        attacks.size,
        ranges.joinToString(stringResource(R.string.overlap_separator))
    )
}

@Composable
internal fun pickerLabels(title: Int, outOfRange: Int) = DateTimePickerLabels(
    title = stringResource(title),
    next = stringResource(R.string.attack_picker_next),
    cancel = stringResource(R.string.attack_picker_cancel),
    confirm = stringResource(R.string.attack_picker_confirm),
    outOfRange = stringResource(outOfRange)
)

@Composable
internal fun durationText(millis: Long): String {
    val minutes = (millis / MILLIS_PER_MINUTE).coerceAtLeast(0)
    return when {
        minutes < MINUTES_PER_HOUR -> stringResource(R.string.duration_minutes, minutes.toInt())
        minutes < MINUTES_PER_DAY -> stringResource(
            R.string.duration_hours_minutes,
            (minutes / MINUTES_PER_HOUR).toInt(),
            (minutes % MINUTES_PER_HOUR).toInt()
        )

        else -> stringResource(
            R.string.duration_days_hours,
            (minutes / MINUTES_PER_DAY).toInt(),
            ((minutes % MINUTES_PER_DAY) / MINUTES_PER_HOUR).toInt()
        )
    }
}

private fun sameMinute(first: Long, second: Long) =
    first / MILLIS_PER_MINUTE == second / MILLIS_PER_MINUTE

internal fun zoneOf(id: String): ZoneId = try {
    ZoneId.of(id)
} catch (_: java.time.DateTimeException) {
    ZoneId.systemDefault()
}
