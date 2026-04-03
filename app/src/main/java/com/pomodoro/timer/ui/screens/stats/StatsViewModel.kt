package com.pomodoro.timer.ui.screens.stats

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.pomodoro.timer.data.local.SessionEntity
import com.pomodoro.timer.data.model.Tag
import com.pomodoro.timer.data.repository.SessionRepository
import com.pomodoro.timer.data.repository.TagRepository
import kotlinx.coroutines.flow.*
import java.time.*
import java.time.format.DateTimeFormatter
import java.time.temporal.TemporalAdjusters

enum class Granularity { Day, Week, Month }

data class TagStat(
    val tag: Tag?,
    val seconds: Int,
    val percentage: Float
)

data class DayBar(
    val label: String,
    val isToday: Boolean,
    val isFuture: Boolean,
    val segments: List<Pair<Tag?, Int>>
)

data class TimelineSession(
    val session: SessionEntity,
    val tag: Tag?,
    val timeLabel: String,
    val durationLabel: String
)

private data class PeriodComputed(
    val granularity: Granularity = Granularity.Day,
    val bars: List<DayBar> = emptyList(),
    val maxBarSeconds: Int = 3600,
    val focusSeconds: Int = 0,
    val tagStats: List<TagStat> = emptyList(),
    val header: String = "",
    val canGoNext: Boolean = false
)

private data class DailyComputed(
    val completed: Int = 0,
    val abandoned: Int = 0,
    val tagStats: List<TagStat> = emptyList(),
    val dateLabel: String = "Today",
    val canGoNext: Boolean = false
)

data class StatsUiState(
    val todayCompleted: Int = 0,
    val todayAbandoned: Int = 0,
    val todayTagStats: List<TagStat> = emptyList(),
    val totalPomodoros: Int = 0,
    val totalFocusSeconds: Long = 0,
    val weekBars: List<DayBar> = emptyList(),
    val maxBarSeconds: Int = 3600,
    val todayFocusSeconds: Int = 0,
    val weekFocusSeconds: Int = 0,
    val dailyAvgSeconds: Int = 0,
    val selectedDate: LocalDate = LocalDate.now(),
    val selectedDateLabel: String = "",
    val selectedDateSessions: List<TimelineSession> = emptyList(),
    val weekDates: List<LocalDate> = emptyList(),
    // Period (bottom calendar section in SummaryScreen)
    val granularity: Granularity = Granularity.Day,
    val periodHeader: String = "",
    val periodFocusSeconds: Int = 0,
    val periodBars: List<DayBar> = emptyList(),
    val periodMaxBarSeconds: Int = 3600,
    val periodTagStats: List<TagStat> = emptyList(),
    val canGoNextPeriod: Boolean = false,
    // Daily stats screen
    val dailyCompleted: Int = 0,
    val dailyAbandoned: Int = 0,
    val dailyTagStats: List<TagStat> = emptyList(),
    val dailyDateLabel: String = "Today",
    val canGoNextDay: Boolean = false
)

class StatsViewModel(
    private val tagRepository: TagRepository,
    private val sessionRepository: SessionRepository
) : ViewModel() {

    private val today: LocalDate = LocalDate.now()
    private val currentWeekStart: LocalDate = today.with(TemporalAdjusters.previousOrSame(DayOfWeek.MONDAY))
    private val weekStartMs: Long = currentWeekStart.atStartOfDay(ZoneId.systemDefault()).toEpochSecond() * 1000

    private val _allTags = tagRepository.getAllTags()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    private val _weekSessions = sessionRepository.getSessionsFrom(weekStartMs)
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    private val _totalFocusSeconds = sessionRepository.getTotalFocusSeconds()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), 0L)

    private val _completedCount = sessionRepository.getCompletedCount()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), 0)

    private val _selectedDate = MutableStateFlow(today)
    private val _granularity = MutableStateFlow(Granularity.Day)
    private val _selectedWeekStart = MutableStateFlow(currentWeekStart)
    private val _selectedMonth = MutableStateFlow(YearMonth.now())
    private val _dailyDate = MutableStateFlow(today)

    // Sessions for the selected daily date
    private val _dailySessions = _dailyDate.flatMapLatest { date ->
        val startMs = date.atStartOfDay(ZoneId.systemDefault()).toEpochSecond() * 1000
        sessionRepository.getSessionsFrom(startMs)
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    // Sessions for the summary period (Week/Month navigation)
    private val _periodStartMs: StateFlow<Long> = combine(
        _granularity, _selectedWeekStart, _selectedMonth
    ) { g, ws, m ->
        when (g) {
            Granularity.Day -> weekStartMs
            Granularity.Week -> ws.atStartOfDay(ZoneId.systemDefault()).toEpochSecond() * 1000
            Granularity.Month -> m.atDay(1).atStartOfDay(ZoneId.systemDefault()).toEpochSecond() * 1000
        }
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), weekStartMs)

    private val _periodSessions = _periodStartMs.flatMapLatest { startMs ->
        sessionRepository.getSessionsFrom(startMs)
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    // Base state: top cards in SummaryScreen (always today)
    private val _baseFlow = combine(
        _allTags, _weekSessions, _totalFocusSeconds, _completedCount, _selectedDate
    ) { tags, weekSessions, totalFocusSeconds, totalPomodoros, selectedDate ->
        val tagMap = tags.associateBy { it.id }
        val todayStartMs = today.atStartOfDay(ZoneId.systemDefault()).toEpochSecond() * 1000

        val todaySessions = weekSessions.filter { it.startTime >= todayStartMs }
        val todayCompleted = todaySessions.count { it.completed }
        val todayAbandoned = todaySessions.count { !it.completed }

        val todayTagSecondsMap = mutableMapOf<Long?, Int>()
        todaySessions.filter { it.completed }.forEach { s ->
            todayTagSecondsMap[s.tagId] = (todayTagSecondsMap[s.tagId] ?: 0) + s.durationSeconds
        }
        val todayTotal = todayTagSecondsMap.values.sum().coerceAtLeast(1)
        val todayTagStats = todayTagSecondsMap.map { (tagId, secs) ->
            TagStat(tagMap[tagId], secs, secs.toFloat() / todayTotal)
        }.sortedByDescending { it.seconds }

        val weekDates = (0..6).map { currentWeekStart.plusDays(it.toLong()) }
        val dayLabels = listOf("M", "T", "W", "T", "F", "S", "S")

        val weekBars = weekDates.mapIndexed { i, date ->
            val dayStartMs = date.atStartOfDay(ZoneId.systemDefault()).toEpochSecond() * 1000
            val dayEndMs = dayStartMs + 86_400_000L
            val daySessions = weekSessions.filter {
                it.startTime in dayStartMs until dayEndMs && it.completed
            }
            val segMap = mutableMapOf<Long?, Int>()
            daySessions.forEach { s ->
                segMap[s.tagId] = (segMap[s.tagId] ?: 0) + s.durationSeconds
            }
            DayBar(
                label = dayLabels[i],
                isToday = date == today,
                isFuture = date > today,
                segments = segMap.map { (tagId, secs) -> Pair(tagMap[tagId], secs) }
            )
        }

        val maxBarSeconds = weekBars.maxOfOrNull { bar ->
            bar.segments.sumOf { it.second }
        }?.coerceAtLeast(1) ?: 3600

        val todayFocusSeconds = todaySessions.filter { it.completed }.sumOf { it.durationSeconds }
        val weekFocusSeconds = weekSessions.filter { it.completed }.sumOf { it.durationSeconds }
        val daysWithData = weekBars.count { it.segments.isNotEmpty() }.coerceAtLeast(1)
        val dailyAvgSeconds = weekFocusSeconds / daysWithData

        val selDayStartMs = selectedDate.atStartOfDay(ZoneId.systemDefault()).toEpochSecond() * 1000
        val selDayEndMs = selDayStartMs + 86_400_000L
        val selSessions = weekSessions
            .filter { it.startTime in selDayStartMs until selDayEndMs }
            .sortedBy { it.startTime }

        val timelineSessions = selSessions.map { session ->
            val ldt = Instant.ofEpochMilli(session.startTime)
                .atZone(ZoneId.systemDefault()).toLocalTime()
            val timeLabel = "%02d:%02d".format(ldt.hour, ldt.minute)
            val durLabel = if (session.durationSeconds >= 3600)
                "${session.durationSeconds / 3600}h"
            else
                "${session.durationSeconds / 60}m"
            TimelineSession(session, tagMap[session.tagId], timeLabel, durLabel)
        }

        val dateFormatter = DateTimeFormatter.ofPattern("MMM dd")
        val selectedDateLabel = if (selectedDate == today)
            "${selectedDate.format(dateFormatter)}, Today"
        else
            selectedDate.format(DateTimeFormatter.ofPattern("MMM dd, EEE"))

        StatsUiState(
            todayCompleted = todayCompleted,
            todayAbandoned = todayAbandoned,
            todayTagStats = todayTagStats,
            totalPomodoros = totalPomodoros,
            totalFocusSeconds = totalFocusSeconds,
            weekBars = weekBars,
            maxBarSeconds = maxBarSeconds,
            todayFocusSeconds = todayFocusSeconds,
            weekFocusSeconds = weekFocusSeconds,
            dailyAvgSeconds = dailyAvgSeconds,
            selectedDate = selectedDate,
            selectedDateLabel = selectedDateLabel,
            selectedDateSessions = timelineSessions,
            weekDates = weekDates
        )
    }

    // Period state: bottom calendar section in SummaryScreen
    private val _periodFlow = combine(
        _granularity, _selectedWeekStart, _selectedMonth, _periodSessions, _allTags
    ) { g, selWeekStart, selMonth, sessions, tags ->
        val tagMap = tags.associateBy { it.id }
        val dayLabels = listOf("M", "T", "W", "T", "F", "S", "S")

        when (g) {
            Granularity.Day -> PeriodComputed(granularity = g)

            Granularity.Week -> {
                val weekDates = (0..6).map { selWeekStart.plusDays(it.toLong()) }
                val weekEndMs = selWeekStart.plusWeeks(1).atStartOfDay(ZoneId.systemDefault()).toEpochSecond() * 1000

                val bars = weekDates.mapIndexed { i, date ->
                    val dayStartMs = date.atStartOfDay(ZoneId.systemDefault()).toEpochSecond() * 1000
                    val dayEndMs = dayStartMs + 86_400_000L
                    val daySessions = sessions.filter { it.startTime in dayStartMs until dayEndMs && it.completed }
                    val segMap = mutableMapOf<Long?, Int>()
                    daySessions.forEach { s -> segMap[s.tagId] = (segMap[s.tagId] ?: 0) + s.durationSeconds }
                    DayBar(
                        label = dayLabels[i],
                        isToday = date == today,
                        isFuture = date > today,
                        segments = segMap.map { (tagId, secs) -> Pair(tagMap[tagId], secs) }
                    )
                }

                val completedSessions = sessions.filter { it.startTime < weekEndMs && it.completed }
                val totalSecs = completedSessions.sumOf { it.durationSeconds }
                val tagSecondsMap = mutableMapOf<Long?, Int>()
                completedSessions.forEach { s -> tagSecondsMap[s.tagId] = (tagSecondsMap[s.tagId] ?: 0) + s.durationSeconds }
                val tagTotal = tagSecondsMap.values.sum().coerceAtLeast(1)
                val tagStats = tagSecondsMap.map { (tagId, secs) ->
                    TagStat(tagMap[tagId], secs, secs.toFloat() / tagTotal)
                }.sortedByDescending { it.seconds }

                val maxBarSecs = bars.maxOfOrNull { it.segments.sumOf { s -> s.second } }?.coerceAtLeast(1) ?: 3600
                val startFmt = DateTimeFormatter.ofPattern("MMM d")
                val header = "${selWeekStart.format(startFmt)} – ${selWeekStart.plusDays(6).format(startFmt)}"
                val canGoNext = selWeekStart.plusWeeks(1) <= today

                PeriodComputed(g, bars, maxBarSecs, totalSecs, tagStats, header, canGoNext)
            }

            Granularity.Month -> {
                val monthStart = selMonth.atDay(1)
                val monthEnd = selMonth.atEndOfMonth()
                val monthEndMs = monthEnd.plusDays(1).atStartOfDay(ZoneId.systemDefault()).toEpochSecond() * 1000

                val firstWeekStart = monthStart.with(TemporalAdjusters.previousOrSame(DayOfWeek.MONDAY))
                val weekStarts = mutableListOf<LocalDate>()
                var w = firstWeekStart
                while (w <= monthEnd) {
                    weekStarts.add(w)
                    w = w.plusWeeks(1)
                }

                val bars = weekStarts.mapIndexed { i, weekStart ->
                    val wStartMs = weekStart.atStartOfDay(ZoneId.systemDefault()).toEpochSecond() * 1000
                    val wEndMs = weekStart.plusWeeks(1).atStartOfDay(ZoneId.systemDefault()).toEpochSecond() * 1000
                    val wSessions = sessions.filter { it.startTime in wStartMs until wEndMs && it.completed }
                    val segMap = mutableMapOf<Long?, Int>()
                    wSessions.forEach { s -> segMap[s.tagId] = (segMap[s.tagId] ?: 0) + s.durationSeconds }
                    val isCurrentWeek = weekStart == currentWeekStart
                    val isFutureWeek = weekStart > currentWeekStart
                    DayBar(
                        label = "W${i + 1}",
                        isToday = isCurrentWeek,
                        isFuture = isFutureWeek,
                        segments = segMap.map { (tagId, secs) -> Pair(tagMap[tagId], secs) }
                    )
                }

                val completedSessions = sessions.filter { it.startTime < monthEndMs && it.completed }
                val totalSecs = completedSessions.sumOf { it.durationSeconds }
                val tagSecondsMap = mutableMapOf<Long?, Int>()
                completedSessions.forEach { s -> tagSecondsMap[s.tagId] = (tagSecondsMap[s.tagId] ?: 0) + s.durationSeconds }
                val tagTotal = tagSecondsMap.values.sum().coerceAtLeast(1)
                val tagStats = tagSecondsMap.map { (tagId, secs) ->
                    TagStat(tagMap[tagId], secs, secs.toFloat() / tagTotal)
                }.sortedByDescending { it.seconds }

                val maxBarSecs = bars.maxOfOrNull { it.segments.sumOf { s -> s.second } }?.coerceAtLeast(1) ?: 3600
                val header = selMonth.format(DateTimeFormatter.ofPattern("MMMM yyyy"))
                val canGoNext = selMonth < YearMonth.now()

                PeriodComputed(g, bars, maxBarSecs, totalSecs, tagStats, header, canGoNext)
            }
        }
    }

    // Daily stats screen state
    private val _dailyFlow = combine(_dailyDate, _dailySessions, _allTags) { date, sessions, tags ->
        val tagMap = tags.associateBy { it.id }
        val dayStartMs = date.atStartOfDay(ZoneId.systemDefault()).toEpochSecond() * 1000
        val dayEndMs = dayStartMs + 86_400_000L
        val daySessions = sessions.filter { it.startTime in dayStartMs until dayEndMs }

        val completed = daySessions.count { it.completed }
        val abandoned = daySessions.count { !it.completed }

        val tagSecondsMap = mutableMapOf<Long?, Int>()
        daySessions.filter { it.completed }.forEach { s ->
            tagSecondsMap[s.tagId] = (tagSecondsMap[s.tagId] ?: 0) + s.durationSeconds
        }
        val tagTotal = tagSecondsMap.values.sum().coerceAtLeast(1)
        val tagStats = tagSecondsMap.map { (tagId, secs) ->
            TagStat(tagMap[tagId], secs, secs.toFloat() / tagTotal)
        }.sortedByDescending { it.seconds }

        val dateLabel = when (date) {
            today -> "Today"
            today.minusDays(1) -> "Yesterday"
            else -> date.format(DateTimeFormatter.ofPattern("MMM d"))
        }

        DailyComputed(completed, abandoned, tagStats, dateLabel, canGoNext = date < today)
    }

    val uiState: StateFlow<StatsUiState> = combine(_baseFlow, _periodFlow, _dailyFlow) { base, period, daily ->
        base.copy(
            granularity = period.granularity,
            periodBars = period.bars,
            periodMaxBarSeconds = period.maxBarSeconds,
            periodFocusSeconds = period.focusSeconds,
            periodTagStats = period.tagStats,
            periodHeader = period.header,
            canGoNextPeriod = period.canGoNext,
            dailyCompleted = daily.completed,
            dailyAbandoned = daily.abandoned,
            dailyTagStats = daily.tagStats,
            dailyDateLabel = daily.dateLabel,
            canGoNextDay = daily.canGoNext
        )
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), StatsUiState())

    fun selectDate(date: LocalDate) {
        _selectedDate.value = date
    }

    fun setGranularity(g: Granularity) {
        _granularity.value = g
    }

    fun prevPeriod() {
        when (_granularity.value) {
            Granularity.Day -> {}
            Granularity.Week -> _selectedWeekStart.value = _selectedWeekStart.value.minusWeeks(1)
            Granularity.Month -> _selectedMonth.value = _selectedMonth.value.minusMonths(1)
        }
    }

    fun nextPeriod() {
        when (_granularity.value) {
            Granularity.Day -> {}
            Granularity.Week -> {
                val next = _selectedWeekStart.value.plusWeeks(1)
                if (!next.isAfter(today)) _selectedWeekStart.value = next
            }
            Granularity.Month -> {
                val next = _selectedMonth.value.plusMonths(1)
                if (!next.isAfter(YearMonth.now())) _selectedMonth.value = next
            }
        }
    }

    fun prevDay() {
        _dailyDate.value = _dailyDate.value.minusDays(1)
    }

    fun nextDay() {
        if (_dailyDate.value < today) {
            _dailyDate.value = _dailyDate.value.plusDays(1)
        }
    }

    fun formatSeconds(seconds: Int): String {
        val h = seconds / 3600
        val m = (seconds % 3600) / 60
        return when {
            h > 0 && m > 0 -> "${h}h ${m}m"
            h > 0 -> "${h}h"
            else -> "${m}m"
        }
    }

    class Factory(
        private val tagRepository: TagRepository,
        private val sessionRepository: SessionRepository
    ) : ViewModelProvider.Factory {
        @Suppress("UNCHECKED_CAST")
        override fun <T : ViewModel> create(modelClass: Class<T>): T =
            StatsViewModel(tagRepository, sessionRepository) as T
    }
}
