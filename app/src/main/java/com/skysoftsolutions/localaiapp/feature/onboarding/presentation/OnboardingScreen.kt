package com.skysoftsolutions.localaiapp.feature.onboarding.presentation

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AutoGraph
import androidx.compose.material.icons.rounded.CalendarMonth
import androidx.compose.material.icons.rounded.LocalFireDepartment
import androidx.compose.material.icons.rounded.NotificationsActive
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.skysoftsolutions.localaiapp.R
import com.skysoftsolutions.localaiapp.core.designsystem.DevotionalPalette
import com.skysoftsolutions.localaiapp.core.designsystem.RadheTheme
import com.skysoftsolutions.localaiapp.core.designsystem.component.DevotionalBackground
import com.skysoftsolutions.localaiapp.core.designsystem.component.DigitalMalaCounter
import com.skysoftsolutions.localaiapp.core.designsystem.component.GoldenGradientButton
import com.skysoftsolutions.localaiapp.core.designsystem.component.LotusDivider
import com.skysoftsolutions.localaiapp.core.designsystem.component.SadhanaStatCard
import kotlinx.coroutines.launch
import java.text.NumberFormat
import java.util.Locale

@Composable
fun OnboardingRoute(
    onFinished: () -> Unit,
    viewModel: OnboardingViewModel = hiltViewModel()
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    OnboardingScreen(
        uiState = uiState,
        presetGoals = viewModel.presetGoals,
        onSelectPresetGoal = viewModel::selectPresetGoal,
        onSelectCustomMode = viewModel::selectCustomGoalMode,
        onCustomGoalChange = viewModel::updateCustomGoalInput,
        onComplete = { viewModel.completeOnboarding(onFinished) }
    )
}

@Composable
fun OnboardingScreen(
    uiState: OnboardingUiState,
    presetGoals: List<Long>,
    onSelectPresetGoal: (Long) -> Unit,
    onSelectCustomMode: () -> Unit,
    onCustomGoalChange: (String) -> Unit,
    onComplete: () -> Unit
) {
    val pagerState = rememberPagerState(pageCount = { 3 })
    val scope = rememberCoroutineScope()

    DevotionalBackground(showTempleSilhouette = true, useHeroTopGradient = true) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .statusBarsPadding()
                .navigationBarsPadding()
        ) {
            // Top bar with Skip
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 6.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "|| राधे राधे ||",
                    style = MaterialTheme.typography.titleSmall.copy(
                        color = DevotionalPalette.DivineGoldLight,
                        fontWeight = FontWeight.SemiBold
                    )
                )
                TextButton(
                    onClick = onComplete,
                    modifier = Modifier.height(48.dp)
                ) {
                    Text(
                        text = "${stringResource(id = R.string.onboarding_skip)} >",
                        style = MaterialTheme.typography.labelLarge.copy(
                            color = DevotionalPalette.SoftCream
                        )
                    )
                }
            }

            HorizontalPager(
                state = pagerState,
                modifier = Modifier.weight(1f)
            ) { page ->
                when (page) {
                    0 -> WelcomeOnboardingPage()
                    1 -> SankalpOnboardingPage(
                        uiState = uiState,
                        presetGoals = presetGoals,
                        onSelectPresetGoal = onSelectPresetGoal,
                        onSelectCustomMode = onSelectCustomMode,
                        onCustomGoalChange = onCustomGoalChange
                    )
                    else -> ProgressPreviewOnboardingPage()
                }
            }

            // Page indicator + Bottom CTA
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 24.dp, vertical = 14.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Row(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    repeat(3) { idx ->
                        val active = pagerState.currentPage == idx
                        Box(
                            modifier = Modifier
                                .height(8.dp)
                                .width(if (active) 24.dp else 8.dp)
                                .clip(CircleShape)
                                .background(
                                    if (active) DevotionalPalette.PrimaryRose
                                    else DevotionalPalette.PrimaryRose.copy(alpha = 0.28f)
                                )
                        )
                    }
                }
                Spacer(modifier = Modifier.height(14.dp))

                val ctaText = when (pagerState.currentPage) {
                    0 -> stringResource(id = R.string.onboarding_next)
                    1 -> stringResource(id = R.string.onboarding_sankalp_confirm)
                    else -> stringResource(id = R.string.onboarding_start)
                }

                GoldenGradientButton(
                    text = ctaText,
                    enabled = !uiState.isSaving,
                    onClick = {
                        if (pagerState.currentPage < 2) {
                            scope.launch {
                                pagerState.animateScrollToPage(pagerState.currentPage + 1)
                            }
                        } else {
                            onComplete()
                        }
                    }
                )
            }
        }
    }
}

@Composable
private fun WelcomeOnboardingPage() {
    val colors = RadheTheme.colors
    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 20.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Box(
            modifier = Modifier.size(210.dp),
            contentAlignment = Alignment.Center
        ) {
            Image(
                painter = painterResource(id = R.drawable.divine_halo),
                contentDescription = null,
                modifier = Modifier
                    .size(210.dp)
                    .alpha(0.75f)
            )
            Image(
                painter = painterResource(id = R.drawable.premanand_maharaj),
                contentDescription = "Shri Premanand Ji Maharaj artwork",
                contentScale = ContentScale.Fit,
                modifier = Modifier
                    .size(168.dp)
                    .clip(RoundedCornerShape(24.dp))
                    .border(2.dp, DevotionalPalette.DivineGold, RoundedCornerShape(24.dp))
            )
        }

        Surface(
            shape = RoundedCornerShape(22.dp),
            color = colors.cardSurface,
            border = BorderStroke(1.5.dp, DevotionalPalette.DivineGold),
            shadowElevation = 6.dp
        ) {
            Column(
                modifier = Modifier.padding(horizontal = 28.dp, vertical = 10.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Text(
                    text = stringResource(id = R.string.app_title_hindi),
                    style = MaterialTheme.typography.headlineLarge.copy(
                        color = colors.accentRose,
                        fontWeight = FontWeight.ExtraBold
                    )
                )
                Text(
                    text = stringResource(id = R.string.app_subtitle_hindi),
                    style = MaterialTheme.typography.titleSmall.copy(
                        color = colors.textSecondary
                    )
                )
            }
        }

        Spacer(modifier = Modifier.height(16.dp))

        Text(
            text = stringResource(id = R.string.onboarding_welcome_title),
            style = MaterialTheme.typography.headlineSmall.copy(
                color = colors.textPrimary,
                fontWeight = FontWeight.Bold
            ),
            textAlign = TextAlign.Center
        )
        Spacer(modifier = Modifier.height(8.dp))
        Text(
            text = stringResource(id = R.string.onboarding_welcome_desc),
            style = MaterialTheme.typography.bodyMedium.copy(
                color = colors.textSecondary
            ),
            textAlign = TextAlign.Center
        )

        Spacer(modifier = Modifier.height(16.dp))
        LotusDivider(modifier = Modifier.fillMaxWidth(0.6f))
        Spacer(modifier = Modifier.height(16.dp))

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            OnboardingMiniHighlight(
                label = stringResource(id = R.string.onboarding_feature_mala),
                painterRes = R.drawable.ic_mala,
                modifier = Modifier.weight(1f)
            )
            OnboardingMiniHighlight(
                label = stringResource(id = R.string.onboarding_feature_sankalp),
                painterRes = R.drawable.ic_sankalp,
                modifier = Modifier.weight(1f)
            )
            OnboardingMiniHighlight(
                label = stringResource(id = R.string.onboarding_feature_progress),
                painterRes = R.drawable.ic_history,
                modifier = Modifier.weight(1f)
            )
        }
        Spacer(modifier = Modifier.height(12.dp))
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun SankalpOnboardingPage(
    uiState: OnboardingUiState,
    presetGoals: List<Long>,
    onSelectPresetGoal: (Long) -> Unit,
    onSelectCustomMode: () -> Unit,
    onCustomGoalChange: (String) -> Unit
) {
    val colors = RadheTheme.colors
    val numberFmt = NumberFormat.getIntegerInstance(Locale.getDefault())

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 20.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Image(
            painter = painterResource(id = R.drawable.maharaj_dashboard),
            contentDescription = "Shri Premanand Ji Maharaj artwork",
            contentScale = ContentScale.Fit,
            modifier = Modifier
                .height(130.dp)
                .clip(RoundedCornerShape(20.dp))
                .border(1.5.dp, DevotionalPalette.DivineGold, RoundedCornerShape(20.dp))
        )

        Spacer(modifier = Modifier.height(12.dp))

        Text(
            text = stringResource(id = R.string.onboarding_sankalp_title),
            style = MaterialTheme.typography.headlineMedium.copy(
                color = colors.textPrimary,
                fontWeight = FontWeight.Bold
            ),
            textAlign = TextAlign.Center
        )
        Spacer(modifier = Modifier.height(6.dp))
        Text(
            text = stringResource(id = R.string.onboarding_sankalp_desc),
            style = MaterialTheme.typography.bodyMedium.copy(color = colors.textSecondary),
            textAlign = TextAlign.Center
        )

        Spacer(modifier = Modifier.height(14.dp))

        Surface(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(22.dp),
            color = colors.cardSurface,
            border = BorderStroke(1.5.dp, DevotionalPalette.DivineGold),
            shadowElevation = 6.dp
        ) {
            Column(
                modifier = Modifier.padding(16.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Text(
                    text = stringResource(id = R.string.onboarding_sankalp_label),
                    style = MaterialTheme.typography.titleMedium.copy(
                        color = colors.accentRose,
                        fontWeight = FontWeight.Bold
                    )
                )
                Spacer(modifier = Modifier.height(6.dp))
                Text(
                    text = "मैं प्रतिदिन कम से कम ${numberFmt.format(uiState.selectedGoal)} बार “राधे राधे” नाम का जप करूँगा/करूँगी।",
                    style = MaterialTheme.typography.bodyMedium.copy(
                        color = colors.textPrimary,
                        fontWeight = FontWeight.Medium
                    ),
                    textAlign = TextAlign.Center
                )
                Spacer(modifier = Modifier.height(14.dp))

                FlowRow(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    presetGoals.forEach { goal ->
                        val selected = !uiState.isCustomGoalSelected && uiState.selectedGoal == goal
                        GoalChoiceChip(
                            label = numberFmt.format(goal),
                            selected = selected,
                            onClick = { onSelectPresetGoal(goal) }
                        )
                    }
                    GoalChoiceChip(
                        label = stringResource(id = R.string.jaap_custom),
                        selected = uiState.isCustomGoalSelected,
                        onClick = onSelectCustomMode
                    )
                }

                if (uiState.isCustomGoalSelected) {
                    Spacer(modifier = Modifier.height(12.dp))
                    OutlinedTextField(
                        value = uiState.customGoalInput,
                        onValueChange = onCustomGoalChange,
                        singleLine = true,
                        label = { Text(stringResource(id = R.string.jaap_custom)) },
                        placeholder = { Text("e.g. 2160") },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedBorderColor = colors.accentRose,
                            focusedLabelColor = colors.accentRose
                        ),
                        modifier = Modifier.fillMaxWidth()
                    )
                }
            }
        }

        Spacer(modifier = Modifier.height(14.dp))

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            SankalpPillarChip(
                icon = Icons.Rounded.CalendarMonth,
                label = "दैनिक साधना",
                modifier = Modifier.weight(1f)
            )
            SankalpPillarChip(
                icon = Icons.Rounded.AutoGraph,
                label = "प्रगति ट्रैक",
                modifier = Modifier.weight(1f)
            )
            SankalpPillarChip(
                icon = Icons.Rounded.LocalFireDepartment,
                label = "भक्ति निरंतरता",
                modifier = Modifier.weight(1f)
            )
        }
        Spacer(modifier = Modifier.height(12.dp))
    }
}

@Composable
private fun ProgressPreviewOnboardingPage() {
    val colors = RadheTheme.colors
    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 20.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Text(
            text = stringResource(id = R.string.onboarding_progress_title),
            style = MaterialTheme.typography.headlineMedium.copy(
                color = DevotionalPalette.SoftCream,
                fontWeight = FontWeight.Bold
            ),
            textAlign = TextAlign.Center
        )
        Spacer(modifier = Modifier.height(6.dp))
        Text(
            text = stringResource(id = R.string.onboarding_progress_desc),
            style = MaterialTheme.typography.bodyMedium.copy(
                color = DevotionalPalette.SoftCream.copy(alpha = 0.9f)
            ),
            textAlign = TextAlign.Center
        )
        Spacer(modifier = Modifier.height(12.dp))

        DigitalMalaCounter(
            currentBeadCount = 108,
            malaUnit = 108,
            justCompletedMala = true
        )

        Spacer(modifier = Modifier.height(12.dp))

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            SadhanaStatCard(
                label = stringResource(id = R.string.stat_streak_days),
                value = "12",
                iconVector = Icons.Rounded.LocalFireDepartment,
                modifier = Modifier.weight(1f)
            )
            SadhanaStatCard(
                label = stringResource(id = R.string.stat_completed_malas),
                value = "100",
                iconPainter = painterResource(id = R.drawable.ic_mala),
                modifier = Modifier.weight(1f)
            )
            SadhanaStatCard(
                label = stringResource(id = R.string.stat_total_jaap),
                value = "10,800",
                iconPainter = painterResource(id = R.drawable.ic_history),
                modifier = Modifier.weight(1f)
            )
        }

        Spacer(modifier = Modifier.height(12.dp))

        Surface(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(16.dp),
            color = colors.cardSurface,
            border = BorderStroke(1.dp, colors.cardBorder)
        ) {
            Row(
                modifier = Modifier.padding(12.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.Center
            ) {
                Icon(
                    imageVector = Icons.Rounded.NotificationsActive,
                    contentDescription = null,
                    tint = colors.accentRose,
                    modifier = Modifier.size(20.dp)
                )
                Spacer(modifier = Modifier.width(8.dp))
                Text(
                    text = "दैनिक रिमाइंडर • निरंतरता इतिहास • ऑफलाइन साधना",
                    style = MaterialTheme.typography.labelLarge.copy(
                        color = colors.textPrimary,
                        fontSize = 13.sp
                    )
                )
            }
        }
        Spacer(modifier = Modifier.height(12.dp))
    }
}

@Composable
private fun OnboardingMiniHighlight(
    label: String,
    painterRes: Int,
    modifier: Modifier = Modifier
) {
    val colors = RadheTheme.colors
    Surface(
        modifier = modifier,
        shape = RoundedCornerShape(16.dp),
        color = colors.cardSurface,
        border = BorderStroke(1.dp, colors.cardBorder),
        shadowElevation = 3.dp
    ) {
        Column(
            modifier = Modifier.padding(vertical = 12.dp, horizontal = 8.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Icon(
                painter = painterResource(id = painterRes),
                contentDescription = null,
                tint = colors.accentRose,
                modifier = Modifier.size(26.dp)
            )
            Spacer(modifier = Modifier.height(6.dp))
            Text(
                text = label,
                style = MaterialTheme.typography.labelMedium.copy(
                    color = colors.textPrimary,
                    fontWeight = FontWeight.SemiBold
                ),
                textAlign = TextAlign.Center,
                maxLines = 2
            )
        }
    }
}

@Composable
private fun GoalChoiceChip(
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

@Composable
private fun SankalpPillarChip(
    icon: ImageVector,
    label: String,
    modifier: Modifier = Modifier
) {
    val colors = RadheTheme.colors
    Surface(
        modifier = modifier,
        shape = RoundedCornerShape(14.dp),
        color = colors.cardSurface,
        border = BorderStroke(1.dp, colors.cardBorder)
    ) {
        Column(
            modifier = Modifier.padding(vertical = 10.dp, horizontal = 6.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Icon(
                imageVector = icon,
                contentDescription = null,
                tint = colors.accentRose,
                modifier = Modifier.size(20.dp)
            )
            Spacer(modifier = Modifier.height(4.dp))
            Text(
                text = label,
                style = MaterialTheme.typography.labelSmall.copy(
                    color = colors.textPrimary,
                    fontWeight = FontWeight.SemiBold
                ),
                textAlign = TextAlign.Center,
                maxLines = 1
            )
        }
    }
}
