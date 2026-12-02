package com.example.ui.components

import androidx.compose.animation.AnimatedVisibility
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
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.Clear
import androidx.compose.material.icons.rounded.Send
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.ai.AiCoachUiState
import com.example.ui.theme.LocalTrackerColors

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun AiCoachCard(
    guestName: String,
    aiState: AiCoachUiState,
    onAskAi: (String) -> Unit,
    onClearResponse: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val colors = LocalTrackerColors.current
    var promptText by rememberSaveable { mutableStateOf("") }

    val quickPrompts = listOf(
        stringResource(R.string.ai_coach_quick_analyze) to "حلل وقتي هذا الأسبوع وقيّم توازني بين الـ PC والمذاكرة والمهام المنزلية.",
        stringResource(R.string.ai_coach_quick_plan) to "اقترح لي خطة عملية لباقي أيام الأسبوع حتى أحقق هدف المذاكرة وأحافظ على رصيد الـ PC.",
        stringResource(R.string.ai_coach_quick_balance) to "كيف أوازن بين رصيد الـ PC المتبقي والمذاكرة بدون إرهاق؟",
        stringResource(R.string.ai_coach_quick_tips) to "أعطني نصائح سريعة لزيادة إنتاجيتي في المهام المنزلية مع المذاكرة.",
    )

    Surface(
        modifier = modifier
            .fillMaxWidth()
            .testTag("ai_coach_card"),
        shape = MaterialTheme.shapes.large,
        color = MaterialTheme.colorScheme.surface,
        border = BorderStroke(1.dp, colors.pc.copy(alpha = 0.35f)),
        tonalElevation = 2.dp,
    ) {
        Column(
            modifier = Modifier.padding(18.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Row(
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier.weight(1f),
                ) {
                    Box(
                        modifier = Modifier
                            .size(40.dp)
                            .clip(RoundedCornerShape(12.dp))
                            .background(colors.pcSoft),
                        contentAlignment = Alignment.Center,
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.AutoAwesome,
                            contentDescription = null,
                            tint = colors.pc,
                            modifier = Modifier.size(22.dp),
                        )
                    }
                    Column {
                        Text(
                            text = stringResource(R.string.ai_coach_title),
                            style = MaterialTheme.typography.titleMedium,
                            color = MaterialTheme.colorScheme.onSurface,
                        )
                        Text(
                            text = stringResource(R.string.ai_coach_subtitle, guestName),
                            style = MaterialTheme.typography.bodySmall,
                            color = colors.muted,
                        )
                    }
                }

                if (aiState !is AiCoachUiState.Idle) {
                    TextButton(
                        onClick = onClearResponse,
                        modifier = Modifier
                            .minimumInteractiveComponentSize()
                            .testTag("ai_clear_button"),
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Clear,
                            contentDescription = null,
                            modifier = Modifier.size(16.dp),
                        )
                        Spacer(Modifier.width(4.dp))
                        Text(
                            text = stringResource(R.string.ai_coach_clear),
                            style = MaterialTheme.typography.labelMedium,
                        )
                    }
                }
            }

            FlowRow(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                quickPrompts.forEachIndexed { idx, (label, fullPrompt) ->
                    OutlinedButton(
                        onClick = { onAskAi(fullPrompt) },
                        enabled = aiState !is AiCoachUiState.Loading,
                        modifier = Modifier
                            .minimumInteractiveComponentSize()
                            .testTag("ai_quick_prompt_$idx"),
                        shape = RoundedCornerShape(12.dp),
                        contentPadding = PaddingValues(horizontal = 12.dp, vertical = 6.dp),
                        border = BorderStroke(1.dp, colors.border),
                        colors = ButtonDefaults.outlinedButtonColors(
                            containerColor = colors.surfaceElevated,
                            contentColor = MaterialTheme.colorScheme.onSurface,
                        ),
                    ) {
                        Text(text = label, style = MaterialTheme.typography.labelMedium)
                    }
                }
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                OutlinedTextField(
                    value = promptText,
                    onValueChange = { promptText = it },
                    label = { Text(stringResource(R.string.ai_coach_prompt_label)) },
                    placeholder = { Text(stringResource(R.string.ai_coach_prompt_hint)) },
                    singleLine = true,
                    keyboardOptions = KeyboardOptions(imeAction = ImeAction.Send),
                    keyboardActions = KeyboardActions(
                        onSend = {
                            if (promptText.isNotBlank() && aiState !is AiCoachUiState.Loading) {
                                onAskAi(promptText)
                                promptText = ""
                            }
                        }
                    ),
                    shape = RoundedCornerShape(12.dp),
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = colors.pc,
                        unfocusedBorderColor = colors.border,
                        focusedContainerColor = colors.surfaceElevated,
                        unfocusedContainerColor = colors.surfaceElevated,
                    ),
                    modifier = Modifier
                        .weight(1f)
                        .testTag("ai_prompt_input"),
                )

                Button(
                    onClick = {
                        if (promptText.isNotBlank()) {
                            onAskAi(promptText)
                            promptText = ""
                        }
                    },
                    enabled = promptText.isNotBlank() && aiState !is AiCoachUiState.Loading,
                    modifier = Modifier
                        .minimumInteractiveComponentSize()
                        .testTag("ai_send_button"),
                    shape = RoundedCornerShape(12.dp),
                    contentPadding = PaddingValues(horizontal = 14.dp, vertical = 14.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = colors.pc,
                        contentColor = colors.onPc,
                    ),
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Send,
                        contentDescription = stringResource(R.string.ai_coach_send),
                        modifier = Modifier.size(18.dp),
                    )
                }
            }

            AnimatedVisibility(visible = aiState is AiCoachUiState.Idle) {
                Text(
                    text = stringResource(R.string.ai_coach_empty_hint),
                    style = MaterialTheme.typography.bodySmall,
                    color = colors.muted,
                )
            }

            when (aiState) {
                AiCoachUiState.Idle -> Unit
                AiCoachUiState.Loading -> {
                    Surface(
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(14.dp),
                        color = colors.surfaceElevated,
                        border = BorderStroke(1.dp, colors.border),
                    ) {
                        Row(
                            modifier = Modifier.padding(14.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(12.dp),
                        ) {
                            CircularProgressIndicator(
                                modifier = Modifier.size(20.dp),
                                strokeWidth = 2.5.dp,
                                color = colors.pc,
                            )
                            Text(
                                text = stringResource(R.string.ai_coach_loading),
                                style = MaterialTheme.typography.bodyMedium,
                                color = MaterialTheme.colorScheme.onSurface,
                            )
                        }
                    }
                }
                is AiCoachUiState.Streaming, is AiCoachUiState.Success -> {
                    val responseText = when (aiState) {
                        is AiCoachUiState.Streaming -> aiState.text
                        is AiCoachUiState.Success -> aiState.text
                        else -> ""
                    }
                    Surface(
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("ai_response_box"),
                        shape = RoundedCornerShape(14.dp),
                        color = colors.surfaceElevated,
                        border = BorderStroke(1.dp, colors.study.copy(alpha = 0.35f)),
                    ) {
                        Text(
                            text = responseText,
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurface,
                            modifier = Modifier.padding(14.dp),
                        )
                    }
                }
                is AiCoachUiState.Error -> {
                    Surface(
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("ai_error_box"),
                        shape = RoundedCornerShape(14.dp),
                        color = colors.dangerSoft,
                        border = BorderStroke(1.dp, colors.danger.copy(alpha = 0.35f)),
                    ) {
                        Text(
                            text = aiState.message,
                            style = MaterialTheme.typography.bodyMedium,
                            color = colors.danger,
                            modifier = Modifier.padding(14.dp),
                        )
                    }
                }
            }
        }
    }
}
