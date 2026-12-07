package com.skysoftsolutions.localaiapp.feature.sankalp.presentation

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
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
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Celebration
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.NotificationsActive
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.skysoftsolutions.localaiapp.R
import com.skysoftsolutions.localaiapp.core.common.DateUtils
import com.skysoftsolutions.localaiapp.core.designsystem.DevotionalPalette
import com.skysoftsolutions.localaiapp.core.designsystem.RadheTheme
import com.skysoftsolutions.localaiapp.core.designsystem.component.DevotionalTopBar
import com.skysoftsolutions.localaiapp.core.designsystem.component.EmptyState
import com.skysoftsolutions.localaiapp.core.designsystem.component.GoldenGradientButton
import com.skysoftsolutions.localaiapp.core.designsystem.component.SadhanaStatCard
import com.skysoftsolutions.localaiapp.core.designsystem.component.SankalpProgressCard
import java.text.NumberFormat
import java.util.Locale

@Composable
fun SankalpRoute(
    contentPadding: PaddingValues,
    onBackClick: () -> Unit,
    onOpenReminders: () -> Unit,
    viewModel: SankalpViewModel = hiltViewModel()
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    SankalpScreen(
        uiState = uiState,
        presetGoals = viewModel.presetGoals,
        contentPadding = contentPadding,
        onBackClick = onBackClick,
        onSelectPreset = viewModel::selectPresetGoal,
        onSelectCustom = viewModel::selectCustomMode,
        onCustomInputChange = viewModel::updateCustomInput,
        onSaveGoal = viewModel::saveDailySankalp,
        onOpenReminders = onOpenReminders
    )
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun SankalpScreen(
    uiState: SankalpUiState,
    presetGoals: List<Long>,
    contentPadding: PaddingValues,
    onBackClick: () -> Unit,
    onSelectPreset: (Long) -> Unit,
    onSelectCustom: () -> Unit,
    onCustomInputChange: (String) -> Unit,
    onSaveGoal: () -> Unit,
    onOpenReminders: () -> Unit
) {
    val colors = RadheTheme.colors
    val numberFmt = NumberFormat.getIntegerInstance(Locale.getDefault())
    val stats = uiState.stats
    val remaining = (stats.dailyGoal - stats.todayChants).coerceAtLeast(0L)
    val isComplete = stats.todayChants >= stats.dailyGoal

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(bottom = contentPadding.calculateBottomPadding() + 18.dp)
    ) {
        DevotionalTopBar(
            title = stringResource(id = R.string.shortcut_sankalp),
            subtitle = stringResource(id = R.string.app_title_hindi),
            onBackClick = onBackClick,
            rightIcon = Icons.Rounded.NotificationsActive,
            rightIconDescription = stringResource(id = R.string.shortcut_reminder),
            onRightClick = onOpenReminders
        )

        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            AnimatedVisibility(visible = isComplete) {
                Surface(
                    shape = RoundedCornerShape(20.dp),
                    color = colors.goldSoft,
                    border = BorderStroke(1.5.dp, DevotionalPalette.DivineGold),
                    shadowElevation = 4.dp
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(14.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Celebration,
                            contentDescription = null,
                            tint = DevotionalPalette.PrimaryRose,
                            modifier = Modifier.size(28.dp)
                        )
                        Spacer(modifier = Modifier.width(10.dp))
                        Column {
                            Text(
                                text = stringResource(id = R.string.sankalp_complete_badge),
                                style = MaterialTheme.typography.titleMedium.copy(
                                    color = DevotionalPalette.PrimaryText,
                                    fontWeight = FontWeight.Bold
                                )
                            )
                            Text(
                                text = "राधे राधे! आज का दैनिक नाम जप संकल्प पूर्ण हुआ।",
                                style = MaterialTheme.typography.bodySmall.copy(
                                    color = DevotionalPalette.PrimaryText
                                )
                            )
                        }
                    }
                }
            }

            SankalpProgressCard(
                todayCount = stats.todayChants,
                dailyGoal = stats.dailyGoal,
                onEditGoalClick = {}
            )

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                SadhanaStatCard(
                    label = "शेष जप / Remaining",
                    value = numberFmt.format(remaining),
                    iconPainter = painterResource(id = R.drawable.ic_sankalp),
                    modifier = Modifier.weight(1f)
                )
                SadhanaStatCard(
                    label = stringResource(id = R.string.stat_completed_malas),
                    value = numberFmt.format(stats.todayMalas),
                    iconPainter = painterResource(id = R.drawable.ic_mala),
                    modifier = Modifier.weight(1f)
                )
            }

            // Goal Editor Card
            Surface(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(22.dp),
                color = colors.cardSurface,
                border = BorderStroke(1.2.dp, colors.cardBorder),
                shadowElevation = 4.dp
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Text(
                        text = "दैनिक लक्ष्य निर्धारित करें / Set Daily Sankalp",
                        style = MaterialTheme.typography.titleMedium.copy(
                            color = colors.textPrimary,
                            fontWeight = FontWeight.Bold
                        )
                    )
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        text = "लक्ष्य बदलने से आज या पिछले जप की संख्या नहीं मिटती।",
                        style = MaterialTheme.typography.bodySmall.copy(color = colors.textSecondary)
                    )
                    Spacer(modifier = Modifier.height(12.dp))

                    FlowRow(
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        presetGoals.forEach { preset ->
                            val selected = !uiState.isCustomMode && uiState.selectedDraftGoal == preset
                            SankalpGoalChip(
                                label = numberFmt.format(preset),
                                selected = selected,
                                onClick = { onSelectPreset(preset) }
                            )
                        }
                        SankalpGoalChip(
                            label = stringResource(id = R.string.jaap_custom),
                            selected = uiState.isCustomMode,
                            onClick = onSelectCustom
                        )
                    }

                    if (uiState.isCustomMode) {
                        Spacer(modifier = Modifier.height(12.dp))
                        OutlinedTextField(
                            value = uiState.customGoalInput,
                            onValueChange = onCustomInputChange,
                            singleLine = true,
                            label = { Text(stringResource(id = R.string.jaap_custom)) },
                            placeholder = { Text("e.g. 2160") },
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                            modifier = Modifier.fillMaxWidth()
                        )
                    }

                    Spacer(modifier = Modifier.height(14.dp))

                    GoldenGradientButton(
                        text = "${stringResource(id = R.string.save)} (${numberFmt.format(uiState.selectedDraftGoal)})",
                        showTrailingChevron = false,
                        onClick = onSaveGoal
                    )

                    AnimatedVisibility(visible = uiState.goalUpdatedBanner) {
                        Text(
                            text = "✓ दैनिक संकल्प सुरक्षित किया गया।",
                            style = MaterialTheme.typography.labelLarge.copy(color = DevotionalPalette.SuccessGreen),
                            modifier = Modifier.padding(top = 8.dp)
                        )
                    }
                }
            }

            // Optional Reminder shortcut
            OutlinedButton(
                onClick = onOpenReminders,
                shape = RoundedCornerShape(18.dp),
                border = BorderStroke(1.dp, colors.cardBorder),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(50.dp)
            ) {
                Icon(
                    imageVector = Icons.Rounded.NotificationsActive,
                    contentDescription = null,
                    tint = colors.accentRose,
                    modifier = Modifier.size(20.dp)
                )
                Spacer(modifier = Modifier.width(8.dp))
                Text(
                    text = "${stringResource(id = R.string.shortcut_reminder)} सेट करें",
                    color = colors.textPrimary
                )
            }

            // Goal Completion History
            Text(
                text = "संकल्प पूर्ति इतिहास / Goal History",
                style = MaterialTheme.typography.titleMedium.copy(
                    color = colors.textPrimary,
                    fontWeight = FontWeight.Bold
                ),
                modifier = Modifier.padding(top = 4.dp)
            )

            if (uiState.dailyGoalRecords.isEmpty()) {
                EmptyState(
                    title = "अभी कोई इतिहास नहीं है",
                    message = "नाम जप प्रारंभ करते ही आपका दैनिक संकल्प इतिहास यहाँ दिखेगा।"
                )
            } else {
                uiState.dailyGoalRecords.forEach { day ->
                    Surface(
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(16.dp),
                        color = colors.cardSurface,
                        border = BorderStroke(1.dp, colors.cardBorder)
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 14.dp, vertical = 12.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Column {
                                Text(
                                    text = DateUtils.formatDisplayDate(day.dateKey),
                                    style = MaterialTheme.typography.titleSmall.copy(
                                        color = colors.textPrimary,
                                        fontWeight = FontWeight.SemiBold
                                    )
                                )
                                Text(
                                    text = "${numberFmt.format(day.totalChants)} / ${numberFmt.format(day.dailyGoal)} (${day.completedMalas} Mala)",
                                    style = MaterialTheme.typography.bodySmall.copy(
                                        color = colors.textSecondary
                                    )
                                )
                            }
                            if (day.goalCompleted) {
                                Icon(
                                    imageVector = Icons.Rounded.CheckCircle,
                                    contentDescription = "Completed",
                                    tint = DevotionalPalette.SuccessGreen,
                                    modifier = Modifier.size(22.dp)
                                )
                            } else {
                                val pct = ((day.totalChants * 100) / day.dailyGoal.coerceAtLeast(1L)).toInt()
                                Text(
                                    text = "$pct%",
                                    style = MaterialTheme.typography.labelLarge.copy(
                                        color = colors.accentRose,
                                        fontWeight = FontWeight.Bold
                                    )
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
private fun SankalpGoalChip(
    label: String,
    selected: Boolean,
    onClick: () -> Unit
) {
    val colors = RadheTheme.colors
    Surface(
        modifier = Modifier
            .height(48.dp)
            .clip(RoundedCornerShape(24.dp))
            .clickable(onClick = onClick),
        shape = RoundedCornerShape(24.dp),
        color = if (selected) DevotionalPalette.PrimaryRose else colors.cardElevated,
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
