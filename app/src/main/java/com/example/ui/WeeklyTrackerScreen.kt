package com.example.ui

import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import android.content.Intent
import androidx.activity.compose.BackHandler
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Snackbar
import androidx.compose.material3.SnackbarDuration
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.R
import com.example.model.GuestProfile
import com.example.model.LiveTimerState
import com.example.model.TimeCategory
import com.example.ui.components.AiCoachCard
import com.example.ui.components.CategoryFilterBar
import com.example.ui.components.CycleBanner
import com.example.ui.components.GuestProfileDialog
import com.example.ui.components.GuestProfilesStrip
import com.example.ui.components.SummaryGrid
import com.example.ui.components.TrackerTopBar
import com.example.ui.components.ZoneTrackerCard
import com.example.ui.theme.LocalTrackerColors
import kotlinx.coroutines.launch

@Composable
fun WeeklyTrackerScreen(
    viewModel: WeeklyTrackerViewModel,
) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    val aiState by viewModel.aiState.collectAsStateWithLifecycle()
    val context = LocalContext.current
    val snackbarHostState = remember { SnackbarHostState() }
    val scope = rememberCoroutineScope()
    val colors = LocalTrackerColors.current

    var showResetDialog by remember { mutableStateOf(false) }
    var categoryToClear by remember { mutableStateOf<TimeCategory?>(null) }
    var exportSummaryText by remember { mutableStateOf<String?>(null) }
    var showGuestDialog by remember { mutableStateOf(false) }
    var editingGuest by remember { mutableStateOf<GuestProfile?>(null) }

    BackHandler(enabled = state.selectedFilter != CategoryFilter.ALL) {
        viewModel.setFilter(CategoryFilter.ALL)
    }

    LaunchedEffect(viewModel) {
        viewModel.messages.collect { message ->
            val resolved = when (message) {
                is TrackerMessage.Resource -> if (message.arg != null) {
                    context.getString(message.resId, message.arg)
                } else {
                    context.getString(message.resId)
                }
            }
            snackbarHostState.currentSnackbarData?.dismiss()
            snackbarHostState.showSnackbar(
                message = resolved,
                duration = SnackbarDuration.Short,
            )
        }
    }

    Scaffold(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
            .drawBehind {
                drawCircle(
                    brush = Brush.radialGradient(
                        colors = listOf(
                            colors.pc.copy(alpha = 0.08f),
                            colors.pc.copy(alpha = 0f),
                        ),
                        center = Offset(size.width * 0.85f, 0f),
                        radius = size.maxDimension * 0.55f,
                    ),
                )
                drawCircle(
                    brush = Brush.radialGradient(
                        colors = listOf(
                            colors.study.copy(alpha = 0.06f),
                            colors.study.copy(alpha = 0f),
                        ),
                        center = Offset(size.width * 0.1f, size.height * 0.35f),
                        radius = size.maxDimension * 0.45f,
                    ),
                )
            },
        containerColor = androidx.compose.ui.graphics.Color.Transparent,
        contentWindowInsets = WindowInsets.safeDrawing,
        snackbarHost = {
            SnackbarHost(hostState = snackbarHostState) { data ->
                Snackbar(
                    snackbarData = data,
                    containerColor = MaterialTheme.colorScheme.onBackground,
                    contentColor = MaterialTheme.colorScheme.background,
                    shape = RoundedCornerShape(999.dp),
                )
            }
        },
    ) { innerPadding ->
        BoxWithConstraints(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding),
        ) {
            val isWide = maxWidth >= 840.dp
            val isTablet = maxWidth >= 600.dp

            Box(
                modifier = Modifier.fillMaxSize(),
                contentAlignment = Alignment.TopCenter,
            ) {
                LazyColumn(
                    modifier = Modifier
                        .fillMaxSize()
                        .widthIn(max = if (isWide) 1180.dp else 720.dp),
                    contentPadding = PaddingValues(
                        horizontal = if (isTablet) 24.dp else 16.dp,
                        vertical = 16.dp,
                    ),
                    verticalArrangement = Arrangement.spacedBy(16.dp),
                ) {
                    item(key = "top_bar") {
                        TrackerTopBar(
                            isDarkTheme = state.isDarkTheme,
                            nowMs = state.nowMs,
                            onToggleTheme = viewModel::toggleTheme,
                            onExportClick = { exportSummaryText = viewModel.buildExportSummary() },
                            onResetClick = { showResetDialog = true },
                        )
                    }

                    item(key = "guest_profiles_strip") {
                        GuestProfilesStrip(
                            profiles = state.profiles,
                            activeProfile = state.activeProfile,
                            onSelectProfile = viewModel::switchGuestProfile,
                            onAddGuestClick = {
                                editingGuest = null
                                showGuestDialog = true
                            },
                            onEditGuestClick = { profile ->
                                editingGuest = profile
                                showGuestDialog = true
                            },
                        )
                    }

                    item(key = "cycle_banner") {
                        CycleBanner(
                            dayNumber = state.dayNumber,
                            cycleStartMs = state.cycleStartMs,
                            msUntilReset = state.msUntilReset,
                        )
                    }

                    item(key = "summary_grid") {
                        SummaryGrid(
                            state = state,
                            isWide = isWide,
                        )
                    }

                    item(key = "ai_coach_card") {
                        AiCoachCard(
                            guestName = state.activeProfile.name,
                            aiState = aiState,
                            onAskAi = viewModel::askAiCoach,
                            onClearResponse = viewModel::clearAiResponse,
                        )
                    }

                    if (!isWide) {
                        item(key = "category_filter") {
                            CategoryFilterBar(
                                selectedFilter = state.selectedFilter,
                                onSelectFilter = viewModel::setFilter,
                            )
                        }
                    }

                    if (isWide) {
                        item(key = "wide_cards_row") {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(16.dp),
                                verticalAlignment = Alignment.Top,
                            ) {
                                TimeCategory.entries.forEach { category ->
                                    ZoneTrackerCard(
                                        category = category,
                                        totalUsedSec = state.totalsByCategory[category] ?: 0L,
                                        entries = state.entriesByCategory[category].orEmpty(),
                                        timer = state.timers[category] ?: LiveTimerState(),
                                        onToggleTimer = { viewModel.toggleTimer(category) },
                                        onSaveLiveTimer = { note -> viewModel.saveLiveTimer(category, note) },
                                        onAddManual = { h, m, n, quick ->
                                            viewModel.addManualEntry(category, h, m, n, quick)
                                        },
                                        onDeleteEntry = viewModel::deleteEntry,
                                        onRequestClearCategory = { categoryToClear = category },
                                        modifier = Modifier.weight(1f),
                                    )
                                }
                            }
                        }
                    } else {
                        val visibleCategories = when (state.selectedFilter) {
                            CategoryFilter.ALL -> TimeCategory.entries
                            CategoryFilter.PC -> listOf(TimeCategory.PC)
                            CategoryFilter.STUDY -> listOf(TimeCategory.STUDY)
                            CategoryFilter.HOME -> listOf(TimeCategory.HOME)
                        }
                        visibleCategories.forEach { category ->
                            item(key = "card_${state.activeProfile.id}_${category.name}") {
                                ZoneTrackerCard(
                                    category = category,
                                    totalUsedSec = state.totalsByCategory[category] ?: 0L,
                                    entries = state.entriesByCategory[category].orEmpty(),
                                    timer = state.timers[category] ?: LiveTimerState(),
                                    onToggleTimer = { viewModel.toggleTimer(category) },
                                    onSaveLiveTimer = { note -> viewModel.saveLiveTimer(category, note) },
                                    onAddManual = { h, m, n, quick ->
                                        viewModel.addManualEntry(category, h, m, n, quick)
                                    },
                                    onDeleteEntry = viewModel::deleteEntry,
                                    onRequestClearCategory = { categoryToClear = category },
                                )
                            }
                        }
                    }
                }
            }
        }
    }

    if (showGuestDialog) {
        GuestProfileDialog(
            editingProfile = editingGuest,
            canDelete = state.profiles.size > 1,
            onDismiss = {
                showGuestDialog = false
                editingGuest = null
            },
            onConfirm = { name, avatar ->
                val target = editingGuest
                if (target == null) {
                    viewModel.createGuestProfile(name, avatar)
                } else {
                    viewModel.updateGuestProfile(target.id, name, avatar)
                }
            },
            onDelete = { profile ->
                viewModel.deleteGuestProfile(profile.id)
            },
        )
    }

    if (showResetDialog) {
        AlertDialog(
            onDismissRequest = { showResetDialog = false },
            containerColor = MaterialTheme.colorScheme.surface,
            title = { Text(stringResource(R.string.dialog_reset_title)) },
            text = { Text(stringResource(R.string.dialog_reset_message)) },
            confirmButton = {
                Button(
                    onClick = {
                        showResetDialog = false
                        viewModel.manualResetWeek()
                    },
                    modifier = Modifier.testTag("confirm_reset_button"),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = colors.danger,
                        contentColor = MaterialTheme.colorScheme.onError,
                    ),
                ) {
                    Text(stringResource(R.string.dialog_confirm))
                }
            },
            dismissButton = {
                TextButton(onClick = { showResetDialog = false }) {
                    Text(stringResource(R.string.dialog_cancel))
                }
            },
        )
    }

    categoryToClear?.let { targetCat ->
        AlertDialog(
            onDismissRequest = { categoryToClear = null },
            containerColor = MaterialTheme.colorScheme.surface,
            title = { Text(stringResource(R.string.dialog_clear_title)) },
            text = { Text(stringResource(R.string.dialog_clear_message)) },
            confirmButton = {
                Button(
                    onClick = {
                        viewModel.clearCategory(targetCat)
                        categoryToClear = null
                    },
                    modifier = Modifier.testTag("confirm_clear_button"),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = colors.danger,
                        contentColor = MaterialTheme.colorScheme.onError,
                    ),
                ) {
                    Text(stringResource(R.string.dialog_confirm))
                }
            },
            dismissButton = {
                TextButton(onClick = { categoryToClear = null }) {
                    Text(stringResource(R.string.dialog_cancel))
                }
            },
        )
    }

    exportSummaryText?.let { summary ->
        AlertDialog(
            onDismissRequest = { exportSummaryText = null },
            containerColor = MaterialTheme.colorScheme.surface,
            title = { Text(stringResource(R.string.dialog_export_title)) },
            text = {
                Text(
                    text = summary,
                    style = MaterialTheme.typography.bodyMedium,
                )
            },
            confirmButton = {
                Button(
                    onClick = {
                        val clipboard = context.getSystemService(Context.CLIPBOARD_SERVICE) as ClipboardManager
                        clipboard.setPrimaryClip(ClipData.newPlainText("Weekly Summary", summary))
                        exportSummaryText = null
                        scope.launch {
                            snackbarHostState.currentSnackbarData?.dismiss()
                            snackbarHostState.showSnackbar(
                                message = context.getString(R.string.msg_summary_copied),
                                duration = SnackbarDuration.Short,
                            )
                        }
                    },
                    modifier = Modifier.testTag("copy_export_button"),
                ) {
                    Text(stringResource(R.string.dialog_export_copy))
                }
            },
            dismissButton = {
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedButton(
                        onClick = {
                            val sendIntent = Intent(Intent.ACTION_SEND).apply {
                                type = "text/plain"
                                putExtra(Intent.EXTRA_TEXT, summary)
                            }
                            context.startActivity(Intent.createChooser(sendIntent, null))
                            exportSummaryText = null
                        },
                        modifier = Modifier.testTag("share_export_button"),
                    ) {
                        Text(stringResource(R.string.dialog_export_share))
                    }
                    TextButton(onClick = { exportSummaryText = null }) {
                        Text(stringResource(R.string.dialog_cancel))
                    }
                }
            },
        )
    }
}
