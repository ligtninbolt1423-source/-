package com.example.ui.components

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.Computer
import androidx.compose.material.icons.rounded.DeleteSweep
import androidx.compose.material.icons.rounded.HomeWork
import androidx.compose.material.icons.rounded.HourglassEmpty
import androidx.compose.material.icons.rounded.MenuBook
import androidx.compose.material.icons.rounded.Pause
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.Save
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.model.LiveTimerState
import com.example.model.TimeCategory
import com.example.model.TimeEntry
import com.example.model.TimeFormatting
import com.example.model.TrackerConstants
import com.example.ui.theme.LocalTrackerColors

private data class QuickChipSpec(
    val label: String,
    val hours: String,
    val mins: String,
)

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun ZoneTrackerCard(
    category: TimeCategory,
    totalUsedSec: Long,
    entries: List<TimeEntry>,
    timer: LiveTimerState,
    onToggleTimer: () -> Unit,
    onSaveLiveTimer: (note: String) -> Unit,
    onAddManual: (hours: String, mins: String, note: String, isQuick: Boolean) -> Boolean,
    onDeleteEntry: (Long) -> Unit,
    onRequestClearCategory: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val colors = LocalTrackerColors.current
    val tagKey = category.name.lowercase()

    var hoursText by rememberSaveable(category.name) { mutableStateOf("") }
    var minsText by rememberSaveable(category.name) { mutableStateOf("") }
    var noteText by rememberSaveable(category.name) { mutableStateOf("") }

    val accent = when (category) {
        TimeCategory.PC -> colors.pc
        TimeCategory.STUDY -> colors.study
        TimeCategory.HOME -> colors.home
    }
    val softAccent = when (category) {
        TimeCategory.PC -> colors.pcSoft
        TimeCategory.STUDY -> colors.studySoft
        TimeCategory.HOME -> colors.homeSoft
    }
    val onAccent = when (category) {
        TimeCategory.PC -> colors.onPc
        TimeCategory.STUDY -> colors.onStudy
        TimeCategory.HOME -> colors.onHome
    }
    val icon = when (category) {
        TimeCategory.PC -> Icons.Rounded.Computer
        TimeCategory.STUDY -> Icons.Rounded.MenuBook
        TimeCategory.HOME -> Icons.Rounded.HomeWork
    }

    val isOverPc = category == TimeCategory.PC && totalUsedSec > TrackerConstants.PC_LIMIT_SEC
    val pcPct = ((totalUsedSec.toFloat() / TrackerConstants.PC_LIMIT_SEC.toFloat()) * 100f)
        .coerceIn(0f, 100f)
    val isWarnPc = category == TimeCategory.PC && (isOverPc || pcPct >= 85f)

    val progressFraction = when (category) {
        TimeCategory.PC -> (totalUsedSec.toFloat() / TrackerConstants.PC_LIMIT_SEC.toFloat()).coerceIn(0f, 1f)
        TimeCategory.STUDY -> (totalUsedSec.toFloat() / TrackerConstants.STUDY_GOAL_SEC.toFloat()).coerceIn(0f, 1f)
        TimeCategory.HOME -> (totalUsedSec.toFloat() / TrackerConstants.HOME_GOAL_SEC.toFloat()).coerceIn(0f, 1f)
    }
    val animatedProgress by animateFloatAsState(
        targetValue = progressFraction,
        animationSpec = spring(),
        label = "progress_$tagKey",
    )
    val barColor by animateColorAsState(
        targetValue = if (isWarnPc) colors.danger else accent,
        label = "bar_color_$tagKey",
    )

    val quickChips = when (category) {
        TimeCategory.PC -> listOf(
            QuickChipSpec("+30 د", "0", "30"),
            QuickChipSpec("+1 س", "1", "0"),
            QuickChipSpec("+2 س", "2", "0"),
        )
        TimeCategory.STUDY -> listOf(
            QuickChipSpec("+25 د", "0", "25"),
            QuickChipSpec("+45 د", "0", "45"),
            QuickChipSpec("+1 س", "1", "0"),
        )
        TimeCategory.HOME -> listOf(
            QuickChipSpec("+15 د", "0", "15"),
            QuickChipSpec("+30 د", "0", "30"),
            QuickChipSpec("+1 س", "1", "0"),
        )
    }

    Surface(
        modifier = modifier
            .fillMaxWidth()
            .testTag("zone_card_$tagKey"),
        shape = MaterialTheme.shapes.large,
        color = MaterialTheme.colorScheme.surface,
        border = BorderStroke(1.dp, colors.border),
        tonalElevation = 2.dp,
    ) {
        Column(modifier = Modifier.fillMaxWidth()) {
            // Top 4dp accent bar
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(4.dp)
                    .background(accent),
            )

            Column(
                modifier = Modifier.padding(18.dp),
                verticalArrangement = Arrangement.spacedBy(14.dp),
            ) {
                // Header
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Row(
                        modifier = Modifier.weight(1f),
                        horizontalArrangement = Arrangement.spacedBy(10.dp),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Box(
                            modifier = Modifier
                                .size(44.dp)
                                .clip(RoundedCornerShape(13.dp))
                                .background(softAccent),
                            contentAlignment = Alignment.Center,
                        ) {
                            Icon(
                                imageVector = icon,
                                contentDescription = null,
                                tint = accent,
                                modifier = Modifier.size(24.dp),
                            )
                        }
                        Column {
                            Text(
                                text = stringResource(
                                    when (category) {
                                        TimeCategory.PC -> R.string.card_pc_title
                                        TimeCategory.STUDY -> R.string.card_study_title
                                        TimeCategory.HOME -> R.string.card_home_title
                                    }
                                ),
                                style = MaterialTheme.typography.titleMedium,
                                color = MaterialTheme.colorScheme.onSurface,
                            )
                            Text(
                                text = stringResource(
                                    when (category) {
                                        TimeCategory.PC -> R.string.card_pc_subtitle
                                        TimeCategory.STUDY -> R.string.card_study_subtitle
                                        TimeCategory.HOME -> R.string.card_home_subtitle
                                    }
                                ),
                                style = MaterialTheme.typography.bodySmall,
                                color = colors.muted,
                            )
                        }
                    }

                    val pillBg = if (isWarnPc) colors.dangerSoft else softAccent
                    val pillColor = if (isWarnPc) colors.danger else accent
                    val pillText = when (category) {
                        TimeCategory.PC -> when {
                            isOverPc -> stringResource(R.string.card_pc_pill_over)
                            pcPct >= 85f -> stringResource(R.string.card_pc_pill_near)
                            else -> stringResource(R.string.card_pc_pill_normal)
                        }
                        TimeCategory.STUDY -> stringResource(R.string.card_study_pill)
                        TimeCategory.HOME -> stringResource(R.string.card_home_pill, entries.size)
                    }

                    Surface(
                        shape = CircleShape,
                        color = pillBg,
                    ) {
                        Text(
                            text = pillText,
                            style = MaterialTheme.typography.labelMedium,
                            color = pillColor,
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp),
                        )
                    }
                }

                // Main Time Display Box
                Surface(
                    modifier = Modifier.fillMaxWidth(),
                    shape = MaterialTheme.shapes.medium,
                    color = colors.surfaceElevated,
                    border = BorderStroke(1.dp, colors.border),
                ) {
                    Column(
                        modifier = Modifier.padding(16.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(8.dp),
                    ) {
                        val mainDisplayValue = if (category == TimeCategory.PC) {
                            TimeFormatting.formatHMS(TrackerConstants.PC_LIMIT_SEC - totalUsedSec)
                        } else {
                            TimeFormatting.formatHMS(totalUsedSec)
                        }
                        val mainColor = if (isOverPc) colors.danger else accent

                        CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Ltr) {
                            Text(
                                text = mainDisplayValue,
                                style = MaterialTheme.typography.displayLarge,
                                color = mainColor,
                                modifier = Modifier.testTag("main_time_$tagKey"),
                            )
                        }

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                        ) {
                            when (category) {
                                TimeCategory.PC -> {
                                    Text(
                                        text = stringResource(
                                            R.string.card_pc_consumed,
                                            TimeFormatting.formatHMS(totalUsedSec),
                                        ),
                                        style = MaterialTheme.typography.bodySmall.copy(fontFeatureSettings = "tnum"),
                                        color = colors.muted,
                                    )
                                    Text(
                                        text = "${pcPct.toInt()}%",
                                        style = MaterialTheme.typography.bodySmall.copy(fontFeatureSettings = "tnum"),
                                        color = if (isWarnPc) colors.danger else colors.muted,
                                        fontWeight = FontWeight.Bold,
                                    )
                                }
                                TimeCategory.STUDY -> {
                                    Text(
                                        text = stringResource(R.string.card_study_sessions, entries.size),
                                        style = MaterialTheme.typography.bodySmall,
                                        color = colors.muted,
                                    )
                                    Text(
                                        text = stringResource(R.string.card_study_goal),
                                        style = MaterialTheme.typography.bodySmall,
                                        color = colors.muted,
                                    )
                                }
                                TimeCategory.HOME -> {
                                    Text(
                                        text = stringResource(R.string.card_home_tasks, entries.size),
                                        style = MaterialTheme.typography.bodySmall,
                                        color = colors.muted,
                                    )
                                    Text(
                                        text = stringResource(R.string.card_home_total_label),
                                        style = MaterialTheme.typography.bodySmall,
                                        color = colors.muted,
                                    )
                                }
                            }
                        }

                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(8.dp)
                                .clip(CircleShape)
                                .background(colors.trackBg),
                        ) {
                            Box(
                                modifier = Modifier
                                    .fillMaxWidth(animatedProgress)
                                    .fillMaxHeight()
                                    .clip(CircleShape)
                                    .background(barColor),
                            )
                        }
                    }
                }

                // Live Stopwatch Bar
                Surface(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(14.dp),
                    color = colors.surfaceElevated,
                    border = BorderStroke(
                        width = 1.dp,
                        color = if (timer.running) accent.copy(alpha = 0.55f) else colors.border,
                    ),
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 12.dp, vertical = 10.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(6.dp),
                            ) {
                                if (timer.running) {
                                    Box(
                                        modifier = Modifier
                                            .size(8.dp)
                                            .clip(CircleShape)
                                            .background(accent),
                                    )
                                }
                                Text(
                                    text = stringResource(
                                        when (category) {
                                            TimeCategory.PC -> R.string.card_pc_live_label
                                            TimeCategory.STUDY -> R.string.card_study_live_label
                                            TimeCategory.HOME -> R.string.card_home_live_label
                                        }
                                    ),
                                    style = MaterialTheme.typography.labelSmall,
                                    color = colors.muted,
                                )
                            }
                            CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Ltr) {
                                Text(
                                    text = TimeFormatting.formatHMS(timer.elapsedSec),
                                    style = MaterialTheme.typography.titleMedium.copy(fontFeatureSettings = "tnum"),
                                    color = if (timer.running) accent else MaterialTheme.colorScheme.onSurface,
                                    modifier = Modifier.testTag("live_clock_$tagKey"),
                                )
                            }
                        }

                        Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                            Button(
                                onClick = onToggleTimer,
                                modifier = Modifier
                                    .minimumInteractiveComponentSize()
                                    .testTag("toggle_timer_$tagKey"),
                                shape = RoundedCornerShape(10.dp),
                                contentPadding = PaddingValues(horizontal = 12.dp, vertical = 8.dp),
                                colors = ButtonDefaults.buttonColors(
                                    containerColor = accent,
                                    contentColor = onAccent,
                                ),
                            ) {
                                Icon(
                                    imageVector = if (timer.running) Icons.Rounded.Pause else Icons.Rounded.PlayArrow,
                                    contentDescription = null,
                                    modifier = Modifier.size(18.dp),
                                )
                                Spacer(Modifier.width(4.dp))
                                Text(
                                    text = stringResource(if (timer.running) R.string.btn_pause else R.string.btn_start),
                                    style = MaterialTheme.typography.labelMedium,
                                )
                            }

                            OutlinedButton(
                                onClick = {
                                    onSaveLiveTimer(noteText)
                                    noteText = ""
                                },
                                modifier = Modifier
                                    .minimumInteractiveComponentSize()
                                    .testTag("save_live_timer_$tagKey"),
                                shape = RoundedCornerShape(10.dp),
                                contentPadding = PaddingValues(horizontal = 10.dp, vertical = 8.dp),
                                border = BorderStroke(1.dp, colors.border),
                                colors = ButtonDefaults.outlinedButtonColors(
                                    containerColor = MaterialTheme.colorScheme.surface,
                                    contentColor = MaterialTheme.colorScheme.onSurface,
                                ),
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.Save,
                                    contentDescription = null,
                                    modifier = Modifier.size(16.dp),
                                )
                                Spacer(Modifier.width(4.dp))
                                Text(
                                    text = stringResource(
                                        if (category == TimeCategory.PC) R.string.btn_save else R.string.btn_add_timer
                                    ),
                                    style = MaterialTheme.typography.labelMedium,
                                )
                            }
                        }
                    }
                }

                // Manual Entry Inputs
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                    ) {
                        OutlinedTextField(
                            value = hoursText,
                            onValueChange = { value ->
                                if (value.length <= 2 && value.all { it.isDigit() }) {
                                    hoursText = value
                                }
                            },
                            label = { Text(stringResource(R.string.label_hours)) },
                            placeholder = { Text(if (category == TimeCategory.STUDY) "1" else "0") },
                            singleLine = true,
                            keyboardOptions = KeyboardOptions(
                                keyboardType = KeyboardType.Number,
                                imeAction = ImeAction.Next,
                            ),
                            shape = RoundedCornerShape(12.dp),
                            colors = OutlinedTextFieldDefaults.colors(
                                focusedBorderColor = accent,
                                unfocusedBorderColor = colors.border,
                                focusedContainerColor = colors.surfaceElevated,
                                unfocusedContainerColor = colors.surfaceElevated,
                            ),
                            modifier = Modifier
                                .weight(1f)
                                .testTag("input_hours_$tagKey"),
                        )

                        OutlinedTextField(
                            value = minsText,
                            onValueChange = { value ->
                                if (value.length <= 2 && value.all { it.isDigit() }) {
                                    minsText = value
                                }
                            },
                            label = { Text(stringResource(R.string.label_minutes)) },
                            placeholder = {
                                Text(
                                    when (category) {
                                        TimeCategory.PC -> "30"
                                        TimeCategory.STUDY -> "0"
                                        TimeCategory.HOME -> "20"
                                    }
                                )
                            },
                            singleLine = true,
                            keyboardOptions = KeyboardOptions(
                                keyboardType = KeyboardType.Number,
                                imeAction = ImeAction.Next,
                            ),
                            shape = RoundedCornerShape(12.dp),
                            colors = OutlinedTextFieldDefaults.colors(
                                focusedBorderColor = accent,
                                unfocusedBorderColor = colors.border,
                                focusedContainerColor = colors.surfaceElevated,
                                unfocusedContainerColor = colors.surfaceElevated,
                            ),
                            modifier = Modifier
                                .weight(1f)
                                .testTag("input_mins_$tagKey"),
                        )
                    }

                    OutlinedTextField(
                        value = noteText,
                        onValueChange = { noteText = it },
                        label = {
                            Text(
                                stringResource(
                                    when (category) {
                                        TimeCategory.PC -> R.string.card_pc_note_label
                                        TimeCategory.STUDY -> R.string.card_study_note_label
                                        TimeCategory.HOME -> R.string.card_home_note_label
                                    }
                                )
                            )
                        },
                        placeholder = {
                            Text(
                                stringResource(
                                    when (category) {
                                        TimeCategory.PC -> R.string.card_pc_note_hint
                                        TimeCategory.STUDY -> R.string.card_study_note_hint
                                        TimeCategory.HOME -> R.string.card_home_note_hint
                                    }
                                )
                            )
                        },
                        singleLine = true,
                        keyboardOptions = KeyboardOptions(imeAction = ImeAction.Done),
                        shape = RoundedCornerShape(12.dp),
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedBorderColor = accent,
                            unfocusedBorderColor = colors.border,
                            focusedContainerColor = colors.surfaceElevated,
                            unfocusedContainerColor = colors.surfaceElevated,
                        ),
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("input_note_$tagKey"),
                    )

                    FlowRow(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                        verticalArrangement = Arrangement.spacedBy(6.dp),
                    ) {
                        quickChips.forEachIndexed { idx, chip ->
                            OutlinedButton(
                                onClick = {
                                    onAddManual(chip.hours, chip.mins, noteText, true)
                                    noteText = ""
                                },
                                modifier = Modifier
                                    .minimumInteractiveComponentSize()
                                    .testTag("quick_chip_${tagKey}_$idx"),
                                shape = RoundedCornerShape(10.dp),
                                contentPadding = PaddingValues(horizontal = 10.dp, vertical = 6.dp),
                                border = BorderStroke(1.dp, colors.border),
                                colors = ButtonDefaults.outlinedButtonColors(
                                    containerColor = colors.surfaceElevated,
                                    contentColor = MaterialTheme.colorScheme.onSurface,
                                ),
                            ) {
                                Text(text = chip.label, style = MaterialTheme.typography.labelMedium)
                            }
                        }

                        Button(
                            onClick = {
                                val ok = onAddManual(hoursText, minsText, noteText, false)
                                if (ok) {
                                    hoursText = ""
                                    minsText = ""
                                    noteText = ""
                                }
                            },
                            modifier = Modifier
                                .minimumInteractiveComponentSize()
                                .testTag("submit_manual_$tagKey"),
                            shape = RoundedCornerShape(10.dp),
                            contentPadding = PaddingValues(horizontal = 14.dp, vertical = 8.dp),
                            colors = ButtonDefaults.buttonColors(
                                containerColor = accent,
                                contentColor = onAccent,
                            ),
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.Add,
                                contentDescription = null,
                                modifier = Modifier.size(16.dp),
                            )
                            Spacer(Modifier.width(4.dp))
                            Text(
                                text = stringResource(
                                    when (category) {
                                        TimeCategory.PC -> R.string.card_pc_add_btn
                                        TimeCategory.STUDY -> R.string.card_study_add_btn
                                        TimeCategory.HOME -> R.string.card_home_add_btn
                                    }
                                ),
                                style = MaterialTheme.typography.labelMedium,
                            )
                        }
                    }
                }

                // Weekly Log Section
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Text(
                            text = stringResource(
                                when (category) {
                                    TimeCategory.PC -> R.string.card_pc_log_title
                                    TimeCategory.STUDY -> R.string.card_study_log_title
                                    TimeCategory.HOME -> R.string.card_home_log_title
                                }
                            ),
                            style = MaterialTheme.typography.labelMedium,
                            color = colors.muted,
                        )
                        if (entries.isNotEmpty()) {
                            TextButton(
                                onClick = onRequestClearCategory,
                                modifier = Modifier
                                    .minimumInteractiveComponentSize()
                                    .testTag("clear_log_$tagKey"),
                                contentPadding = PaddingValues(horizontal = 8.dp, vertical = 4.dp),
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.DeleteSweep,
                                    contentDescription = null,
                                    tint = colors.muted,
                                    modifier = Modifier.size(16.dp),
                                )
                                Spacer(Modifier.width(4.dp))
                                Text(
                                    text = stringResource(R.string.btn_clear_log),
                                    style = MaterialTheme.typography.labelMedium,
                                    color = colors.muted,
                                )
                            }
                        }
                    }

                    if (entries.isEmpty()) {
                        Surface(
                            modifier = Modifier.fillMaxWidth(),
                            shape = RoundedCornerShape(12.dp),
                            color = colors.surfaceElevated,
                            border = BorderStroke(1.dp, colors.border),
                        ) {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(vertical = 18.dp, horizontal = 12.dp),
                                horizontalArrangement = Arrangement.Center,
                                verticalAlignment = Alignment.CenterVertically,
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.HourglassEmpty,
                                    contentDescription = null,
                                    tint = colors.muted,
                                    modifier = Modifier.size(18.dp),
                                )
                                Spacer(Modifier.width(8.dp))
                                Text(
                                    text = stringResource(R.string.empty_log_state),
                                    style = MaterialTheme.typography.bodySmall,
                                    color = colors.muted,
                                )
                            }
                        }
                    } else {
                        Column(verticalArrangement = Arrangement.spacedBy(7.dp)) {
                            entries.forEach { entry ->
                                LogEntryRow(
                                    entry = entry,
                                    accent = accent,
                                    onDelete = { onDeleteEntry(entry.id) },
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun LogEntryRow(
    entry: TimeEntry,
    accent: Color,
    onDelete: () -> Unit,
) {
    val colors = LocalTrackerColors.current

    Surface(
        modifier = Modifier
            .fillMaxWidth()
            .testTag("log_item_${entry.id}"),
        shape = RoundedCornerShape(12.dp),
        color = colors.surfaceElevated,
        border = BorderStroke(1.dp, colors.border),
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(start = 12.dp, end = 4.dp, top = 6.dp, bottom = 6.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = entry.note,
                    style = MaterialTheme.typography.bodyMedium,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.onSurface,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
                Text(
                    text = TimeFormatting.formatArabicEntryTime(entry.createdAtMs),
                    style = MaterialTheme.typography.labelSmall.copy(fontFeatureSettings = "tnum"),
                    color = colors.muted,
                )
            }

            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(4.dp),
            ) {
                Surface(
                    shape = RoundedCornerShape(8.dp),
                    color = accent.copy(alpha = 0.14f),
                ) {
                    Text(
                        text = TimeFormatting.formatHMText(entry.durationSec),
                        style = MaterialTheme.typography.labelMedium.copy(fontFeatureSettings = "tnum"),
                        color = accent,
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
                    )
                }

                IconButton(
                    onClick = onDelete,
                    modifier = Modifier
                        .minimumInteractiveComponentSize()
                        .testTag("delete_entry_${entry.id}"),
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Close,
                        contentDescription = stringResource(R.string.cd_delete_entry),
                        tint = colors.danger,
                        modifier = Modifier.size(18.dp),
                    )
                }
            }
        }
    }
}
