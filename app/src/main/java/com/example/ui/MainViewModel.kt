package com.example.ui

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.example.data.local.ActivityCalendarEntity
import com.example.data.local.DayCompletionEntity
import com.example.data.preferences.AppearancePreferences
import com.example.data.preferences.ThemeMode
import com.example.data.preferences.ThemePreferencesRepository
import com.example.data.repository.CalendarWithCompletions
import com.example.data.repository.HabitCalendarRepository
import com.example.util.DateHelper
import com.example.util.YearMonthKey
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

enum class CalendarViewMode {
    COMBINED,
    INDIVIDUAL,
}

enum class ProgressRange(val days: Int) {
    DAYS_7(7),
    DAYS_14(14),
    DAYS_30(30),
}

data class CalendarItemUi(
    val entity: ActivityCalendarEntity,
    val completedDays: Set<Long>,
    val currentWeekCount: Int,
    val weeklyGoalMet: Boolean,
    val currentStreakDays: Int,
    val bestStreakDays: Int,
    val todayCompleted: Boolean,
)

data class DayBarData(
    val epochDay: Long,
    val completedCalendars: List<ActivityCalendarEntity>,
    val weeklyGoalsMetInWeek: Int,
)

data class HeatmapCellData(
    val epochDay: Long,
    val completedCalendars: List<ActivityCalendarEntity>,
    val weeklyGoalsMetInWeek: Int,
)

data class ProgressSummary(
    val todayCompletedCount: Int,
    val totalCalendars: Int,
    val todayRatio: Float,
    val weeklyGoalsMetCount: Int,
    val weeklyGoalsRatio: Float,
    val monthConsistencyRatio: Float,
    val bestOverallStreakDays: Int,
    val totalCompletedMarks: Int,
    val dailyBars: List<DayBarData>,
    val heatmapWeeks: List<List<HeatmapCellData>>, // 12 weeks x 7 days
)

data class MainUiState(
    val isLoading: Boolean = true,
    val calendars: List<CalendarItemUi> = emptyList(),
    val calendarsByDay: Map<Long, List<ActivityCalendarEntity>> = emptyMap(),
    val weeklyGoalsMetByWeekStart: Map<Long, List<ActivityCalendarEntity>> = emptyMap(),
    val selectedMonth: YearMonthKey = DateHelper.currentYearMonth(),
    val viewMode: CalendarViewMode = CalendarViewMode.COMBINED,
    val selectedRange: ProgressRange = ProgressRange.DAYS_14,
    val selectedFilterCalendarId: Long? = null,
    val todayEpochDay: Long = DateHelper.todayEpochDay(),
    val progress: ProgressSummary = ProgressSummary(
        todayCompletedCount = 0,
        totalCalendars = 0,
        todayRatio = 0f,
        weeklyGoalsMetCount = 0,
        weeklyGoalsRatio = 0f,
        monthConsistencyRatio = 0f,
        bestOverallStreakDays = 0,
        totalCompletedMarks = 0,
        dailyBars = emptyList(),
        heatmapWeeks = emptyList(),
    ),
    val appearance: AppearancePreferences = AppearancePreferences(),
)

private data class DeletedSnapshot(
    val calendar: ActivityCalendarEntity,
    val completions: List<DayCompletionEntity>,
)

class MainViewModel(
    private val repository: HabitCalendarRepository,
    private val themePreferences: ThemePreferencesRepository,
) : ViewModel() {

    private val selectedMonthFlow = MutableStateFlow(DateHelper.currentYearMonth())
    private val viewModeFlow = MutableStateFlow(CalendarViewMode.COMBINED)
    private val selectedRangeFlow = MutableStateFlow(ProgressRange.DAYS_14)
    private val selectedFilterCalendarIdFlow = MutableStateFlow<Long?>(null)
    private var lastDeletedSnapshot: DeletedSnapshot? = null

    private data class UiControlState(
        val selectedMonth: YearMonthKey,
        val viewMode: CalendarViewMode,
        val selectedRange: ProgressRange,
        val selectedFilterCalendarId: Long?,
    )

    private val controlsFlow = combine(
        selectedMonthFlow,
        viewModeFlow,
        selectedRangeFlow,
        selectedFilterCalendarIdFlow,
    ) { month, mode, range, filterId ->
        UiControlState(month, mode, range, filterId)
    }

    val uiState: StateFlow<MainUiState> = combine(
        repository.calendarsWithCompletionsFlow,
        controlsFlow,
        themePreferences.preferencesFlow,
    ) { items, controls, appearance ->
        buildUiState(items, controls, appearance)
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5_000),
        initialValue = MainUiState(),
    )

    private fun buildUiState(
        items: List<CalendarWithCompletions>,
        controls: UiControlState,
        appearance: AppearancePreferences,
    ): MainUiState {
        val today = DateHelper.todayEpochDay()
        val currentWeekStart = DateHelper.startOfWeekEpochDay(today)
        val currentWeekSet = DateHelper.weekEpochDays(today).toSet()

        val calendarUiList = items.map { item ->
            val weekDoneCount = item.completedDays.count { it in currentWeekSet }
            val (currStreak, bestStreak) = computeStreaks(item.completedDays, today)
            CalendarItemUi(
                entity = item.calendar,
                completedDays = item.completedDays,
                currentWeekCount = weekDoneCount,
                weeklyGoalMet = weekDoneCount >= item.calendar.weeklyGoalDays,
                currentStreakDays = currStreak,
                bestStreakDays = bestStreak,
                todayCompleted = today in item.completedDays,
            )
        }

        val calendarsByDay = HashMap<Long, MutableList<ActivityCalendarEntity>>()
        val weeklyGoalsMetByWeekStart = HashMap<Long, MutableList<ActivityCalendarEntity>>()

        items.forEach { item ->
            val cal = item.calendar
            val countsByWeek = HashMap<Long, Int>()
            item.completedDays.forEach { day ->
                calendarsByDay.getOrPut(day) { mutableListOf() }.add(cal)
                val weekStart = DateHelper.startOfWeekEpochDay(day)
                countsByWeek[weekStart] = (countsByWeek[weekStart] ?: 0) + 1
            }
            countsByWeek.forEach { (weekStart, count) ->
                if (count >= cal.weeklyGoalDays) {
                    weeklyGoalsMetByWeekStart.getOrPut(weekStart) { mutableListOf() }.add(cal)
                }
            }
        }

        val activeFilterId = controls.selectedFilterCalendarId?.takeIf { id ->
            items.any { it.calendar.id == id }
        }
        val filteredItems = if (activeFilterId == null) {
            items
        } else {
            items.filter { it.calendar.id == activeFilterId }
        }

        val filteredByDay = HashMap<Long, MutableList<ActivityCalendarEntity>>()
        val filteredWeeklyMetCount = HashMap<Long, Int>()
        filteredItems.forEach { item ->
            val countsByWeek = HashMap<Long, Int>()
            item.completedDays.forEach { day ->
                filteredByDay.getOrPut(day) { mutableListOf() }.add(item.calendar)
                val ws = DateHelper.startOfWeekEpochDay(day)
                countsByWeek[ws] = (countsByWeek[ws] ?: 0) + 1
            }
            countsByWeek.forEach { (ws, count) ->
                if (count >= item.calendar.weeklyGoalDays) {
                    filteredWeeklyMetCount[ws] = (filteredWeeklyMetCount[ws] ?: 0) + 1
                }
            }
        }

        // Daily bar data
        val rangeDays = controls.selectedRange.days
        val dailyBars = (rangeDays - 1 downTo 0).map { offset ->
            val day = today - offset
            val weekStart = DateHelper.startOfWeekEpochDay(day)
            DayBarData(
                epochDay = day,
                completedCalendars = filteredByDay[day].orEmpty(),
                weeklyGoalsMetInWeek = filteredWeeklyMetCount[weekStart] ?: 0,
            )
        }

        // 12-week heatmap ending on current week's Sunday
        val oldestWeekStart = currentWeekStart - (11L * 7L)
        val heatmapWeeks = (0L..11L).map { weekOffset ->
            val weekStart = oldestWeekStart + (weekOffset * 7L)
            val weekGoalCount = filteredWeeklyMetCount[weekStart] ?: 0
            (0L..6L).map { dayOffset ->
                val day = weekStart + dayOffset
                HeatmapCellData(
                    epochDay = day,
                    completedCalendars = filteredByDay[day].orEmpty(),
                    weeklyGoalsMetInWeek = weekGoalCount,
                )
            }
        }

        // Rings & KPIs
        val totalCals = calendarUiList.size
        val todayDone = calendarUiList.count { it.todayCompleted }
        val todayRatio = if (totalCals > 0) todayDone.toFloat() / totalCals else 0f
        val weeklyMetCount = calendarUiList.count { it.weeklyGoalMet }
        val weeklyRatio = if (totalCals > 0) weeklyMetCount.toFloat() / totalCals else 0f

        val currentYm = DateHelper.currentYearMonth()
        val firstOfMonth = DateHelper.firstDayOfMonthEpochDay(currentYm)
        val elapsedDaysInMonth = (today - firstOfMonth + 1L).coerceAtLeast(1L).toInt()
        val activeDaysThisMonth = (firstOfMonth..today).count { day ->
            calendarsByDay[day]?.isNotEmpty() == true
        }
        val monthConsistencyRatio = if (totalCals > 0) {
            activeDaysThisMonth.toFloat() / elapsedDaysInMonth
        } else {
            0f
        }

        val bestStreak = calendarUiList.maxOfOrNull { it.bestStreakDays } ?: 0
        val totalMarks = items.sumOf { it.completedDays.size }

        return MainUiState(
            isLoading = false,
            calendars = calendarUiList,
            calendarsByDay = calendarsByDay,
            weeklyGoalsMetByWeekStart = weeklyGoalsMetByWeekStart,
            selectedMonth = controls.selectedMonth,
            viewMode = controls.viewMode,
            selectedRange = controls.selectedRange,
            selectedFilterCalendarId = activeFilterId,
            todayEpochDay = today,
            progress = ProgressSummary(
                todayCompletedCount = todayDone,
                totalCalendars = totalCals,
                todayRatio = todayRatio,
                weeklyGoalsMetCount = weeklyMetCount,
                weeklyGoalsRatio = weeklyRatio,
                monthConsistencyRatio = monthConsistencyRatio,
                bestOverallStreakDays = bestStreak,
                totalCompletedMarks = totalMarks,
                dailyBars = dailyBars,
                heatmapWeeks = heatmapWeeks,
            ),
            appearance = appearance,
        )
    }

    private fun computeStreaks(days: Set<Long>, today: Long): Pair<Int, Int> {
        if (days.isEmpty()) return 0 to 0
        val sorted = days.sorted()
        var best = 1
        var run = 1
        for (i in 1 until sorted.size) {
            if (sorted[i] == sorted[i - 1] + 1L) {
                run++
                if (run > best) best = run
            } else {
                run = 1
            }
        }
        var current = 0
        var cursor = if (today in days) today else today - 1L
        while (cursor in days) {
            current++
            cursor--
        }
        return current to best
    }

    fun setViewMode(mode: CalendarViewMode) {
        viewModeFlow.value = mode
    }

    fun changeMonth(delta: Int) {
        selectedMonthFlow.value = selectedMonthFlow.value.plusMonths(delta)
    }

    fun resetToCurrentMonth() {
        selectedMonthFlow.value = DateHelper.currentYearMonth()
    }

    fun setProgressRange(range: ProgressRange) {
        selectedRangeFlow.value = range
    }

    fun setFilterCalendar(calendarId: Long?) {
        selectedFilterCalendarIdFlow.value = calendarId
    }

    fun toggleCompletion(calendarId: Long, epochDay: Long) {
        viewModelScope.launch {
            repository.toggleDayCompletion(calendarId, epochDay)
        }
    }

    fun createCalendar(
        name: String,
        iconKey: String,
        colorIndex: Int,
        weeklyGoalDays: Int,
        showInWidget: Boolean,
    ) {
        if (name.isBlank()) return
        viewModelScope.launch {
            repository.createCalendar(
                name = name,
                iconKey = iconKey,
                colorIndex = colorIndex,
                weeklyGoalDays = weeklyGoalDays,
                showInWidget = showInWidget,
            )
        }
    }

    fun updateCalendar(calendar: ActivityCalendarEntity) {
        if (calendar.name.isBlank()) return
        viewModelScope.launch {
            repository.updateCalendar(calendar)
        }
    }

    fun toggleWidgetVisibility(calendar: ActivityCalendarEntity, show: Boolean) {
        viewModelScope.launch {
            repository.toggleWidgetVisibility(calendar, show)
        }
    }

    fun deleteCalendar(calendarId: Long, onDeleted: () -> Unit = {}) {
        viewModelScope.launch {
            val snap = repository.deleteCalendarWithUndoSnapshot(calendarId)
            if (snap != null) {
                lastDeletedSnapshot = DeletedSnapshot(snap.first, snap.second)
                onDeleted()
            }
        }
    }

    fun undoDeleteCalendar() {
        val snap = lastDeletedSnapshot ?: return
        lastDeletedSnapshot = null
        viewModelScope.launch {
            repository.restoreCalendar(snap.calendar, snap.completions)
        }
    }

    fun seedSampleData() {
        viewModelScope.launch {
            repository.seedSampleActivities()
        }
    }

    fun clearAllData() {
        viewModelScope.launch {
            repository.clearAllData()
        }
    }

    fun setThemeMode(mode: ThemeMode) {
        viewModelScope.launch {
            themePreferences.setThemeMode(mode)
        }
    }

    fun setDynamicColor(enabled: Boolean) {
        viewModelScope.launch {
            themePreferences.setDynamicColor(enabled)
        }
    }

    class Factory(
        private val repository: HabitCalendarRepository,
        private val themePreferences: ThemePreferencesRepository,
    ) : ViewModelProvider.Factory {
        @Suppress("UNCHECKED_CAST")
        override fun <T : ViewModel> create(modelClass: Class<T>): T {
            return MainViewModel(repository, themePreferences) as T
        }
    }
}
