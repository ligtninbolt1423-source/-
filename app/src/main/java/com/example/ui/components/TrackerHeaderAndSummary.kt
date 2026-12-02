package com.example.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.CalendarMonth
import androidx.compose.material.icons.rounded.Computer
import androidx.compose.material.icons.rounded.DarkMode
import androidx.compose.material.icons.rounded.HomeWork
import androidx.compose.material.icons.rounded.IosShare
import androidx.compose.material.icons.rounded.LightMode
import androidx.compose.material.icons.rounded.MenuBook
import androidx.compose.material.icons.rounded.RestartAlt
import androidx.compose.material.icons.rounded.Timer
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.model.TimeCategory
import com.example.model.TimeFormatting
import com.example.model.TrackerConstants
import com.example.ui.CategoryFilter
import com.example.ui.WeeklyTrackerUiState
import com.example.ui.theme.LocalTrackerColors

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun TrackerTopBar(
    isDarkTheme: Boolean,
    nowMs: Long,
    onToggleTheme: () -> Unit,
    onExportClick: () -> Unit,
    onResetClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val colors = LocalTrackerColors.current

    Surface(
        modifier = modifier.fillMaxWidth(),
        shape = MaterialTheme.shapes.large,
        color = MaterialTheme.colorScheme.surface,
        border = BorderStroke(1.dp, colors.border),
        tonalElevation = 2.dp,
    ) {
        Column(
            modifier = Modifier.padding(18.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp),
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.Top,
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                    ) {
                        Box(
                            modifier = Modifier
                                .size(38.dp)
                                .clip(RoundedCornerShape(11.dp))
                                .background(colors.pcSoft),
                            contentAlignment = Alignment.Center,
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.Timer,
                                contentDescription = null,
                                tint = colors.pc,
                                modifier = Modifier.size(22.dp),
                            )
                        }
                        Column {
                            Text(
                                text = stringResource(R.string.header_title),
                                style = MaterialTheme.typography.titleLarge,
                                color = MaterialTheme.colorScheme.onSurface,
                            )
                            Text(
                                text = TimeFormatting.formatArabicFullDate(nowMs),
                                style = MaterialTheme.typography.bodySmall,
                                color = colors.muted,
                            )
                        }
                    }
                }
            }

            FlowRow(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                StatusPill(
                    text = stringResource(R.string.badge_auto_saved),
                    color = colors.study,
                    bgColor = colors.studySoft,
                    showDot = true,
                )
                StatusPill(
                    text = stringResource(R.string.badge_weekly_reset),
                    color = colors.pc,
                    bgColor = colors.pcSoft,
                    icon = Icons.Rounded.CalendarMonth,
                )
            }

            FlowRow(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                OutlinedButton(
                    onClick = onToggleTheme,
                    modifier = Modifier.testTag("theme_toggle_button"),
                    shape = RoundedCornerShape(12.dp),
                    border = BorderStroke(1.dp, colors.border),
                    colors = ButtonDefaults.outlinedButtonColors(
                        containerColor = colors.surfaceElevated,
                        contentColor = MaterialTheme.colorScheme.onSurface,
                    ),
                ) {
                    Icon(
                        imageVector = if (isDarkTheme) Icons.Rounded.LightMode else Icons.Rounded.DarkMode,
                        contentDescription = stringResource(R.string.cd_toggle_theme),
                        modifier = Modifier.size(18.dp),
                    )
                    Spacer(Modifier.width(6.dp))
                    Text(
                        text = stringResource(
                            if (isDarkTheme) R.string.action_light_mode else R.string.action_dark_mode
                        ),
                        style = MaterialTheme.typography.labelLarge,
                    )
                }

                OutlinedButton(
                    onClick = onExportClick,
                    modifier = Modifier.testTag("export_summary_button"),
                    shape = RoundedCornerShape(12.dp),
                    border = BorderStroke(1.dp, colors.border),
                    colors = ButtonDefaults.outlinedButtonColors(
                        containerColor = colors.surfaceElevated,
                        contentColor = MaterialTheme.colorScheme.onSurface,
                    ),
                ) {
                    Icon(
                        imageVector = Icons.Rounded.IosShare,
                        contentDescription = stringResource(R.string.cd_export_summary),
                        modifier = Modifier.size(18.dp),
                    )
                    Spacer(Modifier.width(6.dp))
                    Text(
                        text = stringResource(R.string.action_export_summary),
                        style = MaterialTheme.typography.labelLarge,
                    )
                }

                OutlinedButton(
                    onClick = onResetClick,
                    modifier = Modifier.testTag("manual_reset_button"),
                    shape = RoundedCornerShape(12.dp),
                    border = BorderStroke(1.dp, colors.danger.copy(alpha = 0.35f)),
                    colors = ButtonDefaults.outlinedButtonColors(
                        containerColor = colors.dangerSoft,
                        contentColor = colors.danger,
                    ),
                ) {
                    Icon(
                        imageVector = Icons.Rounded.RestartAlt,
                        contentDescription = stringResource(R.string.cd_reset_week),
                        modifier = Modifier.size(18.dp),
                    )
                    Spacer(Modifier.width(6.dp))
                    Text(
                        text = stringResource(R.string.action_reset_week),
                        style = MaterialTheme.typography.labelLarge,
                    )
                }
            }
        }
    }
}

@Composable
fun CycleBanner(
    dayNumber: Int,
    cycleStartMs: Long,
    msUntilReset: Long,
    modifier: Modifier = Modifier,
) {
    val colors = LocalTrackerColors.current
    val startStr = TimeFormatting.formatArabicShortDate(cycleStartMs)
    val endStr = TimeFormatting.formatArabicShortDate(cycleStartMs + TrackerConstants.SEVEN_DAYS_MS)

    val totalSec = (msUntilReset / 1000L).coerceAtLeast(0L)
    val daysLeft = totalSec / 86400L
    val hoursLeft = (totalSec % 86400L) / 3600L
    val minsLeft = (totalSec % 3600L) / 60L

    val countdownText = if (daysLeft > 0L) {
        stringResource(R.string.cycle_countdown_days, daysLeft, hoursLeft)
    } else {
        stringResource(R.string.cycle_countdown_hours, hoursLeft, minsLeft)
    }

    Surface(
        modifier = modifier.fillMaxWidth(),
        shape = RoundedCornerShape(18.dp),
        color = MaterialTheme.colorScheme.surface,
        border = BorderStroke(1.dp, colors.border),
    ) {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            Text(
                text = stringResource(R.string.cycle_range_format, dayNumber, startStr, endStr),
                style = MaterialTheme.typography.titleSmall,
                color = MaterialTheme.colorScheme.onSurface,
            )
            Text(
                text = stringResource(R.string.cycle_banner_desc),
                style = MaterialTheme.typography.bodySmall,
                color = colors.muted,
            )
            Surface(
                shape = RoundedCornerShape(12.dp),
                color = colors.pcSoft,
            ) {
                Text(
                    text = countdownText,
                    style = MaterialTheme.typography.labelLarge.copy(fontFeatureSettings = "tnum"),
                    color = colors.pc,
                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
                )
            }
        }
    }
}

@Composable
fun SummaryGrid(
    state: WeeklyTrackerUiState,
    isWide: Boolean,
    modifier: Modifier = Modifier,
) {
    val colors = LocalTrackerColors.current
    val isOverPc = state.pcUsedSec > TrackerConstants.PC_LIMIT_SEC
    val homeCount = state.entriesByCategory[TimeCategory.HOME].orEmpty().size

    val cards = listOf(
        SummaryCardData(
            label = stringResource(R.string.summary_pc_left_label),
            value = TimeFormatting.formatHMS(state.pcRemainingSec),
            sub = stringResource(R.string.summary_pc_used_sub, TimeFormatting.formatHMText(state.pcUsedSec)),
            accent = if (isOverPc) colors.danger else colors.pc,
        ),
        SummaryCardData(
            label = stringResource(R.string.summary_study_label),
            value = TimeFormatting.formatHMS(state.studyUsedSec),
            sub = stringResource(R.string.summary_study_sub),
            accent = colors.study,
        ),
        SummaryCardData(
            label = stringResource(R.string.summary_home_label),
            value = TimeFormatting.formatHMS(state.homeUsedSec),
            sub = stringResource(R.string.summary_home_sub, homeCount),
            accent = colors.home,
        ),
        SummaryCardData(
            label = stringResource(R.string.summary_productive_label),
            value = TimeFormatting.formatHMS(state.productiveUsedSec),
            sub = stringResource(R.string.summary_productive_sub),
            accent = MaterialTheme.colorScheme.onSurface,
        ),
    )

    if (isWide) {
        Row(
            modifier = modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            cards.forEach { card ->
                SummaryStatCard(data = card, modifier = Modifier.weight(1f))
            }
        }
    } else {
        Column(
            modifier = modifier.fillMaxWidth(),
            verticalArrangement = Arrangement.spacedBy(10.dp),
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp),
            ) {
                SummaryStatCard(data = cards[0], modifier = Modifier.weight(1f))
                SummaryStatCard(data = cards[1], modifier = Modifier.weight(1f))
            }
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp),
            ) {
                SummaryStatCard(data = cards[2], modifier = Modifier.weight(1f))
                SummaryStatCard(data = cards[3], modifier = Modifier.weight(1f))
            }
        }
    }
}

private data class SummaryCardData(
    val label: String,
    val value: String,
    val sub: String,
    val accent: Color,
)

@Composable
private fun SummaryStatCard(
    data: SummaryCardData,
    modifier: Modifier = Modifier,
) {
    val colors = LocalTrackerColors.current
    Surface(
        modifier = modifier,
        shape = RoundedCornerShape(18.dp),
        color = MaterialTheme.colorScheme.surface,
        border = BorderStroke(1.dp, colors.border),
    ) {
        Column(
            modifier = Modifier.padding(14.dp),
            verticalArrangement = Arrangement.spacedBy(4.dp),
        ) {
            Text(
                text = data.label,
                style = MaterialTheme.typography.bodySmall,
                color = colors.muted,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis,
            )
            CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Ltr) {
                Text(
                    text = data.value,
                    style = MaterialTheme.typography.headlineMedium,
                    color = data.accent,
                    maxLines = 1,
                )
            }
            Text(
                text = data.sub,
                style = MaterialTheme.typography.labelSmall,
                color = colors.muted,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun CategoryFilterBar(
    selectedFilter: CategoryFilter,
    onSelectFilter: (CategoryFilter) -> Unit,
    modifier: Modifier = Modifier,
) {
    val colors = LocalTrackerColors.current

    FlowRow(
        modifier = modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(8.dp),
        verticalArrangement = Arrangement.spacedBy(8.dp),
    ) {
        val items = listOf(
            Triple(CategoryFilter.ALL, stringResource(R.string.filter_all), null),
            Triple(CategoryFilter.PC, stringResource(R.string.filter_pc), Icons.Rounded.Computer),
            Triple(CategoryFilter.STUDY, stringResource(R.string.filter_study), Icons.Rounded.MenuBook),
            Triple(CategoryFilter.HOME, stringResource(R.string.filter_home), Icons.Rounded.HomeWork),
        )

        items.forEach { (filter, label, icon) ->
            val accent = when (filter) {
                CategoryFilter.ALL -> MaterialTheme.colorScheme.primary
                CategoryFilter.PC -> colors.pc
                CategoryFilter.STUDY -> colors.study
                CategoryFilter.HOME -> colors.home
            }
            FilterChip(
                selected = selectedFilter == filter,
                onClick = { onSelectFilter(filter) },
                modifier = Modifier.testTag("filter_chip_${filter.name.lowercase()}"),
                label = {
                    Text(
                        text = label,
                        style = MaterialTheme.typography.labelLarge,
                    )
                },
                leadingIcon = if (icon != null) {
                    {
                        Icon(
                            imageVector = icon,
                            contentDescription = null,
                            modifier = Modifier.size(18.dp),
                        )
                    }
                } else {
                    null
                },
                shape = RoundedCornerShape(12.dp),
                colors = FilterChipDefaults.filterChipColors(
                    containerColor = MaterialTheme.colorScheme.surface,
                    labelColor = colors.muted,
                    selectedContainerColor = accent.copy(alpha = 0.16f),
                    selectedLabelColor = accent,
                    selectedLeadingIconColor = accent,
                ),
                border = FilterChipDefaults.filterChipBorder(
                    enabled = true,
                    selected = selectedFilter == filter,
                    borderColor = colors.border,
                    selectedBorderColor = accent.copy(alpha = 0.45f),
                ),
            )
        }
    }
}

@Composable
private fun StatusPill(
    text: String,
    color: Color,
    bgColor: Color,
    showDot: Boolean = false,
    icon: androidx.compose.ui.graphics.vector.ImageVector? = null,
) {
    Surface(
        shape = CircleShape,
        color = bgColor,
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(6.dp),
        ) {
            if (showDot) {
                Box(
                    modifier = Modifier
                        .size(7.dp)
                        .clip(CircleShape)
                        .background(color),
                )
            } else if (icon != null) {
                Icon(
                    imageVector = icon,
                    contentDescription = null,
                    tint = color,
                    modifier = Modifier.size(14.dp),
                )
            }
            Text(
                text = text,
                style = MaterialTheme.typography.labelMedium,
                fontWeight = FontWeight.Bold,
                color = color,
            )
        }
    }
}
