package com.example.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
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
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.Edit
import androidx.compose.material.icons.rounded.LocalCafe
import androidx.compose.material.icons.rounded.Person
import androidx.compose.material.icons.rounded.PersonAdd
import androidx.compose.material.icons.rounded.RocketLaunch
import androidx.compose.material.icons.rounded.School
import androidx.compose.material.icons.rounded.SportsEsports
import androidx.compose.material3.AlertDialog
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
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.model.GuestAvatar
import com.example.model.GuestProfile
import com.example.ui.theme.LocalTrackerColors

fun GuestAvatar.toIcon(): ImageVector = when (this) {
    GuestAvatar.PERSON -> Icons.Rounded.Person
    GuestAvatar.GAMER -> Icons.Rounded.SportsEsports
    GuestAvatar.SCHOLAR -> Icons.Rounded.School
    GuestAvatar.ROCKET -> Icons.Rounded.RocketLaunch
    GuestAvatar.STAR -> Icons.Rounded.AutoAwesome
    GuestAvatar.COFFEE -> Icons.Rounded.LocalCafe
}

@Composable
fun GuestAvatar.toAccentColor(): Color {
    val colors = LocalTrackerColors.current
    return when (this) {
        GuestAvatar.PERSON -> colors.pc
        GuestAvatar.GAMER -> colors.pc
        GuestAvatar.SCHOLAR -> colors.study
        GuestAvatar.ROCKET -> colors.home
        GuestAvatar.STAR -> colors.home
        GuestAvatar.COFFEE -> colors.study
    }
}

@Composable
fun GuestProfilesStrip(
    profiles: List<GuestProfile>,
    activeProfile: GuestProfile,
    onSelectProfile: (GuestProfile) -> Unit,
    onAddGuestClick: () -> Unit,
    onEditGuestClick: (GuestProfile) -> Unit,
    modifier: Modifier = Modifier,
) {
    val colors = LocalTrackerColors.current

    Surface(
        modifier = modifier.fillMaxWidth(),
        shape = RoundedCornerShape(18.dp),
        color = MaterialTheme.colorScheme.surface,
        border = BorderStroke(1.dp, colors.border),
    ) {
        Column(
            modifier = Modifier.padding(14.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp),
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Text(
                    text = stringResource(R.string.guests_section_title),
                    style = MaterialTheme.typography.titleSmall,
                    color = MaterialTheme.colorScheme.onSurface,
                )

                OutlinedButton(
                    onClick = onAddGuestClick,
                    modifier = Modifier
                        .minimumInteractiveComponentSize()
                        .testTag("add_guest_button"),
                    shape = RoundedCornerShape(10.dp),
                    contentPadding = PaddingValues(horizontal = 10.dp, vertical = 6.dp),
                    border = BorderStroke(1.dp, colors.pc.copy(alpha = 0.45f)),
                    colors = ButtonDefaults.outlinedButtonColors(
                        containerColor = colors.pcSoft,
                        contentColor = colors.pc,
                    ),
                ) {
                    Icon(
                        imageVector = Icons.Rounded.PersonAdd,
                        contentDescription = null,
                        modifier = Modifier.size(16.dp),
                    )
                    Spacer(Modifier.width(6.dp))
                    Text(
                        text = stringResource(R.string.guests_add_button),
                        style = MaterialTheme.typography.labelMedium,
                    )
                }
            }

            LazyRow(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                items(profiles, key = { it.id }) { profile ->
                    val isSelected = profile.id == activeProfile.id
                    val accent = profile.avatar.toAccentColor()
                    Surface(
                        modifier = Modifier
                            .clip(RoundedCornerShape(14.dp))
                            .clickable { onSelectProfile(profile) }
                            .testTag("guest_slot_${profile.id}"),
                        shape = RoundedCornerShape(14.dp),
                        color = if (isSelected) accent.copy(alpha = 0.16f) else colors.surfaceElevated,
                        border = BorderStroke(
                            width = if (isSelected) 1.5.dp else 1.dp,
                            color = if (isSelected) accent else colors.border,
                        ),
                    ) {
                        Row(
                            modifier = Modifier.padding(start = 10.dp, end = 4.dp, top = 6.dp, bottom = 6.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(32.dp)
                                    .clip(CircleShape)
                                    .background(accent.copy(alpha = 0.2f)),
                                contentAlignment = Alignment.Center,
                            ) {
                                Icon(
                                    imageVector = profile.avatar.toIcon(),
                                    contentDescription = null,
                                    tint = accent,
                                    modifier = Modifier.size(18.dp),
                                )
                            }

                            Text(
                                text = profile.name,
                                style = MaterialTheme.typography.bodyMedium,
                                fontWeight = if (isSelected) FontWeight.ExtraBold else FontWeight.SemiBold,
                                color = if (isSelected) accent else MaterialTheme.colorScheme.onSurface,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                            )

                            IconButton(
                                onClick = { onEditGuestClick(profile) },
                                modifier = Modifier
                                    .size(36.dp)
                                    .testTag("edit_guest_${profile.id}"),
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.Edit,
                                    contentDescription = stringResource(R.string.cd_edit_guest),
                                    tint = colors.muted,
                                    modifier = Modifier.size(15.dp),
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun GuestProfileDialog(
    editingProfile: GuestProfile?,
    canDelete: Boolean,
    onDismiss: () -> Unit,
    onConfirm: (name: String, avatar: GuestAvatar) -> Boolean,
    onDelete: (GuestProfile) -> Unit,
) {
    val colors = LocalTrackerColors.current
    var name by remember(editingProfile?.id) { mutableStateOf(editingProfile?.name.orEmpty()) }
    var selectedAvatar by remember(editingProfile?.id) {
        mutableStateOf(editingProfile?.avatar ?: GuestAvatar.PERSON)
    }
    var showDeleteConfirm by remember { mutableStateOf(false) }

    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = MaterialTheme.colorScheme.surface,
        title = {
            Text(
                text = stringResource(
                    if (editingProfile == null) R.string.guests_dialog_create_title
                    else R.string.guests_dialog_edit_title
                ),
            )
        },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                OutlinedTextField(
                    value = name,
                    onValueChange = { if (it.length <= 24) name = it },
                    label = { Text(stringResource(R.string.guests_name_label)) },
                    placeholder = { Text(stringResource(R.string.guests_name_hint)) },
                    singleLine = true,
                    shape = RoundedCornerShape(12.dp),
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = colors.pc,
                        unfocusedBorderColor = colors.border,
                        focusedContainerColor = colors.surfaceElevated,
                        unfocusedContainerColor = colors.surfaceElevated,
                    ),
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("guest_name_input"),
                )

                Text(
                    text = stringResource(R.string.guests_avatar_label),
                    style = MaterialTheme.typography.labelMedium,
                    color = colors.muted,
                )

                FlowRow(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    GuestAvatar.entries.forEach { avatar ->
                        val isChosen = selectedAvatar == avatar
                        val accent = avatar.toAccentColor()
                        Surface(
                            modifier = Modifier
                                .size(48.dp)
                                .clip(RoundedCornerShape(12.dp))
                                .clickable { selectedAvatar = avatar }
                                .testTag("guest_avatar_${avatar.name.lowercase()}"),
                            shape = RoundedCornerShape(12.dp),
                            color = if (isChosen) accent.copy(alpha = 0.22f) else colors.surfaceElevated,
                            border = BorderStroke(
                                width = if (isChosen) 2.dp else 1.dp,
                                color = if (isChosen) accent else colors.border,
                            ),
                        ) {
                            Box(contentAlignment = Alignment.Center) {
                                Icon(
                                    imageVector = avatar.toIcon(),
                                    contentDescription = avatar.name,
                                    tint = if (isChosen) accent else colors.muted,
                                    modifier = Modifier.size(22.dp),
                                )
                            }
                        }
                    }
                }

                if (editingProfile != null && canDelete) {
                    OutlinedButton(
                        onClick = { showDeleteConfirm = true },
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("delete_guest_button"),
                        shape = RoundedCornerShape(12.dp),
                        border = BorderStroke(1.dp, colors.danger.copy(alpha = 0.4f)),
                        colors = ButtonDefaults.outlinedButtonColors(
                            containerColor = colors.dangerSoft,
                            contentColor = colors.danger,
                        ),
                    ) {
                        Text(stringResource(R.string.guests_delete_button))
                    }
                }
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    if (onConfirm(name, selectedAvatar)) {
                        onDismiss()
                    }
                },
                modifier = Modifier.testTag("confirm_guest_button"),
            ) {
                Text(stringResource(R.string.dialog_confirm))
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text(stringResource(R.string.dialog_cancel))
            }
        },
    )

    if (showDeleteConfirm && editingProfile != null) {
        AlertDialog(
            onDismissRequest = { showDeleteConfirm = false },
            containerColor = MaterialTheme.colorScheme.surface,
            title = { Text(stringResource(R.string.guests_delete_confirm_title)) },
            text = {
                Text(stringResource(R.string.guests_delete_confirm_msg, editingProfile.name))
            },
            confirmButton = {
                Button(
                    onClick = {
                        showDeleteConfirm = false
                        onDelete(editingProfile)
                        onDismiss()
                    },
                    modifier = Modifier.testTag("confirm_delete_guest_button"),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = colors.danger,
                        contentColor = MaterialTheme.colorScheme.onError,
                    ),
                ) {
                    Text(stringResource(R.string.dialog_confirm))
                }
            },
            dismissButton = {
                TextButton(onClick = { showDeleteConfirm = false }) {
                    Text(stringResource(R.string.dialog_cancel))
                }
            },
        )
    }
}
