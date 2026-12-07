package com.skysoftsolutions.localaiapp.feature.history.presentation

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.skysoftsolutions.localaiapp.core.common.DateUtils
import com.skysoftsolutions.localaiapp.core.database.entity.ChantSessionEntity
import com.skysoftsolutions.localaiapp.core.database.entity.DailyChantSummaryEntity
import com.skysoftsolutions.localaiapp.core.designsystem.component.DailyChartBar
import com.skysoftsolutions.localaiapp.feature.home.domain.model.HomeDashboardStats
import com.skysoftsolutions.localaiapp.feature.home.domain.repository.SadhanaRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import java.time.LocalDate
import java.time.YearMonth
import java.util.Locale
import javax.inject.Inject

enum class ProgressTab {
    ANALYTICS,
    HISTORY,
    CALENDAR
}

enum class HistoryRange {
    DAILY,
    WEEKLY,
    MONTHLY,
    SESSIONS
}

data class PeriodAggregate(
    val title: String,
    val subtitle: String,
    val totalChants: Long,
    val totalMalas: Int
)

data class ProgressUiState(
    val selectedTab: ProgressTab = ProgressTab.ANALYTICS,
    val historyRange: HistoryRange = HistoryRange.DAILY,
    val stats: HomeDashboardStats = HomeDashboardStats(),
    val todayChants: Long = 0L,
    val yesterdayChants: Long = 0L,
    val dailyAverage: Long = 0L,
    val sankalpCompletionRatePercent: Int = 0,
    val weeklyBars: List<DailyChartBar> = emptyList(),
    val monthlyBars: List<DailyChartBar> = emptyList(),
    val dailySummaries: List<DailyChantSummaryEntity> = emptyList(),
    val weeklyAggregates: List<PeriodAggregate> = emptyList(),
    val monthlyAggregates: List<PeriodAggregate> = emptyList(),
    val sessions: List<ChantSessionEntity> = emptyList(),
    val calendarMonth: YearMonth = YearMonth.now(),
    val selectedDateKey: String = DateUtils.todayKey(),
    val summaryByDate: Map<String, DailyChantSummaryEntity> = emptyMap()
)

@HiltViewModel
class ProgressViewModel @Inject constructor(
    sadhanaRepository: SadhanaRepository
) : ViewModel() {

    private val _filterState = MutableStateFlow(ProgressFilterState())

    val uiState: StateFlow<ProgressUiState> = combine(
        sadhanaRepository.observeHomeDashboardStats(),
        sadhanaRepository.observeAllDailySummaries(),
        sadhanaRepository.observeRecentSessions(limit = 150),
        _filterState
    ) { stats, summaries, sessions, filter ->
        val summaryMap = summaries.associateBy { it.dateKey }
        val today = LocalDate.now()
        val todayKey = DateUtils.toDateKey(today)
        val yesterdayKey = DateUtils.toDateKey(today.minusDays(1))

        val todayChants = summaryMap[todayKey]?.totalChants ?: 0L
        val yesterdayChants = summaryMap[yesterdayKey]?.totalChants ?: 0L

        val activeDays = summaries.filter { it.totalChants > 0L }
        val dailyAvg = if (activeDays.isNotEmpty()) {
            activeDays.sumOf { it.totalChants } / activeDays.size
        } else {
            0L
        }
        val completedGoalDays = summaries.count { it.goalCompleted }
        val completionRate = if (summaries.isNotEmpty()) {
            ((completedGoalDays * 100.0) / summaries.size).toInt().coerceIn(0, 100)
        } else {
            0
        }

        // Last 7 days bar chart
        val weeklyBars = (6 downTo 0).map { offset ->
            val date = today.minusDays(offset.toLong())
            val key = DateUtils.toDateKey(date)
            val s = summaryMap[key]
            DailyChartBar(
                label = DateUtils.formatShortDay(date, Locale.getDefault()),
                count = s?.totalChants ?: 0L,
                goal = s?.dailyGoal ?: stats.dailyGoal
            )
        }

        // Monthly chart: 4 recent 7-day blocks
        val monthlyBars = (3 downTo 0).map { weekOffset ->
            val end = today.minusDays(weekOffset * 7L)
            val start = end.minusDays(6L)
            var sum = 0L
            var goalSum = 0L
            var cursor = start
            while (!cursor.isAfter(end)) {
                val s = summaryMap[DateUtils.toDateKey(cursor)]
                sum += s?.totalChants ?: 0L
                goalSum += s?.dailyGoal ?: stats.dailyGoal
                cursor = cursor.plusDays(1)
            }
            DailyChartBar(
                label = "W${4 - weekOffset}",
                count = sum,
                goal = goalSum
            )
        }

        val weeklyAggs = summaries
            .groupBy { s ->
                val d = DateUtils.parseDateKey(s.dateKey) ?: today
                val weekStart = d.minusDays(((d.dayOfWeek.value - 1).toLong()))
                DateUtils.toDateKey(weekStart)
            }
            .entries
            .sortedByDescending { it.key }
            .map { (weekStartKey, list) ->
                PeriodAggregate(
                    title = "Week of ${DateUtils.formatDisplayDate(weekStartKey)}",
                    subtitle = "${list.size} active day(s)",
                    totalChants = list.sumOf { it.totalChants },
                    totalMalas = list.sumOf { it.completedMalas }
                )
            }

        val monthlyAggs = summaries
            .groupBy { s ->
                val d = DateUtils.parseDateKey(s.dateKey) ?: today
                YearMonth.from(d)
            }
            .entries
            .sortedByDescending { it.key }
            .map { (ym, list) ->
                PeriodAggregate(
                    title = "${ym.month.name.lowercase().replaceFirstChar { it.uppercase() }} ${ym.year}",
                    subtitle = "${list.size} active day(s)",
                    totalChants = list.sumOf { it.totalChants },
                    totalMalas = list.sumOf { it.completedMalas }
                )
            }

        ProgressUiState(
            selectedTab = filter.selectedTab,
            historyRange = filter.historyRange,
            stats = stats,
            todayChants = todayChants,
            yesterdayChants = yesterdayChants,
            dailyAverage = dailyAvg,
            sankalpCompletionRatePercent = completionRate,
            weeklyBars = weeklyBars,
            monthlyBars = monthlyBars,
            dailySummaries = summaries,
            weeklyAggregates = weeklyAggs,
            monthlyAggregates = monthlyAggs,
            sessions = sessions,
            calendarMonth = filter.calendarMonth,
            selectedDateKey = filter.selectedDateKey,
            summaryByDate = summaryMap
        )
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5_000),
        initialValue = ProgressUiState()
    )

    fun selectTab(tab: ProgressTab) {
        _filterState.update { it.copy(selectedTab = tab) }
    }

    fun selectHistoryRange(range: HistoryRange) {
        _filterState.update { it.copy(historyRange = range) }
    }

    fun shiftMonth(deltaMonths: Long) {
        _filterState.update { it.copy(calendarMonth = it.calendarMonth.plusMonths(deltaMonths)) }
    }

    fun selectCalendarDate(dateKey: String) {
        _filterState.update { it.copy(selectedDateKey = dateKey) }
    }
}

private data class ProgressFilterState(
    val selectedTab: ProgressTab = ProgressTab.ANALYTICS,
    val historyRange: HistoryRange = HistoryRange.DAILY,
    val calendarMonth: YearMonth = YearMonth.now(),
    val selectedDateKey: String = DateUtils.todayKey()
)
