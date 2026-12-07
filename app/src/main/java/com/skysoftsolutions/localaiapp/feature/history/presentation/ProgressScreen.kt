package com.skysoftsolutions.localaiapp.feature.history.presentation

import androidx.compose.foundation.BorderStroke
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
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.KeyboardArrowLeft
import androidx.compose.material.icons.automirrored.rounded.KeyboardArrowRight
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.LocalFireDepartment
import androidx.compose.material.icons.rounded.Timeline
import androidx.compose.material.icons.rounded.WorkspacePremium
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.skysoftsolutions.localaiapp.R
import com.skysoftsolutions.localaiapp.core.common.DateUtils
import com.skysoftsolutions.localaiapp.core.designsystem.DevotionalPalette
import com.skysoftsolutions.localaiapp.core.designsystem.RadheTheme
import com.skysoftsolutions.localaiapp.core.designsystem.component.DailyProgressChart
import com.skysoftsolutions.localaiapp.core.designsystem.component.DevotionalTopBar
import com.skysoftsolutions.localaiapp.core.designsystem.component.EmptyState
import com.skysoftsolutions.localaiapp.core.designsystem.component.SadhanaStatCard
import java.text.NumberFormat
import java.time.Instant
import java.time.LocalDate
import java.time.ZoneId
import java.time.format.DateTimeFormatter
import java.util.Locale

@Composable
fun ProgressRoute(
    initialTab: ProgressTab = ProgressTab.ANALYTICS,
    contentPadding: PaddingValues,
    onBackClick: () -> Unit,
    viewModel: ProgressViewModel = hiltViewModel()
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    LaunchedEffect(initialTab) {
        viewModel.selectTab(initialTab)
    }

    ProgressScreen(
        uiState = uiState,
        contentPadding = contentPadding,
        onBackClick = onBackClick,
        onSelectTab = viewModel::selectTab,
        onSelectHistoryRange = viewModel::selectHistoryRange,
        onShiftMonth = viewModel::shiftMonth,
        onSelectCalendarDate = viewModel::selectCalendarDate
    )
}

@Composable
fun ProgressScreen(
    uiState: ProgressUiState,
    contentPadding: PaddingValues,
    onBackClick: () -> Unit,
    onSelectTab: (ProgressTab) -> Unit,
    onSelectHistoryRange: (HistoryRange) -> Unit,
    onShiftMonth: (Long) -> Unit,
    onSelectCalendarDate: (String) -> Unit
) {
    val colors = RadheTheme.colors

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(bottom = contentPadding.calculateBottomPadding() + 18.dp)
    ) {
        DevotionalTopBar(
            title = stringResource(id = R.string.nav_progress),
            subtitle = stringResource(id = R.string.shortcut_history),
            onBackClick = onBackClick,
            rightIcon = null
        )

        // Top Segmented Tabs
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 6.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            listOf(
                ProgressTab.ANALYTICS to "विश्लेषण / Analytics",
                ProgressTab.HISTORY to "इतिहास / History",
                ProgressTab.CALENDAR to "कैलेंडर / Calendar"
            ).forEach { (tab, label) ->
                val selected = uiState.selectedTab == tab
                Surface(
                    modifier = Modifier
                        .weight(1f)
                        .height(48.dp)
                        .clip(RoundedCornerShape(16.dp))
                        .clickable { onSelectTab(tab) },
                    shape = RoundedCornerShape(16.dp),
                    color = if (selected) DevotionalPalette.PrimaryRose else colors.cardSurface,
                    border = BorderStroke(
                        1.dp,
                        if (selected) DevotionalPalette.DivineGold else colors.cardBorder
                    )
                ) {
                    Box(contentAlignment = Alignment.Center, modifier = Modifier.padding(horizontal = 4.dp)) {
                        Text(
                            text = label,
                            style = MaterialTheme.typography.labelMedium.copy(
                                color = if (selected) Color.White else colors.textPrimary,
                                fontWeight = FontWeight.Bold
                            ),
                            maxLines = 1,
                            textAlign = TextAlign.Center
                        )
                    }
                }
            }
        }

        Spacer(modifier = Modifier.height(10.dp))

        when (uiState.selectedTab) {
            ProgressTab.ANALYTICS -> AnalyticsTabContent(uiState = uiState)
            ProgressTab.HISTORY -> HistoryTabContent(
                uiState = uiState,
                onSelectRange = onSelectHistoryRange
            )
            ProgressTab.CALENDAR -> CalendarTabContent(
                uiState = uiState,
                onShiftMonth = onShiftMonth,
                onSelectDate = onSelectCalendarDate
            )
        }
    }
}

@Composable
private fun AnalyticsTabContent(uiState: ProgressUiState) {
    val colors = RadheTheme.colors
    val numberFmt = NumberFormat.getIntegerInstance(Locale.getDefault())
    val stats = uiState.stats

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            SadhanaStatCard(
                label = stringResource(id = R.string.stat_total_jaap),
                value = numberFmt.format(stats.lifetimeChants),
                iconVector = Icons.Rounded.AutoAwesome,
                modifier = Modifier.weight(1f)
            )
            SadhanaStatCard(
                label = "कुल माला / Malas",
                value = numberFmt.format(stats.lifetimeMalas),
                iconPainter = painterResource(id = R.drawable.ic_mala),
                modifier = Modifier.weight(1f)
            )
        }

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            SadhanaStatCard(
                label = "वर्तमान स्ट्रीक / Current",
                value = "${stats.currentStreak}d",
                iconVector = Icons.Rounded.LocalFireDepartment,
                modifier = Modifier.weight(1f)
            )
            SadhanaStatCard(
                label = "सर्वश्रेष्ठ स्ट्रीक / Longest",
                value = "${stats.longestStreak}d",
                iconVector = Icons.Rounded.WorkspacePremium,
                modifier = Modifier.weight(1f)
            )
        }

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            SadhanaStatCard(
                label = "दैनिक औसत / Daily Avg",
                value = numberFmt.format(uiState.dailyAverage),
                iconVector = Icons.Rounded.Timeline,
                modifier = Modifier.weight(1f)
            )
            SadhanaStatCard(
                label = "संकल्प दर / Goal %",
                value = "${uiState.sankalpCompletionRatePercent}%",
                iconPainter = painterResource(id = R.drawable.ic_sankalp),
                modifier = Modifier.weight(1f)
            )
        }

        Surface(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(20.dp),
            color = colors.cardSurface,
            border = BorderStroke(1.dp, colors.cardBorder),
            shadowElevation = 4.dp
        ) {
            Column(modifier = Modifier.padding(16.dp)) {
                Text(
                    text = "साप्ताहिक प्रगति / Last 7 Days",
                    style = MaterialTheme.typography.titleMedium.copy(
                        color = colors.textPrimary,
                        fontWeight = FontWeight.Bold
                    )
                )
                Spacer(modifier = Modifier.height(10.dp))
                DailyProgressChart(bars = uiState.weeklyBars)
            }
        }

        Surface(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(20.dp),
            color = colors.cardSurface,
            border = BorderStroke(1.dp, colors.cardBorder),
            shadowElevation = 4.dp
        ) {
            Column(modifier = Modifier.padding(16.dp)) {
                Text(
                    text = "मासिक प्रगति / 4-Week Trend",
                    style = MaterialTheme.typography.titleMedium.copy(
                        color = colors.textPrimary,
                        fontWeight = FontWeight.Bold
                    )
                )
                Spacer(modifier = Modifier.height(10.dp))
                DailyProgressChart(bars = uiState.monthlyBars)
            }
        }
    }
}

@Composable
private fun HistoryTabContent(
    uiState: ProgressUiState,
    onSelectRange: (HistoryRange) -> Unit
) {
    val colors = RadheTheme.colors
    val numberFmt = NumberFormat.getIntegerInstance(Locale.getDefault())
    val timeFormatter = DateTimeFormatter.ofPattern("hh:mm a", Locale.getDefault())

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        // Today vs Yesterday
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            SadhanaStatCard(
                label = "आज / Today",
                value = numberFmt.format(uiState.todayChants),
                iconPainter = painterResource(id = R.drawable.ic_calendar),
                modifier = Modifier.weight(1f)
            )
            SadhanaStatCard(
                label = "कल / Yesterday",
                value = numberFmt.format(uiState.yesterdayChants),
                iconPainter = painterResource(id = R.drawable.ic_history),
                modifier = Modifier.weight(1f)
            )
        }

        // Range pills
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .horizontalScroll(rememberScrollState()),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            listOf(
                HistoryRange.DAILY to "दैनिक / Daily",
                HistoryRange.WEEKLY to "साप्ताहिक / Weekly",
                HistoryRange.MONTHLY to "मासिक / Monthly",
                HistoryRange.SESSIONS to "सत्र / Sessions"
            ).forEach { (range, label) ->
                val selected = uiState.historyRange == range
                Surface(
                    modifier = Modifier
                        .height(48.dp)
                        .clip(RoundedCornerShape(24.dp))
                        .clickable { onSelectRange(range) },
                    shape = RoundedCornerShape(24.dp),
                    color = if (selected) DevotionalPalette.PrimaryRose else colors.cardSurface,
                    border = BorderStroke(1.dp, if (selected) DevotionalPalette.DivineGold else colors.cardBorder)
                ) {
                    Box(modifier = Modifier.padding(horizontal = 16.dp), contentAlignment = Alignment.Center) {
                        Text(
                            text = label,
                            style = MaterialTheme.typography.labelLarge.copy(
                                color = if (selected) Color.White else colors.textPrimary,
                                fontWeight = FontWeight.SemiBold
                            )
                        )
                    }
                }
            }
        }

        when (uiState.historyRange) {
            HistoryRange.DAILY -> {
                if (uiState.dailySummaries.isEmpty()) {
                    EmptyState(
                        title = "कोई जप रिकॉर्ड नहीं",
                        message = "आपका दैनिक नाम जप रिकॉर्ड यहाँ दिखाई देगा।"
                    )
                } else {
                    uiState.dailySummaries.forEach { day ->
                        HistoryRowCard(
                            title = DateUtils.formatDisplayDate(day.dateKey),
                            subtitle = "${day.completedMalas} Mala • Goal: ${numberFmt.format(day.dailyGoal)}",
                            value = numberFmt.format(day.totalChants)
                        )
                    }
                }
            }

            HistoryRange.WEEKLY -> {
                if (uiState.weeklyAggregates.isEmpty()) {
                    EmptyState(
                        title = "कोई साप्ताहिक रिकॉर्ड नहीं",
                        message = "सप्ताह के जप रिकॉर्ड यहाँ दिखाई देंगे।"
                    )
                } else {
                    uiState.weeklyAggregates.forEach { item ->
                        HistoryRowCard(
                            title = item.title,
                            subtitle = "${item.subtitle} • ${item.totalMalas} Mala",
                            value = numberFmt.format(item.totalChants)
                        )
                    }
                }
            }

            HistoryRange.MONTHLY -> {
                if (uiState.monthlyAggregates.isEmpty()) {
                    EmptyState(
                        title = "कोई मासिक रिकॉर्ड नहीं",
                        message = "मासिक जप रिकॉर्ड यहाँ दिखाई देंगे।"
                    )
                } else {
                    uiState.monthlyAggregates.forEach { item ->
                        HistoryRowCard(
                            title = item.title,
                            subtitle = "${item.subtitle} • ${item.totalMalas} Mala",
                            value = numberFmt.format(item.totalChants)
                        )
                    }
                }
            }

            HistoryRange.SESSIONS -> {
                if (uiState.sessions.isEmpty()) {
                    EmptyState(
                        title = "कोई सत्र रिकॉर्ड नहीं",
                        message = "प्रत्येक नाम जप सत्र का विवरण यहाँ सुरक्षित रहेगा।"
                    )
                } else {
                    uiState.sessions.forEach { session ->
                        val startTime = Instant.ofEpochMilli(session.startedAtMillis)
                            .atZone(ZoneId.systemDefault())
                            .toLocalTime()
                            .format(timeFormatter)
                        HistoryRowCard(
                            title = "${DateUtils.formatDisplayDate(session.dateKey)} • $startTime",
                            subtitle = "${session.malasCompleted} Mala • Target: ${if (session.sessionTarget == 0) "∞" else session.sessionTarget}",
                            value = numberFmt.format(session.chantCount)
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun CalendarTabContent(
    uiState: ProgressUiState,
    onShiftMonth: (Long) -> Unit,
    onSelectDate: (String) -> Unit
) {
    val colors = RadheTheme.colors
    val numberFmt = NumberFormat.getIntegerInstance(Locale.getDefault())
    val month = uiState.calendarMonth
    val firstDay = month.atDay(1)
    val leadingBlanks = (firstDay.dayOfWeek.value - 1) // Monday = 0
    val daysInMonth = month.lengthOfMonth()

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Surface(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(22.dp),
            color = colors.cardSurface,
            border = BorderStroke(1.dp, colors.cardBorder),
            shadowElevation = 4.dp
        ) {
            Column(modifier = Modifier.padding(14.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    IconButton(onClick = { onShiftMonth(-1) }) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Rounded.KeyboardArrowLeft,
                            contentDescription = "Previous month",
                            tint = colors.textPrimary
                        )
                    }
                    Text(
                        text = "${month.month.name.lowercase().replaceFirstChar { it.uppercase() }} ${month.year}",
                        style = MaterialTheme.typography.titleMedium.copy(
                            color = colors.textPrimary,
                            fontWeight = FontWeight.Bold
                        )
                    )
                    IconButton(onClick = { onShiftMonth(1) }) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Rounded.KeyboardArrowRight,
                            contentDescription = "Next month",
                            tint = colors.textPrimary
                        )
                    }
                }

                Spacer(modifier = Modifier.height(6.dp))

                Row(modifier = Modifier.fillMaxWidth()) {
                    listOf("M", "T", "W", "T", "F", "S", "S").forEach { d ->
                        Text(
                            text = d,
                            style = MaterialTheme.typography.labelSmall.copy(
                                color = colors.textSecondary,
                                fontWeight = FontWeight.Bold
                            ),
                            textAlign = TextAlign.Center,
                            modifier = Modifier.weight(1f)
                        )
                    }
                }

                Spacer(modifier = Modifier.height(6.dp))

                val totalCells = leadingBlanks + daysInMonth
                val rows = (totalCells + 6) / 7
                for (r in 0 until rows) {
                    Row(modifier = Modifier.fillMaxWidth()) {
                        for (c in 0 until 7) {
                            val cellIndex = r * 7 + c
                            val dayNum = cellIndex - leadingBlanks + 1
                            if (dayNum in 1..daysInMonth) {
                                val date = month.atDay(dayNum)
                                val key = DateUtils.toDateKey(date)
                                val summary = uiState.summaryByDate[key]
                                val hasChants = (summary?.totalChants ?: 0L) > 0L
                                val goalDone = summary?.goalCompleted == true
                                val isSelected = uiState.selectedDateKey == key

                                Box(
                                    modifier = Modifier
                                        .weight(1f)
                                        .aspectRatio(1f)
                                        .padding(2.dp)
                                        .clip(CircleShape)
                                        .background(
                                            when {
                                                isSelected -> DevotionalPalette.PrimaryRose
                                                goalDone -> DevotionalPalette.DivineGold.copy(alpha = 0.35f)
                                                hasChants -> colors.lotusPink.copy(alpha = 0.4f)
                                                else -> Color.Transparent
                                            }
                                        )
                                        .then(
                                            if (date == LocalDate.now() && !isSelected) {
                                                Modifier.border(1.5.dp, colors.accentRose, CircleShape)
                                            } else {
                                                Modifier
                                            }
                                        )
                                        .clickable { onSelectDate(key) },
                                    contentAlignment = Alignment.Center
                                ) {
                                    Text(
                                        text = dayNum.toString(),
                                        style = MaterialTheme.typography.labelMedium.copy(
                                            color = if (isSelected) Color.White else colors.textPrimary,
                                            fontWeight = if (hasChants || isSelected) FontWeight.Bold else FontWeight.Normal
                                        )
                                    )
                                }
                            } else {
                                Spacer(modifier = Modifier.weight(1f))
                            }
                        }
                    }
                }
            }
        }

        val selectedSummary = uiState.summaryByDate[uiState.selectedDateKey]
        Surface(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(18.dp),
            color = colors.cardSurface,
            border = BorderStroke(1.dp, colors.cardBorder)
        ) {
            Column(modifier = Modifier.padding(16.dp)) {
                Text(
                    text = DateUtils.formatDisplayDate(uiState.selectedDateKey),
                    style = MaterialTheme.typography.titleMedium.copy(
                        color = colors.textPrimary,
                        fontWeight = FontWeight.Bold
                    )
                )
                Spacer(modifier = Modifier.height(6.dp))
                if (selectedSummary == null) {
                    Text(
                        text = "इस तिथि के लिए कोई नाम जप रिकॉर्ड नहीं है।",
                        style = MaterialTheme.typography.bodyMedium.copy(color = colors.textSecondary)
                    )
                } else {
                    Text(
                        text = "कुल जप: ${numberFmt.format(selectedSummary.totalChants)} • पूर्ण माला: ${selectedSummary.completedMalas} • लक्ष्य: ${numberFmt.format(selectedSummary.dailyGoal)}",
                        style = MaterialTheme.typography.bodyMedium.copy(color = colors.textPrimary)
                    )
                }
            }
        }
    }
}

@Composable
private fun HistoryRowCard(
    title: String,
    subtitle: String,
    value: String
) {
    val colors = RadheTheme.colors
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
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = title,
                    style = MaterialTheme.typography.titleSmall.copy(
                        color = colors.textPrimary,
                        fontWeight = FontWeight.SemiBold
                    )
                )
                Text(
                    text = subtitle,
                    style = MaterialTheme.typography.bodySmall.copy(color = colors.textSecondary)
                )
            }
            Text(
                text = value,
                style = MaterialTheme.typography.titleMedium.copy(
                    color = colors.accentRose,
                    fontWeight = FontWeight.Bold
                )
            )
        }
    }
}
