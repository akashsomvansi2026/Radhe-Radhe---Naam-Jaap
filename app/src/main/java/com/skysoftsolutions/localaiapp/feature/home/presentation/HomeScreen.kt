package com.skysoftsolutions.localaiapp.feature.home.presentation

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.LocalFireDepartment
import androidx.compose.material.icons.rounded.Notifications
import androidx.compose.material.icons.rounded.Spa
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.skysoftsolutions.localaiapp.R
import com.skysoftsolutions.localaiapp.core.designsystem.RadheTheme
import com.skysoftsolutions.localaiapp.core.designsystem.component.DevotionalFeatureCard
import com.skysoftsolutions.localaiapp.core.designsystem.component.DevotionalTopBar
import com.skysoftsolutions.localaiapp.core.designsystem.component.GoldenGradientButton
import com.skysoftsolutions.localaiapp.core.designsystem.component.MaharajHeroCard
import com.skysoftsolutions.localaiapp.core.designsystem.component.SadhanaStatCard
import com.skysoftsolutions.localaiapp.core.designsystem.component.SankalpProgressCard
import com.skysoftsolutions.localaiapp.core.navigation.NavRoutes
import java.text.NumberFormat
import java.util.Locale

@Composable
fun HomeRoute(
    contentPadding: PaddingValues,
    onOpenDrawer: () -> Unit,
    onNavigate: (String) -> Unit,
    viewModel: HomeViewModel = hiltViewModel()
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    HomeScreen(
        uiState = uiState,
        contentPadding = contentPadding,
        onOpenDrawer = onOpenDrawer,
        onNavigate = onNavigate
    )
}

@Composable
fun HomeScreen(
    uiState: HomeUiState,
    contentPadding: PaddingValues,
    onOpenDrawer: () -> Unit,
    onNavigate: (String) -> Unit
) {
    val colors = RadheTheme.colors
    val numberFmt = NumberFormat.getIntegerInstance(Locale.getDefault())
    val isHindi = uiState.languageCode == "hi"
    val quoteText = if (isHindi) uiState.dailyMessage.hindi else uiState.dailyMessage.english
    val quoteSubtitle = if (isHindi) uiState.dailyMessage.subtitleHindi else uiState.dailyMessage.subtitleEnglish

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(bottom = contentPadding.calculateBottomPadding() + 16.dp)
    ) {
        DevotionalTopBar(
            title = stringResource(id = R.string.app_title_hindi),
            subtitle = stringResource(id = R.string.app_subtitle_hindi),
            onMenuClick = onOpenDrawer,
            rightIcon = Icons.Rounded.Notifications,
            rightIconDescription = stringResource(id = R.string.shortcut_reminder),
            showNotificationBadge = uiState.stats.hasEnabledReminders,
            onRightClick = { onNavigate(NavRoutes.REMINDERS) }
        )

        Spacer(modifier = Modifier.height(6.dp))

        MaharajHeroCard(
            message = quoteText,
            subtitle = quoteSubtitle,
            portraitRes = R.drawable.maharaj_dashboard,
            portraitOnRight = true
        )

        Spacer(modifier = Modifier.height(14.dp))

        // Statistics row 1 (Today's Jaap, Completed Malas, Streak Days) + Total Naam Jaap
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                SadhanaStatCard(
                    label = stringResource(id = R.string.stat_today_jaap),
                    value = numberFmt.format(uiState.stats.todayChants),
                    iconPainter = painterResource(id = R.drawable.ic_calendar),
                    iconTint = colors.accentRose,
                    modifier = Modifier.weight(1f)
                )
                SadhanaStatCard(
                    label = stringResource(id = R.string.stat_completed_malas),
                    value = numberFmt.format(uiState.stats.todayMalas),
                    iconPainter = painterResource(id = R.drawable.ic_mala),
                    iconTint = colors.accentRose,
                    modifier = Modifier.weight(1f)
                )
                SadhanaStatCard(
                    label = stringResource(id = R.string.stat_streak_days),
                    value = numberFmt.format(uiState.stats.currentStreak),
                    iconVector = Icons.Rounded.LocalFireDepartment,
                    iconTint = colors.accentMagenta,
                    modifier = Modifier.weight(1f)
                )
            }

            SadhanaStatCard(
                label = stringResource(id = R.string.stat_total_jaap),
                value = numberFmt.format(uiState.stats.lifetimeChants),
                iconVector = Icons.Rounded.AutoAwesome,
                iconTint = colors.accentRose,
                modifier = Modifier.fillMaxWidth()
            )
        }

        Spacer(modifier = Modifier.height(12.dp))

        SankalpProgressCard(
            todayCount = uiState.stats.todayChants,
            dailyGoal = uiState.stats.dailyGoal,
            onEditGoalClick = { onNavigate(NavRoutes.SANKALP) },
            onClick = { onNavigate(NavRoutes.SANKALP) },
            modifier = Modifier.padding(horizontal = 16.dp)
        )

        Spacer(modifier = Modifier.height(14.dp))

        GoldenGradientButton(
            text = stringResource(id = R.string.start_naam_jaap),
            leadingPainter = painterResource(id = R.drawable.ic_mala),
            onClick = { onNavigate(NavRoutes.JAAP) },
            modifier = Modifier.padding(horizontal = 16.dp)
        )

        Spacer(modifier = Modifier.height(16.dp))

        // 8 Feature Shortcuts in 4x2 grid
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                DevotionalFeatureCard(
                    title = stringResource(id = R.string.shortcut_jap_mala),
                    iconPainter = painterResource(id = R.drawable.ic_mala),
                    onClick = { onNavigate(NavRoutes.JAAP) },
                    modifier = Modifier.weight(1f)
                )
                DevotionalFeatureCard(
                    title = stringResource(id = R.string.shortcut_sankalp),
                    iconPainter = painterResource(id = R.drawable.ic_sankalp),
                    onClick = { onNavigate(NavRoutes.SANKALP) },
                    modifier = Modifier.weight(1f)
                )
                DevotionalFeatureCard(
                    title = stringResource(id = R.string.shortcut_history),
                    iconPainter = painterResource(id = R.drawable.ic_history),
                    onClick = { onNavigate(NavRoutes.HISTORY) },
                    modifier = Modifier.weight(1f)
                )
                DevotionalFeatureCard(
                    title = stringResource(id = R.string.shortcut_radha_naam),
                    iconVector = Icons.Rounded.Spa,
                    onClick = { onNavigate(NavRoutes.RADHA_NAAM) },
                    modifier = Modifier.weight(1f)
                )
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                DevotionalFeatureCard(
                    title = stringResource(id = R.string.shortcut_reminder),
                    iconPainter = painterResource(id = R.drawable.ic_reminder),
                    onClick = { onNavigate(NavRoutes.REMINDERS) },
                    modifier = Modifier.weight(1f)
                )
                DevotionalFeatureCard(
                    title = stringResource(id = R.string.shortcut_bhajan),
                    iconPainter = painterResource(id = R.drawable.ic_bhajan),
                    onClick = { onNavigate(NavRoutes.BHAJAN) },
                    modifier = Modifier.weight(1f)
                )
                DevotionalFeatureCard(
                    title = stringResource(id = R.string.shortcut_pravachan),
                    iconPainter = painterResource(id = R.drawable.ic_pravachan),
                    onClick = { onNavigate(NavRoutes.PRAVACHAN) },
                    modifier = Modifier.weight(1f)
                )
                DevotionalFeatureCard(
                    title = stringResource(id = R.string.shortcut_settings),
                    iconPainter = painterResource(id = R.drawable.ic_settings),
                    onClick = { onNavigate(NavRoutes.MY_SADHANA) },
                    modifier = Modifier.weight(1f)
                )
            }
        }
    }
}
