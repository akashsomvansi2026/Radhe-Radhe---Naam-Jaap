package com.skysoftsolutions.localaiapp.feature.jaap.presentation

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.Undo
import androidx.compose.material.icons.rounded.BrightnessHigh
import androidx.compose.material.icons.rounded.BrightnessLow
import androidx.compose.material.icons.rounded.MusicNote
import androidx.compose.material.icons.rounded.MusicOff
import androidx.compose.material.icons.rounded.Vibration
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.skysoftsolutions.localaiapp.R
import com.skysoftsolutions.localaiapp.core.designsystem.DevotionalPalette
import com.skysoftsolutions.localaiapp.core.designsystem.RadheTheme
import com.skysoftsolutions.localaiapp.core.designsystem.component.ConfirmationDialog
import com.skysoftsolutions.localaiapp.core.designsystem.component.DevotionalTopBar
import com.skysoftsolutions.localaiapp.core.designsystem.component.DigitalMalaCounter
import com.skysoftsolutions.localaiapp.core.designsystem.component.JaapTapButton
import java.text.NumberFormat
import java.util.Locale

@Composable
fun JaapRoute(
    contentPadding: PaddingValues,
    onBackClick: () -> Unit,
    viewModel: JaapViewModel = hiltViewModel()
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    val view = LocalView.current

    DisposableEffect(uiState.keepScreenAwake) {
        val previous = view.keepScreenOn
        view.keepScreenOn = uiState.keepScreenAwake
        onDispose {
            view.keepScreenOn = previous
        }
    }

    JaapScreen(
        uiState = uiState,
        presetTargets = viewModel.presetTargets,
        contentPadding = contentPadding,
        onBackClick = onBackClick,
        onTapChant = viewModel::onIncrementTap,
        onDecrement = viewModel::onDecrementTap,
        onUndo = viewModel::onUndoTap,
        onSelectTarget = viewModel::onSelectTarget,
        onOpenCustomTarget = viewModel::onOpenCustomTargetDialog,
        onDismissCustomTarget = viewModel::onDismissCustomTargetDialog,
        onConfirmCustomTarget = viewModel::onConfirmCustomTarget,
        onRequestReset = viewModel::onRequestReset,
        onDismissReset = viewModel::onDismissReset,
        onConfirmReset = viewModel::onConfirmReset,
        onSaveSession = viewModel::onSaveAndNewSession,
        onToggleSound = viewModel::toggleSound,
        onToggleVibration = viewModel::toggleVibration,
        onToggleKeepAwake = viewModel::toggleKeepScreenAwake
    )
}

@Composable
fun JaapScreen(
    uiState: JaapUiState,
    presetTargets: List<Int>,
    contentPadding: PaddingValues,
    onBackClick: () -> Unit,
    onTapChant: () -> Unit,
    onDecrement: () -> Unit,
    onUndo: () -> Unit,
    onSelectTarget: (Int) -> Unit,
    onOpenCustomTarget: () -> Unit,
    onDismissCustomTarget: () -> Unit,
    onConfirmCustomTarget: (Int) -> Unit,
    onRequestReset: () -> Unit,
    onDismissReset: () -> Unit,
    onConfirmReset: () -> Unit,
    onSaveSession: () -> Unit,
    onToggleSound: () -> Unit,
    onToggleVibration: () -> Unit,
    onToggleKeepAwake: () -> Unit
) {
    val colors = RadheTheme.colors
    val numberFmt = NumberFormat.getIntegerInstance(Locale.getDefault())
    val live = uiState.liveState

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(bottom = contentPadding.calculateBottomPadding() + 14.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        DevotionalTopBar(
            title = stringResource(id = R.string.app_title_hindi),
            subtitle = stringResource(id = R.string.app_subtitle_hindi),
            onBackClick = onBackClick,
            trailingContent = {
                Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    SmallToggleIcon(
                        icon = if (uiState.keepScreenAwake) Icons.Rounded.BrightnessHigh else Icons.Rounded.BrightnessLow,
                        active = uiState.keepScreenAwake,
                        contentDescription = stringResource(id = R.string.jaap_keep_awake),
                        onClick = onToggleKeepAwake
                    )
                    SmallToggleIcon(
                        icon = if (uiState.soundEnabled) Icons.Rounded.MusicNote else Icons.Rounded.MusicOff,
                        active = uiState.soundEnabled,
                        contentDescription = "Sound feedback",
                        onClick = onToggleSound
                    )
                }
            }
        )

        // Compact Maharaj Ji portrait + quote header
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Image(
                painter = painterResource(id = R.drawable.maharaj_jaap),
                contentDescription = "Shri Premanand Ji Maharaj artwork",
                contentScale = ContentScale.Fit,
                modifier = Modifier
                    .size(92.dp)
                    .clip(RoundedCornerShape(18.dp))
                    .border(1.5.dp, DevotionalPalette.DivineGold.copy(alpha = 0.7f), RoundedCornerShape(18.dp))
            )
            Column(
                modifier = Modifier
                    .weight(1f)
                    .clip(RoundedCornerShape(16.dp))
                    .background(Color.Black.copy(alpha = 0.2f))
                    .border(1.dp, DevotionalPalette.DivineGold.copy(alpha = 0.3f), RoundedCornerShape(16.dp))
                    .padding(10.dp)
            ) {
                Text(
                    text = "“${uiState.quoteText}”",
                    style = MaterialTheme.typography.bodyMedium.copy(
                        color = DevotionalPalette.SoftCream,
                        fontWeight = FontWeight.Medium
                    ),
                    maxLines = 3,
                    overflow = TextOverflow.Ellipsis
                )
            }
        }

        Spacer(modifier = Modifier.height(8.dp))

        // Digital Mala Ring with flanked - / + buttons
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 12.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceEvenly
        ) {
            CircularStepButton(
                iconRes = R.drawable.ic_minus,
                contentDescription = "Decrement count",
                enabled = live.todayTotalChants > 0 || live.sessionChantCount > 0,
                onClick = onDecrement
            )

            DigitalMalaCounter(
                currentBeadCount = uiState.displayBeads,
                malaUnit = 108,
                justCompletedMala = uiState.justCompletedMala
            )

            CircularStepButton(
                iconRes = R.drawable.ic_plus,
                contentDescription = "Increment count",
                enabled = true,
                onClick = onTapChant
            )
        }

        Spacer(modifier = Modifier.height(8.dp))

        // Stats Summary Pill Strip (Completed Malas, Today Total, Daily Goal)
        Surface(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp),
            shape = RoundedCornerShape(18.dp),
            color = colors.cardSurface,
            border = BorderStroke(1.dp, colors.cardBorder),
            shadowElevation = 4.dp
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(vertical = 10.dp, horizontal = 12.dp),
                horizontalArrangement = Arrangement.SpaceEvenly,
                verticalAlignment = Alignment.CenterVertically
            ) {
                JaapMiniMetric(
                    label = stringResource(id = R.string.stat_completed_malas),
                    value = numberFmt.format(live.todayCompletedMalas),
                    modifier = Modifier.weight(1f)
                )
                Box(
                    modifier = Modifier
                        .width(1.dp)
                        .height(30.dp)
                        .background(colors.cardBorder)
                )
                JaapMiniMetric(
                    label = stringResource(id = R.string.stat_today_jaap),
                    value = numberFmt.format(live.todayTotalChants),
                    modifier = Modifier.weight(1f)
                )
                Box(
                    modifier = Modifier
                        .width(1.dp)
                        .height(30.dp)
                        .background(colors.cardBorder)
                )
                JaapMiniMetric(
                    label = stringResource(id = R.string.daily_sankalp_card_title),
                    value = "${numberFmt.format(live.todayTotalChants)} / ${numberFmt.format(live.dailyGoal)}",
                    modifier = Modifier.weight(1.2f)
                )
            }
        }

        Spacer(modifier = Modifier.height(10.dp))

        // Session Target Selector
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            val targetStatus = if (live.sessionTarget > 0) {
                "${stringResource(id = R.string.jaap_session_target)}: ${live.sessionChantCount} / ${numberFmt.format(live.sessionTarget)}"
            } else {
                "${stringResource(id = R.string.jaap_session_target)}: ${live.sessionChantCount} (${stringResource(id = R.string.jaap_unlimited)})"
            }
            Text(
                text = targetStatus + if (uiState.sessionTargetReached) " ✓" else "",
                style = MaterialTheme.typography.labelLarge.copy(
                    color = if (uiState.sessionTargetReached) DevotionalPalette.SuccessGreen else colors.textPrimary,
                    fontWeight = FontWeight.Bold
                )
            )
            Spacer(modifier = Modifier.height(6.dp))

            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                presetTargets.forEach { target ->
                    TargetPill(
                        label = numberFmt.format(target),
                        selected = live.sessionTarget == target,
                        onClick = { onSelectTarget(target) }
                    )
                }
                val isCustom = live.sessionTarget > 0 && live.sessionTarget !in presetTargets
                TargetPill(
                    label = if (isCustom) "${stringResource(id = R.string.jaap_custom)} (${live.sessionTarget})" else stringResource(id = R.string.jaap_custom),
                    selected = isCustom,
                    onClick = onOpenCustomTarget
                )
                TargetPill(
                    label = stringResource(id = R.string.jaap_unlimited),
                    selected = live.sessionTarget == 0,
                    onClick = { onSelectTarget(0) }
                )
            }
        }

        Spacer(modifier = Modifier.height(12.dp))

        AnimatedVisibility(visible = uiState.sessionSavedBanner) {
            Surface(
                shape = RoundedCornerShape(16.dp),
                color = DevotionalPalette.SuccessGreenSoft,
                modifier = Modifier.padding(bottom = 8.dp)
            ) {
                Text(
                    text = "✓ ${stringResource(id = R.string.jaap_save)}",
                    style = MaterialTheme.typography.labelLarge.copy(color = DevotionalPalette.SuccessGreen),
                    modifier = Modifier.padding(horizontal = 16.dp, vertical = 6.dp)
                )
            }
        }

        // Ergonomic One-Handed Primary Action Row: Reset - Big Tap Button - Undo / Save
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceEvenly
        ) {
            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                SecondaryActionCircle(
                    iconRes = R.drawable.ic_reset,
                    label = stringResource(id = R.string.jaap_reset),
                    onClick = onRequestReset
                )
                SecondaryVectorCircle(
                    icon = Icons.Rounded.Vibration,
                    label = if (uiState.vibrationEnabled) "Vibrate On" else "Vibrate Off",
                    active = uiState.vibrationEnabled,
                    onClick = onToggleVibration
                )
            }

            JaapTapButton(
                label = stringResource(id = R.string.jaap_tap_label),
                onTap = onTapChant
            )

            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                SecondaryActionCircle(
                    iconRes = R.drawable.ic_save,
                    label = stringResource(id = R.string.jaap_save),
                    onClick = onSaveSession
                )
                SecondaryVectorCircle(
                    icon = Icons.AutoMirrored.Rounded.Undo,
                    label = stringResource(id = R.string.jaap_undo),
                    active = uiState.canUndo,
                    enabled = uiState.canUndo,
                    onClick = onUndo
                )
            }
        }
    }

    if (uiState.showResetDialog) {
        ConfirmationDialog(
            title = stringResource(id = R.string.jaap_reset_confirm_title),
            message = stringResource(id = R.string.jaap_reset_confirm_msg),
            confirmText = stringResource(id = R.string.confirm),
            cancelText = stringResource(id = R.string.cancel),
            onConfirm = onConfirmReset,
            onDismiss = onDismissReset,
            isDestructive = true
        )
    }

    if (uiState.showCustomTargetDialog) {
        CustomSessionTargetDialog(
            initialTarget = if (live.sessionTarget > 0) live.sessionTarget.toString() else "216",
            onConfirm = onConfirmCustomTarget,
            onDismiss = onDismissCustomTarget
        )
    }
}

@Composable
private fun SmallToggleIcon(
    icon: ImageVector,
    active: Boolean,
    contentDescription: String,
    onClick: () -> Unit
) {
    Surface(
        modifier = Modifier
            .size(48.dp)
            .clip(CircleShape)
            .clickable(role = Role.Switch, onClick = onClick),
        shape = CircleShape,
        color = if (active) DevotionalPalette.DivineGold else Color.White.copy(alpha = 0.85f),
        shadowElevation = 4.dp
    ) {
        Box(contentAlignment = Alignment.Center) {
            Icon(
                imageVector = icon,
                contentDescription = contentDescription,
                tint = DevotionalPalette.DeepPurple,
                modifier = Modifier.size(22.dp)
            )
        }
    }
}

@Composable
private fun CircularStepButton(
    iconRes: Int,
    contentDescription: String,
    enabled: Boolean,
    onClick: () -> Unit
) {
    val colors = RadheTheme.colors
    Surface(
        modifier = Modifier
            .size(52.dp)
            .clip(CircleShape)
            .clickable(enabled = enabled, role = Role.Button, onClick = onClick),
        shape = CircleShape,
        color = if (enabled) colors.cardSurface else colors.cardSurface.copy(alpha = 0.5f),
        border = BorderStroke(1.2.dp, colors.cardBorder),
        shadowElevation = 4.dp
    ) {
        Box(contentAlignment = Alignment.Center) {
            Icon(
                painter = painterResource(id = iconRes),
                contentDescription = contentDescription,
                tint = if (enabled) colors.textPrimary else colors.textSecondary.copy(alpha = 0.4f),
                modifier = Modifier.size(24.dp)
            )
        }
    }
}

@Composable
private fun JaapMiniMetric(
    label: String,
    value: String,
    modifier: Modifier = Modifier
) {
    val colors = RadheTheme.colors
    Column(
        modifier = modifier,
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Text(
            text = label,
            style = MaterialTheme.typography.labelSmall.copy(color = colors.textSecondary),
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
            textAlign = TextAlign.Center
        )
        Text(
            text = value,
            style = MaterialTheme.typography.titleMedium.copy(
                color = colors.textPrimary,
                fontWeight = FontWeight.Bold
            ),
            maxLines = 1,
            overflow = TextOverflow.Ellipsis
        )
    }
}

@Composable
private fun TargetPill(
    label: String,
    selected: Boolean,
    onClick: () -> Unit
) {
    val colors = RadheTheme.colors
    Surface(
        modifier = Modifier
            .height(48.dp)
            .clip(RoundedCornerShape(24.dp))
            .clickable(role = Role.RadioButton, onClick = onClick),
        shape = RoundedCornerShape(24.dp),
        color = if (selected) DevotionalPalette.PrimaryRose else colors.cardSurface,
        border = BorderStroke(
            width = 1.2.dp,
            color = if (selected) DevotionalPalette.DivineGold else colors.cardBorder
        )
    ) {
        Box(
            modifier = Modifier.padding(horizontal = 16.dp),
            contentAlignment = Alignment.Center
        ) {
            Text(
                text = label,
                style = MaterialTheme.typography.labelLarge.copy(
                    color = if (selected) Color.White else colors.textPrimary,
                    fontWeight = FontWeight.Bold
                )
            )
        }
    }
}

@Composable
private fun SecondaryActionCircle(
    iconRes: Int,
    label: String,
    onClick: () -> Unit
) {
    val colors = RadheTheme.colors
    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        modifier = Modifier
            .clip(RoundedCornerShape(14.dp))
            .clickable(role = Role.Button, onClick = onClick)
            .padding(4.dp)
            .semantics { contentDescription = label }
    ) {
        Surface(
            modifier = Modifier.size(48.dp),
            shape = CircleShape,
            color = colors.cardSurface,
            border = BorderStroke(1.dp, colors.cardBorder),
            shadowElevation = 3.dp
        ) {
            Box(contentAlignment = Alignment.Center) {
                Icon(
                    painter = painterResource(id = iconRes),
                    contentDescription = null,
                    tint = colors.accentRose,
                    modifier = Modifier.size(22.dp)
                )
            }
        }
        Spacer(modifier = Modifier.height(3.dp))
        Text(
            text = label,
            style = MaterialTheme.typography.labelSmall.copy(
                color = colors.textPrimary,
                fontSize = 11.sp
            ),
            maxLines = 1
        )
    }
}

@Composable
private fun SecondaryVectorCircle(
    icon: ImageVector,
    label: String,
    active: Boolean,
    enabled: Boolean = true,
    onClick: () -> Unit
) {
    val colors = RadheTheme.colors
    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        modifier = Modifier
            .clip(RoundedCornerShape(14.dp))
            .clickable(enabled = enabled, role = Role.Button, onClick = onClick)
            .padding(4.dp)
            .semantics { contentDescription = label }
    ) {
        Surface(
            modifier = Modifier.size(48.dp),
            shape = CircleShape,
            color = if (active) colors.goldSoft else colors.cardSurface,
            border = BorderStroke(1.dp, if (active) DevotionalPalette.DivineGold else colors.cardBorder),
            shadowElevation = 3.dp
        ) {
            Box(contentAlignment = Alignment.Center) {
                Icon(
                    imageVector = icon,
                    contentDescription = null,
                    tint = if (enabled) colors.textPrimary else colors.textSecondary.copy(alpha = 0.4f),
                    modifier = Modifier.size(20.dp)
                )
            }
        }
        Spacer(modifier = Modifier.height(3.dp))
        Text(
            text = label,
            style = MaterialTheme.typography.labelSmall.copy(
                color = if (enabled) colors.textPrimary else colors.textSecondary.copy(alpha = 0.5f),
                fontSize = 10.sp
            ),
            maxLines = 1
        )
    }
}

@Composable
private fun CustomSessionTargetDialog(
    initialTarget: String,
    onConfirm: (Int) -> Unit,
    onDismiss: () -> Unit
) {
    val colors = RadheTheme.colors
    var input by remember { mutableStateOf(initialTarget) }

    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = colors.cardSurface,
        title = { Text(text = stringResource(id = R.string.jaap_session_target)) },
        text = {
            OutlinedTextField(
                value = input,
                onValueChange = { input = it.filter { c -> c.isDigit() }.take(6) },
                singleLine = true,
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                label = { Text(stringResource(id = R.string.jaap_custom)) }
            )
        },
        confirmButton = {
            Button(
                onClick = {
                    val value = input.toIntOrNull()?.coerceAtLeast(1) ?: 108
                    onConfirm(value)
                },
                colors = ButtonDefaults.buttonColors(containerColor = DevotionalPalette.PrimaryRose),
                modifier = Modifier.height(48.dp)
            ) {
                Text(stringResource(id = R.string.save))
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss, modifier = Modifier.height(48.dp)) {
                Text(stringResource(id = R.string.cancel))
            }
        }
    )
}
