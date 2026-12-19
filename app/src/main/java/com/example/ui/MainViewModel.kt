package com.example.ui

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.example.data.local.ActivityCalendarEntity
import com.example.data.local.CycleReminderScheduleType
import com.example.data.local.CycleTaskEntity
import com.example.data.local.DayCompletionEntity
import com.example.data.local.HabitMode
import com.example.data.preferences.AppLanguage
import com.example.data.preferences.AppLauncherIcon
import com.example.data.preferences.AppearancePreferences
import com.example.data.preferences.BackgroundPattern
import com.example.data.preferences.CardSkin
import com.example.data.preferences.ColorStyle
import com.example.data.preferences.ThemeMode
import com.example.data.preferences.ThemePreferencesRepository
import com.example.data.preferences.WeekStartDay
import com.example.data.repository.CalendarWithCompletions
import com.example.data.repository.CycleRepository
import com.example.data.repository.HabitCalendarRepository
import com.example.util.DateHelper
import com.example.util.YearMonthKey
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

enum class HoyViewMode {
    HEATMAP,
    WEEKLY,
    MONTHLY,
}

enum class ProgressRange(val days: Int) {
    DAYS_7(7),
    DAYS_14(14),
    DAYS_30(30),
}

enum class CycleUrgency {
    OVERDUE,
    DUE_TODAY,
    SOON,
    ON_TRACK,
}

data class CycleItemUi(
    val entity: CycleTaskEntity,
    val dueEpochDay: Long,
    val daysRemaining: Int,
    val remainingRatio: Float,
    val urgency: CycleUrgency,
    val statusText: String,
    val intervalLabel: String,
)

data class CalendarItemUi(
    val entity: ActivityCalendarEntity,
    val completedCounts: Map<Long, Int>,
    val completedDays: Set<Long>,
    val todayCount: Int,
    val todayCompleted: Boolean,
    val currentWeekCount: Int,
    val weeklyGoalMet: Boolean,
    val currentStreakDays: Int,
    val bestStreakDays: Int,
) {
    fun countOn(epochDay: Long): Int = completedCounts[epochDay] ?: 0

    fun isCompletedOn(epochDay: Long): Boolean = epochDay in completedDays

    fun ratioOn(epochDay: Long): Float {
        val c = countOn(epochDay)
        if (c <= 0) return 0f
        return if (entity.isCounterMode) {
            (c.toFloat() / entity.dailyGoalCount.coerceAtLeast(1)).coerceIn(0.2f, 1f)
        } else {
            1f
        }
    }
}

data class DayBarData(
    val epochDay: Long,
    val completedCalendars: List<ActivityCalendarEntity>,
    val weeklyGoalsMetInWeek: Int,
)

data class HeatmapCellData(
    val epochDay: Long,
    val completedCalendars: List<ActivityCalendarEntity>,
    val totalRatioSum: Float,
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
    val heatmapWeeks: List<List<HeatmapCellData>>,
)

data class YearRewindSummary(
    val year: Int,
    val totalCompletions: Int,
    val activeDaysCount: Int,
    val topHabitName: String?,
    val topHabitEmoji: String?,
    val topHabitIconKey: String?,
    val topHabitColorIndex: Int,
    val topHabitCount: Int,
    val bestStreakDays: Int,
    val bestMonthName: String?,
    val bestMonthCount: Int,
    val weeklyGoalsMetTotal: Int,
    val bestWeekdayName: String? = null,
    val bestWeekdayCount: Int = 0,
    val consistencyPercent: Int = 0,
    val miniGridIntensities: List<Float> = emptyList(),
)

data class MainUiState(
    val isLoading: Boolean = true,
    val isDemoMode: Boolean = false,
    val calendars: List<CalendarItemUi> = emptyList(),
    val archivedCalendars: List<ActivityCalendarEntity> = emptyList(),
    val cycles: List<CycleItemUi> = emptyList(),
    val archivedCycles: List<CycleTaskEntity> = emptyList(),
    val dailyNotes: Map<Long, String> = emptyMap(),
    val calendarsByDay: Map<Long, List<ActivityCalendarEntity>> = emptyMap(),
    val weeklyGoalsMetByWeekStart: Map<Long, List<ActivityCalendarEntity>> = emptyMap(),
    val selectedMonth: YearMonthKey = DateHelper.currentYearMonth(),
    val selectedWeekOffset: Int = 0,
    val selectedWeekStartEpochDay: Long = DateHelper.startOfWeekEpochDay(DateHelper.todayEpochDay(), false),
    val hoyViewMode: HoyViewMode = HoyViewMode.HEATMAP,
    val selectedRange: ProgressRange = ProgressRange.DAYS_14,
    val selectedFilterCalendarId: Long? = null,
    val availableYears: List<Int> = listOf(DateHelper.currentYearMonth().year - 1, DateHelper.currentYearMonth().year),
    val selectedProgressYear: Int = DateHelper.currentYearMonth().year,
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
    val rewindSummary: YearRewindSummary = YearRewindSummary(
        year = DateHelper.currentYearMonth().year,
        totalCompletions = 0,
        activeDaysCount = 0,
        topHabitName = null,
        topHabitEmoji = null,
        topHabitIconKey = null,
        topHabitColorIndex = 0,
        topHabitCount = 0,
        bestStreakDays = 0,
        bestMonthName = null,
        bestMonthCount = 0,
        weeklyGoalsMetTotal = 0,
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
    private val cycleRepository: CycleRepository? = null,
    private val onScheduleCycleAlarm: (CycleTaskEntity) -> Unit = {},
    private val onCancelCycleAlarm: (Long) -> Unit = {},
    private val onClearAllCycleAlarms: (List<Long>) -> Unit = {},
    private val onWeeklySummaryToggle: (Boolean) -> Unit = {},
    private val onWidgetPrefsChanged: suspend () -> Unit = {},
) : ViewModel() {

    private val selectedMonthFlow = MutableStateFlow(DateHelper.currentYearMonth())
    private val selectedWeekOffsetFlow = MutableStateFlow(0)
    private val hoyViewModeFlow = MutableStateFlow(HoyViewMode.HEATMAP)
    private val selectedRangeFlow = MutableStateFlow(ProgressRange.DAYS_14)
    private val selectedFilterCalendarIdFlow = MutableStateFlow<Long?>(null)
    private val selectedProgressYearFlow = MutableStateFlow(DateHelper.currentYearMonth().year)
    private val isDemoModeFlow = MutableStateFlow(false)
    private val demoDataFlow = MutableStateFlow<List<CalendarWithCompletions>>(emptyList())
    private val demoCyclesFlow = MutableStateFlow<List<CycleTaskEntity>>(emptyList())
    private val demoNotesFlow = MutableStateFlow<Map<Long, String>>(emptyMap())
    private var lastDeletedSnapshot: DeletedSnapshot? = null
    private var lastDeletedCycle: CycleTaskEntity? = null
    private var lastCompletedCycleSnapshot: CycleTaskEntity? = null
    private val cycleUndoSnapshots = HashMap<Long, CycleTaskEntity>()

    private data class UiControlState(
        val selectedMonth: YearMonthKey,
        val selectedWeekOffset: Int,
        val hoyViewMode: HoyViewMode,
        val selectedRange: ProgressRange,
        val selectedFilterCalendarId: Long?,
        val selectedProgressYear: Int,
        val isDemoMode: Boolean,
    )

    private val controlsFlow = combine(
        combine(selectedMonthFlow, selectedWeekOffsetFlow, hoyViewModeFlow, selectedRangeFlow) { m, w, mode, range ->
            listOf(m, w, mode, range)
        },
        combine(selectedFilterCalendarIdFlow, selectedProgressYearFlow, isDemoModeFlow) { filterId, year, demo ->
            Triple(filterId, year, demo)
        },
    ) { firstGroup, (filterId, year, demo) ->
        UiControlState(
            selectedMonth = firstGroup[0] as YearMonthKey,
            selectedWeekOffset = firstGroup[1] as Int,
            hoyViewMode = firstGroup[2] as HoyViewMode,
            selectedRange = firstGroup[3] as ProgressRange,
            selectedFilterCalendarId = filterId,
            selectedProgressYear = year,
            isDemoMode = demo,
        )
    }

    private val realCyclesFlow: Flow<List<CycleTaskEntity>> =
        cycleRepository?.cyclesFlow ?: flowOf(emptyList())

    private val dataBundleFlow = combine(
        combine(repository.calendarsWithCompletionsFlow, demoDataFlow) { realItems, demoItems ->
            realItems to demoItems
        },
        combine(realCyclesFlow, demoCyclesFlow) { realCycles, demoCycles ->
            realCycles to demoCycles
        },
        combine(repository.dailyNotesFlow, demoNotesFlow) { realNotes, demoNotes ->
            realNotes to demoNotes
        },
    ) { (realItems, demoItems), (realCycles, demoCycles), (realNotes, demoNotes) ->
        DataBundle(realItems, demoItems, realCycles, demoCycles, realNotes, demoNotes)
    }

    private data class DataBundle(
        val realItems: List<CalendarWithCompletions>,
        val demoItems: List<CalendarWithCompletions>,
        val realCycles: List<CycleTaskEntity>,
        val demoCycles: List<CycleTaskEntity>,
        val realNotes: Map<Long, String>,
        val demoNotes: Map<Long, String>,
    )

    val uiState: StateFlow<MainUiState> = combine(
        dataBundleFlow,
        controlsFlow,
        themePreferences.preferencesFlow,
    ) { bundle, controls, appearance ->
        val activeItems = if (controls.isDemoMode) bundle.demoItems else bundle.realItems
        val activeCycles = if (controls.isDemoMode) bundle.demoCycles else bundle.realCycles
        val activeNotes = if (controls.isDemoMode) bundle.demoNotes else bundle.realNotes
        buildUiState(activeItems, activeCycles, activeNotes, controls, appearance)
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5_000),
        initialValue = MainUiState(),
    )

    private fun buildUiState(
        items: List<CalendarWithCompletions>,
        cycles: List<CycleTaskEntity>,
        dailyNotes: Map<Long, String>,
        controls: UiControlState,
        appearance: AppearancePreferences,
    ): MainUiState {
        val today = DateHelper.todayEpochDay()
        val startsOnSunday = appearance.weekStartDay == WeekStartDay.SUNDAY
        val currentWeekStart = DateHelper.startOfWeekEpochDay(today, startsOnSunday)
        val currentWeekSet = DateHelper.weekEpochDays(today, startsOnSunday).toSet()

        val activeItemModels = items.filter { !it.calendar.isArchived }
        val archivedCalendarEntities = items.filter { it.calendar.isArchived }.map { it.calendar }

        val calendarUiList = activeItemModels.map { item ->
            val completedDays = item.completedCounts.entries
                .filter { (_, c) -> if (item.calendar.isCounterMode) c >= item.calendar.dailyGoalCount else c > 0 }
                .mapTo(HashSet()) { it.key }
            val weekDoneCount = completedDays.count { it in currentWeekSet }
            val (currStreak, bestStreak) = computeStreaks(completedDays, today)
            val todayCount = item.countOn(today)
            CalendarItemUi(
                entity = item.calendar,
                completedCounts = item.completedCounts,
                completedDays = completedDays,
                todayCount = todayCount,
                todayCompleted = today in completedDays,
                currentWeekCount = weekDoneCount,
                weeklyGoalMet = weekDoneCount >= item.calendar.weeklyGoalDays,
                currentStreakDays = currStreak,
                bestStreakDays = bestStreak,
            )
        }

        val activeCycleEntities = cycles.filter { !it.isArchived }
        val archivedCycleEntities = cycles.filter { it.isArchived }

        val cycleUiList = activeCycleEntities
            .map { buildCycleUi(it, today) }
            .sortedWith(compareBy<CycleItemUi> { it.entity.sortOrder }.thenBy { it.daysRemaining }.thenBy { it.entity.id })

        val calendarsByDay = HashMap<Long, MutableList<ActivityCalendarEntity>>()
        val weeklyGoalsMetByWeekStart = HashMap<Long, MutableList<ActivityCalendarEntity>>()

        calendarUiList.forEach { calUi ->
            val cal = calUi.entity
            val countsByWeek = HashMap<Long, Int>()
            calUi.completedDays.forEach { day ->
                calendarsByDay.getOrPut(day) { mutableListOf() }.add(cal)
                val weekStart = DateHelper.startOfWeekEpochDay(day, startsOnSunday)
                countsByWeek[weekStart] = (countsByWeek[weekStart] ?: 0) + 1
            }
            countsByWeek.forEach { (weekStart, count) ->
                if (count >= cal.weeklyGoalDays) {
                    weeklyGoalsMetByWeekStart.getOrPut(weekStart) { mutableListOf() }.add(cal)
                }
            }
        }

        val activeFilterId = controls.selectedFilterCalendarId?.takeIf { id ->
            activeItemModels.any { it.calendar.id == id }
        }
        val filteredItems = if (activeFilterId == null) {
            activeItemModels
        } else {
            activeItemModels.filter { it.calendar.id == activeFilterId }
        }

        val filteredByDay = HashMap<Long, MutableList<ActivityCalendarEntity>>()
        val filteredRatioSumByDay = HashMap<Long, Float>()
        val filteredWeeklyMetCount = HashMap<Long, Int>()
        filteredItems.forEach { item ->
            val countsByWeek = HashMap<Long, Int>()
            item.completedCounts.forEach { (day, _) ->
                val ratio = item.ratioOn(day)
                if (ratio > 0f) {
                    filteredRatioSumByDay[day] = (filteredRatioSumByDay[day] ?: 0f) + ratio
                }
                if (item.isCompletedOn(day)) {
                    filteredByDay.getOrPut(day) { mutableListOf() }.add(item.calendar)
                    val ws = DateHelper.startOfWeekEpochDay(day, startsOnSunday)
                    countsByWeek[ws] = (countsByWeek[ws] ?: 0) + 1
                }
            }
            countsByWeek.forEach { (ws, count) ->
                if (count >= item.calendar.weeklyGoalDays) {
                    filteredWeeklyMetCount[ws] = (filteredWeeklyMetCount[ws] ?: 0) + 1
                }
            }
        }

        val rangeDays = controls.selectedRange.days
        val dailyBars = (rangeDays - 1 downTo 0).map { offset ->
            val day = today - offset
            val weekStart = DateHelper.startOfWeekEpochDay(day, startsOnSunday)
            DayBarData(
                epochDay = day,
                completedCalendars = filteredByDay[day].orEmpty(),
                weeklyGoalsMetInWeek = filteredWeeklyMetCount[weekStart] ?: 0,
            )
        }

        // Available years (allow free backward/forward stepping across any year)
        val currentYear = DateHelper.yearOf(today)
        val selectedYear = controls.selectedProgressYear.coerceIn(2000, currentYear + 5)
        val yearCandidates = HashSet<Int>().apply {
            add(currentYear)
            add(currentYear - 1)
            add(selectedYear)
            activeItemModels.forEach { item ->
                add(DateHelper.yearOf(item.calendar.createdAtEpochDay))
                item.completedCounts.keys.forEach { day -> add(DateHelper.yearOf(day)) }
            }
            dailyNotes.keys.forEach { day -> add(DateHelper.yearOf(day)) }
        }
        val availableYears = yearCandidates.sorted()

        // Full calendar year grid for selectedProgressYear
        val yearJan1 = DateHelper.toEpochDay(selectedYear, 1, 1)
        val yearDec31 = DateHelper.toEpochDay(selectedYear, 12, 31)
        val firstYearWeekStart = DateHelper.startOfWeekEpochDay(yearJan1, startsOnSunday)
        val lastYearWeekStart = DateHelper.startOfWeekEpochDay(yearDec31, startsOnSunday)
        val totalYearWeeks = (((lastYearWeekStart - firstYearWeekStart) / 7L).toInt() + 1).coerceIn(52, 54)
        val heatmapWeeks = (0L until totalYearWeeks.toLong()).map { weekOffset ->
            val weekStart = firstYearWeekStart + (weekOffset * 7L)
            val weekGoalCount = filteredWeeklyMetCount[weekStart] ?: 0
            (0L..6L).map { dayOffset ->
                val day = weekStart + dayOffset
                val inSelectedYear = day in yearJan1..yearDec31
                HeatmapCellData(
                    epochDay = day,
                    completedCalendars = if (inSelectedYear) filteredByDay[day].orEmpty() else emptyList(),
                    totalRatioSum = if (inSelectedYear) filteredRatioSumByDay[day] ?: 0f else 0f,
                    weeklyGoalsMetInWeek = if (inSelectedYear) weekGoalCount else 0,
                )
            }
        }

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
        val totalMarks = calendarUiList.sumOf { it.completedDays.size }

        // Year Rewind Summary for selectedYear
        val rewindSummary = buildYearRewind(
            year = selectedYear,
            calendars = calendarUiList,
            startsOnSunday = startsOnSunday,
        )

        return MainUiState(
            isLoading = false,
            isDemoMode = controls.isDemoMode,
            calendars = calendarUiList,
            archivedCalendars = archivedCalendarEntities,
            cycles = cycleUiList,
            archivedCycles = archivedCycleEntities,
            dailyNotes = dailyNotes,
            calendarsByDay = calendarsByDay,
            weeklyGoalsMetByWeekStart = weeklyGoalsMetByWeekStart,
            selectedMonth = controls.selectedMonth,
            selectedWeekOffset = controls.selectedWeekOffset,
            selectedWeekStartEpochDay = currentWeekStart + (controls.selectedWeekOffset * 7L),
            hoyViewMode = controls.hoyViewMode,
            selectedRange = controls.selectedRange,
            selectedFilterCalendarId = activeFilterId,
            availableYears = availableYears,
            selectedProgressYear = selectedYear,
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
            rewindSummary = rewindSummary,
            appearance = appearance,
        )
    }

    private fun buildYearRewind(
        year: Int,
        calendars: List<CalendarItemUi>,
        startsOnSunday: Boolean,
    ): YearRewindSummary {
        val jan1 = DateHelper.toEpochDay(year, 1, 1)
        val dec31 = DateHelper.toEpochDay(year, 12, 31)
        val today = DateHelper.todayEpochDay()
        val currentYear = DateHelper.yearOf(today)
        val elapsedDaysInYear = when {
            year < currentYear -> (dec31 - jan1 + 1L).toInt().coerceAtLeast(1)
            year == currentYear -> (today - jan1 + 1L).toInt().coerceIn(1, 366)
            else -> 365
        }
        var totalCompletions = 0
        val activeDays = HashSet<Long>()
        val monthCounts = IntArray(13)
        val weekdayCounts = IntArray(8) // 1=Mon .. 7=Sun
        val weekCounts = IntArray(52)
        var topCal: CalendarItemUi? = null
        var topCount = 0
        var bestYearStreak = 0
        var weeklyGoalsMetTotal = 0

        calendars.forEach { cal ->
            val yearDays = cal.completedDays.filter { it in jan1..dec31 }
            val c = yearDays.size
            totalCompletions += c
            activeDays.addAll(yearDays)
            if (c > topCount) {
                topCount = c
                topCal = cal
            }
            yearDays.forEach { day ->
                val m = DateHelper.monthOfYear(day)
                monthCounts[m] = monthCounts[m] + 1
                val iso = DateHelper.isoDayOfWeek(day)
                weekdayCounts[iso] = weekdayCounts[iso] + 1
                val bucket = ((day - jan1).toInt() / 7).coerceIn(0, 51)
                weekCounts[bucket] = weekCounts[bucket] + 1
            }
            val (_, bestInYear) = computeStreaks(yearDays.toSet(), dec31)
            if (bestInYear > bestYearStreak) {
                bestYearStreak = bestInYear
            }
            val byWeek = yearDays.groupingBy { DateHelper.startOfWeekEpochDay(it, startsOnSunday) }.eachCount()
            weeklyGoalsMetTotal += byWeek.values.count { it >= cal.entity.weeklyGoalDays }
        }

        var bestMonthIdx = 0
        var bestMonthCount = 0
        for (m in 1..12) {
            if (monthCounts[m] > bestMonthCount) {
                bestMonthCount = monthCounts[m]
                bestMonthIdx = m
            }
        }

        var bestWeekdayIdx = 0
        var bestWeekdayCount = 0
        for (d in 1..7) {
            if (weekdayCounts[d] > bestWeekdayCount) {
                bestWeekdayCount = weekdayCounts[d]
                bestWeekdayIdx = d
            }
        }

        val maxWeekCount = weekCounts.maxOrNull()?.coerceAtLeast(1) ?: 1
        val miniGridIntensities = weekCounts.map { count ->
            if (count <= 0) 0f else (count.toFloat() / maxWeekCount.toFloat()).coerceIn(0.25f, 1f)
        }
        val consistencyPercent = if (calendars.isNotEmpty() && activeDays.isNotEmpty()) {
            ((activeDays.size.toFloat() / elapsedDaysInYear.toFloat()) * 100f).toInt().coerceIn(0, 100)
        } else {
            0
        }

        return YearRewindSummary(
            year = year,
            totalCompletions = totalCompletions,
            activeDaysCount = activeDays.size,
            topHabitName = topCal?.entity?.name,
            topHabitEmoji = topCal?.entity?.emoji,
            topHabitIconKey = topCal?.entity?.iconKey,
            topHabitColorIndex = topCal?.entity?.colorIndex ?: 0,
            topHabitCount = topCount,
            bestStreakDays = bestYearStreak,
            bestMonthName = if (bestMonthIdx in 1..12 && bestMonthCount > 0) DateHelper.monthName(bestMonthIdx) else null,
            bestMonthCount = bestMonthCount,
            weeklyGoalsMetTotal = weeklyGoalsMetTotal,
            bestWeekdayName = if (bestWeekdayIdx in 1..7 && bestWeekdayCount > 0) DateHelper.fullWeekdayName(bestWeekdayIdx) else null,
            bestWeekdayCount = bestWeekdayCount,
            consistencyPercent = consistencyPercent,
            miniGridIntensities = miniGridIntensities,
        )
    }

    private fun buildCycleUi(entity: CycleTaskEntity, today: Long): CycleItemUi {
        val interval = entity.intervalDays.coerceAtLeast(1)
        val dueDay = entity.lastCompletedEpochDay + interval
        val daysRemaining = (dueDay - today).toInt()
        val warningThreshold = (interval / 4).coerceIn(1, 5)
        val urgency = when {
            daysRemaining < 0 -> CycleUrgency.OVERDUE
            daysRemaining == 0 -> CycleUrgency.DUE_TODAY
            daysRemaining <= warningThreshold -> CycleUrgency.SOON
            else -> CycleUrgency.ON_TRACK
        }
        val remainingRatio = when {
            daysRemaining <= 0 -> 1f
            else -> (daysRemaining.toFloat() / interval.toFloat()).coerceIn(0.08f, 1f)
        }
        val statusText = when {
            daysRemaining < -1 -> "${-daysRemaining} días de retraso"
            daysRemaining == -1 -> "1 día de retraso"
            daysRemaining == 0 -> "Vence hoy"
            daysRemaining == 1 -> "Vence mañana"
            else -> "Vence en $daysRemaining días"
        }
        val intervalLabel = when {
            interval == 1 -> "Cada día"
            interval % 30 == 0 && interval >= 30 -> {
                val months = interval / 30
                if (months == 1) "Cada mes" else "Cada $months meses"
            }
            interval % 7 == 0 && interval >= 7 -> {
                val weeks = interval / 7
                if (weeks == 1) "Cada semana" else "Cada $weeks semanas"
            }
            else -> "Cada $interval días"
        }
        return CycleItemUi(
            entity = entity,
            dueEpochDay = dueDay,
            daysRemaining = daysRemaining,
            remainingRatio = remainingRatio,
            urgency = urgency,
            statusText = statusText,
            intervalLabel = intervalLabel,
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

    fun setHoyViewMode(mode: HoyViewMode) {
        hoyViewModeFlow.value = mode
    }

    fun changeMonth(delta: Int) {
        selectedMonthFlow.value = selectedMonthFlow.value.plusMonths(delta)
    }

    fun resetToCurrentMonth() {
        selectedMonthFlow.value = DateHelper.currentYearMonth()
    }

    fun changeWeek(delta: Int) {
        selectedWeekOffsetFlow.value = (selectedWeekOffsetFlow.value + delta).coerceIn(-520, 52)
    }

    fun resetToCurrentWeek() {
        selectedWeekOffsetFlow.value = 0
    }

    fun setProgressRange(range: ProgressRange) {
        selectedRangeFlow.value = range
    }

    fun setFilterCalendar(calendarId: Long?) {
        selectedFilterCalendarIdFlow.value = calendarId
    }

    fun selectProgressYear(year: Int) {
        val currentYear = DateHelper.yearOf(DateHelper.todayEpochDay())
        selectedProgressYearFlow.value = year.coerceIn(2000, currentYear + 5)
    }

    fun stepProgressYear(delta: Int) {
        selectProgressYear(selectedProgressYearFlow.value + delta)
    }

    fun saveDailyNote(epochDay: Long, rawText: String) {
        val cleaned = rawText.trim().take(160)
        if (isDemoModeFlow.value) {
            val next = demoNotesFlow.value.toMutableMap()
            if (cleaned.isEmpty()) next.remove(epochDay) else next[epochDay] = cleaned
            demoNotesFlow.value = next
            return
        }
        viewModelScope.launch {
            repository.saveDailyNote(epochDay, cleaned)
        }
    }

    fun toggleCompletion(calendarId: Long, epochDay: Long) {
        if (isDemoModeFlow.value) {
            demoDataFlow.value = demoDataFlow.value.map { item ->
                if (item.calendar.id != calendarId) return@map item
                val nextMap = item.completedCounts.toMutableMap()
                if (item.calendar.isCounterMode) {
                    val curr = nextMap[epochDay] ?: 0
                    if (curr >= item.calendar.dailyGoalCount) nextMap.remove(epochDay)
                    else nextMap[epochDay] = item.calendar.dailyGoalCount
                } else {
                    if (nextMap.containsKey(epochDay)) nextMap.remove(epochDay) else nextMap[epochDay] = 1
                }
                item.copy(completedCounts = nextMap)
            }
            return
        }
        viewModelScope.launch {
            repository.toggleDayCompletion(calendarId, epochDay)
        }
    }

    fun adjustCounter(calendarId: Long, epochDay: Long, delta: Int) {
        if (isDemoModeFlow.value) {
            demoDataFlow.value = demoDataFlow.value.map { item ->
                if (item.calendar.id != calendarId) return@map item
                val nextMap = item.completedCounts.toMutableMap()
                val nextVal = ((nextMap[epochDay] ?: 0) + delta).coerceIn(0, 999)
                if (nextVal <= 0) nextMap.remove(epochDay) else nextMap[epochDay] = nextVal
                item.copy(completedCounts = nextMap)
            }
            return
        }
        viewModelScope.launch {
            repository.adjustCounter(calendarId, epochDay, delta)
        }
    }

    fun completeHabitDay(calendarId: Long, epochDay: Long) {
        val currentItem = uiState.value.calendars.firstOrNull { it.entity.id == calendarId } ?: return
        if (currentItem.entity.isCounterMode) {
            adjustCounter(calendarId, epochDay, 1)
        } else if (!currentItem.isCompletedOn(epochDay)) {
            toggleCompletion(calendarId, epochDay)
        }
    }

    fun undoHabitDay(calendarId: Long, epochDay: Long): Boolean {
        val currentItem = uiState.value.calendars.firstOrNull { it.entity.id == calendarId } ?: return false
        return if (currentItem.entity.isCounterMode) {
            if (currentItem.countOn(epochDay) > 0) {
                adjustCounter(calendarId, epochDay, -1)
                true
            } else {
                false
            }
        } else {
            if (currentItem.isCompletedOn(epochDay)) {
                toggleCompletion(calendarId, epochDay)
                true
            } else {
                false
            }
        }
    }

    fun createCalendar(
        name: String,
        subtitle: String,
        iconKey: String,
        emoji: String?,
        colorIndex: Int,
        weeklyGoalDays: Int,
        habitMode: HabitMode,
        dailyGoalCount: Int,
        showInWidget: Boolean,
    ) {
        if (name.isBlank()) return
        if (isDemoModeFlow.value) {
            val minId = (demoDataFlow.value.minOfOrNull { it.calendar.id } ?: 0L).coerceAtMost(0L) - 1L
            val newCal = ActivityCalendarEntity(
                id = minId,
                name = name.trim(),
                subtitle = subtitle.trim(),
                iconKey = iconKey,
                emoji = emoji?.takeIf { it.isNotBlank() },
                colorIndex = colorIndex,
                weeklyGoalDays = weeklyGoalDays.coerceIn(1, 7),
                habitMode = habitMode.name,
                dailyGoalCount = if (habitMode == HabitMode.COUNTER) dailyGoalCount.coerceIn(2, 999) else 1,
                showInWidget = showInWidget,
                sortOrder = demoDataFlow.value.size,
                createdAtEpochDay = DateHelper.todayEpochDay(),
            )
            demoDataFlow.value = demoDataFlow.value + CalendarWithCompletions(newCal, emptyMap())
            return
        }
        viewModelScope.launch {
            repository.createCalendar(
                name = name,
                subtitle = subtitle,
                iconKey = iconKey,
                emoji = emoji,
                colorIndex = colorIndex,
                weeklyGoalDays = weeklyGoalDays,
                habitMode = habitMode,
                dailyGoalCount = dailyGoalCount,
                showInWidget = showInWidget,
            )
        }
    }

    fun updateCalendar(calendar: ActivityCalendarEntity) {
        if (calendar.name.isBlank()) return
        if (isDemoModeFlow.value) {
            demoDataFlow.value = demoDataFlow.value.map {
                if (it.calendar.id == calendar.id) it.copy(calendar = calendar) else it
            }
            return
        }
        viewModelScope.launch {
            repository.updateCalendar(calendar)
        }
    }

    fun toggleWidgetVisibility(calendar: ActivityCalendarEntity, show: Boolean) {
        if (isDemoModeFlow.value) {
            demoDataFlow.value = demoDataFlow.value.map {
                if (it.calendar.id == calendar.id) it.copy(calendar = calendar.copy(showInWidget = show)) else it
            }
            return
        }
        viewModelScope.launch {
            repository.toggleWidgetVisibility(calendar, show)
        }
    }

    fun setCalendarArchived(calendar: ActivityCalendarEntity, archived: Boolean) {
        if (isDemoModeFlow.value) {
            demoDataFlow.value = demoDataFlow.value.map {
                if (it.calendar.id == calendar.id) it.copy(calendar = calendar.copy(isArchived = archived)) else it
            }
            return
        }
        viewModelScope.launch {
            repository.setCalendarArchived(calendar, archived)
        }
    }

    fun deleteCalendar(calendarId: Long, onDeleted: () -> Unit = {}) {
        if (isDemoModeFlow.value) {
            demoDataFlow.value = demoDataFlow.value.filterNot { it.calendar.id == calendarId }
            return
        }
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

    fun moveCalendar(calendarId: Long, delta: Int) {
        if (isDemoModeFlow.value) {
            val mutable = demoDataFlow.value.toMutableList()
            val index = mutable.indexOfFirst { it.calendar.id == calendarId }
            val target = index + delta
            if (index >= 0 && target in mutable.indices) {
                val moved = mutable.removeAt(index)
                mutable.add(target, moved)
                demoDataFlow.value = mutable.mapIndexed { idx, item ->
                    item.copy(calendar = item.calendar.copy(sortOrder = idx))
                }
            }
            return
        }
        viewModelScope.launch {
            repository.moveCalendar(calendarId, delta)
        }
    }

    // --- Cycles Actions ---

    fun createCycle(
        name: String,
        subtitle: String,
        iconKey: String,
        emoji: String?,
        colorIndex: Int,
        intervalDays: Int,
        reminderEnabled: Boolean,
        reminderHour: Int,
        reminderMinute: Int,
        reminderScheduleType: CycleReminderScheduleType,
        reminderDaysBefore: Int,
        reminderWeekdaysMask: Int,
        reminderMessage: String,
        snoozeMinutes: Int,
    ) {
        if (name.isBlank()) return
        val today = DateHelper.todayEpochDay()
        if (isDemoModeFlow.value) {
            val minId = (demoCyclesFlow.value.minOfOrNull { it.id } ?: -100L).coerceAtMost(-100L) - 1L
            val newCycle = CycleTaskEntity(
                id = minId,
                name = name.trim(),
                subtitle = subtitle.trim(),
                iconKey = iconKey,
                emoji = emoji?.takeIf { it.isNotBlank() },
                colorIndex = colorIndex,
                intervalDays = intervalDays.coerceIn(1, 3650),
                lastCompletedEpochDay = today,
                completedCount = 0,
                reminderEnabled = reminderEnabled,
                reminderHour = reminderHour,
                reminderMinute = reminderMinute,
                reminderScheduleType = reminderScheduleType.name,
                reminderDaysBefore = reminderDaysBefore,
                reminderWeekdaysMask = reminderWeekdaysMask,
                reminderMessage = reminderMessage.trim(),
                snoozeMinutes = snoozeMinutes,
                sortOrder = demoCyclesFlow.value.size,
                createdAtEpochDay = today,
            )
            demoCyclesFlow.value = demoCyclesFlow.value + newCycle
            return
        }
        val repo = cycleRepository ?: return
        viewModelScope.launch {
            val saved = repo.createCycle(
                name = name,
                subtitle = subtitle,
                iconKey = iconKey,
                emoji = emoji,
                colorIndex = colorIndex,
                intervalDays = intervalDays,
                reminderEnabled = reminderEnabled,
                reminderHour = reminderHour,
                reminderMinute = reminderMinute,
                reminderScheduleType = reminderScheduleType,
                reminderDaysBefore = reminderDaysBefore,
                reminderWeekdaysMask = reminderWeekdaysMask,
                reminderMessage = reminderMessage,
                snoozeMinutes = snoozeMinutes,
                lastCompletedEpochDay = today,
            )
            onScheduleCycleAlarm(saved)
        }
    }

    fun updateCycle(cycle: CycleTaskEntity) {
        if (cycle.name.isBlank()) return
        if (isDemoModeFlow.value) {
            demoCyclesFlow.value = demoCyclesFlow.value.map {
                if (it.id == cycle.id) cycle else it
            }
            return
        }
        val repo = cycleRepository ?: return
        viewModelScope.launch {
            val updated = repo.updateCycle(cycle)
            if (updated.reminderEnabled) {
                onScheduleCycleAlarm(updated)
            } else {
                onCancelCycleAlarm(updated.id)
            }
        }
    }

    fun completeCycleToday(cycleId: Long, onCompleted: () -> Unit = {}) {
        val today = DateHelper.todayEpochDay()
        if (isDemoModeFlow.value) {
            val previous = demoCyclesFlow.value.firstOrNull { it.id == cycleId } ?: return
            lastCompletedCycleSnapshot = previous
            cycleUndoSnapshots[cycleId] = previous
            demoCyclesFlow.value = demoCyclesFlow.value.map {
                if (it.id == cycleId) {
                    it.copy(
                        lastCompletedEpochDay = today,
                        completedCount = it.completedCount + 1,
                    )
                } else {
                    it
                }
            }
            onCompleted()
            return
        }
        val repo = cycleRepository ?: return
        viewModelScope.launch {
            val previous = repo.getCycleById(cycleId) ?: return@launch
            lastCompletedCycleSnapshot = previous
            cycleUndoSnapshots[cycleId] = previous
            val updated = repo.completeCycleToday(cycleId, today)
            if (updated != null) {
                if (updated.reminderEnabled) {
                    onScheduleCycleAlarm(updated)
                } else {
                    onCancelCycleAlarm(updated.id)
                }
                onCompleted()
            }
        }
    }

    fun undoCycleCompletion(cycleId: Long): Boolean {
        val snapshot = cycleUndoSnapshots.remove(cycleId) ?: return false
        if (lastCompletedCycleSnapshot?.id == cycleId) {
            lastCompletedCycleSnapshot = null
        }
        restoreCycleSnapshotInternal(snapshot)
        return true
    }

    fun undoLastCycleCompletion() {
        val snapshot = lastCompletedCycleSnapshot ?: return
        lastCompletedCycleSnapshot = null
        cycleUndoSnapshots.remove(snapshot.id)
        restoreCycleSnapshotInternal(snapshot)
    }

    private fun restoreCycleSnapshotInternal(snapshot: CycleTaskEntity) {
        if (isDemoModeFlow.value) {
            demoCyclesFlow.value = demoCyclesFlow.value.map {
                if (it.id == snapshot.id) {
                    it.copy(
                        lastCompletedEpochDay = snapshot.lastCompletedEpochDay,
                        completedCount = snapshot.completedCount,
                    )
                } else {
                    it
                }
            }
            return
        }
        val repo = cycleRepository ?: return
        viewModelScope.launch {
            val restored = repo.restoreCycleSnapshot(snapshot)
            if (restored != null) {
                if (restored.reminderEnabled && !restored.isArchived) {
                    onScheduleCycleAlarm(restored)
                } else {
                    onCancelCycleAlarm(restored.id)
                }
            }
        }
    }

    fun moveCycle(cycleId: Long, delta: Int) {
        if (isDemoModeFlow.value) {
            val mutable = demoCyclesFlow.value
                .sortedWith(compareBy<CycleTaskEntity> { it.sortOrder }.thenBy { it.id })
                .toMutableList()
            val active = mutable.filter { !it.isArchived }.toMutableList()
            val archived = mutable.filter { it.isArchived }
            val index = active.indexOfFirst { it.id == cycleId }
            val target = index + delta
            if (index >= 0 && target in active.indices) {
                val moved = active.removeAt(index)
                active.add(target, moved)
                demoCyclesFlow.value = active.mapIndexed { idx, c -> c.copy(sortOrder = idx) } + archived
            }
            return
        }
        val repo = cycleRepository ?: return
        viewModelScope.launch {
            repo.moveCycle(cycleId, delta)
        }
    }

    fun deleteCycle(cycleId: Long, onDeleted: () -> Unit = {}) {
        if (isDemoModeFlow.value) {
            demoCyclesFlow.value = demoCyclesFlow.value.filterNot { it.id == cycleId }
            return
        }
        val repo = cycleRepository ?: return
        viewModelScope.launch {
            val deleted = repo.deleteCycle(cycleId)
            onCancelCycleAlarm(cycleId)
            if (deleted != null) {
                lastDeletedCycle = deleted
                onDeleted()
            }
        }
    }

    fun undoDeleteCycle() {
        val deleted = lastDeletedCycle ?: return
        lastDeletedCycle = null
        val repo = cycleRepository ?: return
        viewModelScope.launch {
            val restored = repo.restoreCycle(deleted)
            if (restored.reminderEnabled && !restored.isArchived) {
                onScheduleCycleAlarm(restored)
            }
        }
    }

    fun setCycleArchived(cycle: CycleTaskEntity, archived: Boolean) {
        if (isDemoModeFlow.value) {
            demoCyclesFlow.value = demoCyclesFlow.value.map {
                if (it.id == cycle.id) it.copy(isArchived = archived) else it
            }
            return
        }
        val repo = cycleRepository ?: return
        viewModelScope.launch {
            val updated = repo.setCycleArchived(cycle, archived)
            if (archived) {
                onCancelCycleAlarm(updated.id)
            } else if (updated.reminderEnabled) {
                onScheduleCycleAlarm(updated)
            }
        }
    }

    fun enterDemoMode() {
        val today = DateHelper.todayEpochDay()
        demoDataFlow.value = HabitCalendarRepository.buildDemoSampleData(today)
        demoCyclesFlow.value = CycleRepository.buildDemoSampleCycles()
        demoNotesFlow.value = mapOf(
            today to "Entrené temprano y mantuve buena energía todo el día.",
            today - 2L to "Avancé 20 páginas antes de dormir.",
            today - 5L to "Buen cierre de semana cumpliendo metas.",
        )
        isDemoModeFlow.value = true
    }

    fun exitDemoMode() {
        isDemoModeFlow.value = false
        demoDataFlow.value = emptyList()
        demoCyclesFlow.value = emptyList()
        demoNotesFlow.value = emptyMap()
    }

    fun clearAllData() {
        if (isDemoModeFlow.value) {
            exitDemoMode()
            return
        }
        viewModelScope.launch {
            val cycleIds = cycleRepository?.getCyclesOnce()?.map { it.id }.orEmpty()
            if (cycleIds.isNotEmpty()) {
                onClearAllCycleAlarms(cycleIds)
            }
            repository.clearAllData()
        }
    }

    suspend fun exportBackupJson(): String = repository.exportBackupJson()

    suspend fun importBackupJson(rawJson: String): Result<Int> {
        return runCatching {
            if (isDemoModeFlow.value) exitDemoMode()
            val count = repository.importBackupJson(rawJson)
            cycleRepository?.getCyclesOnce()?.forEach { cycle ->
                if (cycle.reminderEnabled) onScheduleCycleAlarm(cycle)
            }
            count
        }
    }

    fun setThemeMode(mode: ThemeMode) {
        viewModelScope.launch {
            themePreferences.setThemeMode(mode)
            onWidgetPrefsChanged()
        }
    }

    fun setColorStyle(style: ColorStyle) {
        viewModelScope.launch {
            themePreferences.setColorStyle(style)
            onWidgetPrefsChanged()
        }
    }

    fun setCustomAccentIndex(index: Int) {
        viewModelScope.launch {
            themePreferences.setCustomAccentIndex(index)
            onWidgetPrefsChanged()
        }
    }

    fun setPureBlack(enabled: Boolean) {
        viewModelScope.launch {
            themePreferences.setPureBlack(enabled)
            onWidgetPrefsChanged()
        }
    }

    fun setPureWhiteGlass(enabled: Boolean) {
        viewModelScope.launch {
            themePreferences.setPureWhiteGlass(enabled)
            onWidgetPrefsChanged()
        }
    }

    fun setOutlinesEnabled(enabled: Boolean) {
        viewModelScope.launch { themePreferences.setOutlinesEnabled(enabled) }
    }

    fun setBlurEnabled(enabled: Boolean) {
        viewModelScope.launch { themePreferences.setBlurEnabled(enabled) }
    }

    fun setBackgroundPattern(pattern: BackgroundPattern) {
        viewModelScope.launch { themePreferences.setBackgroundPattern(pattern) }
    }

    fun setPatternIntensity(intensity: Float) {
        viewModelScope.launch { themePreferences.setPatternIntensity(intensity) }
    }

    fun setHeatmapVisibleWeeks(weeks: Int) {
        viewModelScope.launch { themePreferences.setHeatmapVisibleWeeks(weeks) }
    }

    fun setShowGreeting(enabled: Boolean) {
        viewModelScope.launch { themePreferences.setShowGreeting(enabled) }
    }

    fun setHapticsEnabled(enabled: Boolean) {
        viewModelScope.launch { themePreferences.setHapticsEnabled(enabled) }
    }

    fun setWeeklySummaryEnabled(enabled: Boolean) {
        viewModelScope.launch { themePreferences.setWeeklySummaryEnabled(enabled) }
        onWeeklySummaryToggle(enabled)
    }

    fun setWeekStartDay(day: WeekStartDay) {
        viewModelScope.launch { themePreferences.setWeekStartDay(day) }
    }

    fun setUiScale(scale: Float) {
        viewModelScope.launch { themePreferences.setUiScale(scale) }
    }

    fun setCardSkin(skin: CardSkin) {
        viewModelScope.launch { themePreferences.setCardSkin(skin) }
    }

    fun setSurfaceOpacity(opacity: Float) {
        viewModelScope.launch { themePreferences.setSurfaceOpacity(opacity) }
    }

    fun setHasSeenOnboarding(seen: Boolean) {
        viewModelScope.launch { themePreferences.setHasSeenOnboarding(seen) }
    }

    fun setHasSeenCiclosHint(seen: Boolean) {
        viewModelScope.launch { themePreferences.setHasSeenCiclosHint(seen) }
    }

    fun setHasSeenProgresoHint(seen: Boolean) {
        viewModelScope.launch { themePreferences.setHasSeenProgresoHint(seen) }
    }

    fun setHasSeenGuidedTour(seen: Boolean) {
        viewModelScope.launch { themePreferences.setHasSeenGuidedTour(seen) }
    }

    fun setAppLanguage(language: AppLanguage) {
        viewModelScope.launch {
            themePreferences.setAppLanguage(language)
            onWidgetPrefsChanged()
        }
    }

    fun setWidgetBgOpacity(opacity: Float) {
        viewModelScope.launch {
            themePreferences.setWidgetBgOpacity(opacity)
            onWidgetPrefsChanged()
        }
    }

    fun setWidgetShowOutlines(enabled: Boolean) {
        viewModelScope.launch {
            themePreferences.setWidgetShowOutlines(enabled)
            onWidgetPrefsChanged()
        }
    }

    fun setWidgetAccentOverride(index: Int) {
        viewModelScope.launch {
            themePreferences.setWidgetAccentOverride(index)
            onWidgetPrefsChanged()
        }
    }

    fun setAppLauncherIcon(icon: AppLauncherIcon) {
        viewModelScope.launch { themePreferences.setAppLauncherIcon(icon) }
    }

    class Factory(
        private val repository: HabitCalendarRepository,
        private val themePreferences: ThemePreferencesRepository,
        private val cycleRepository: CycleRepository? = null,
        private val onScheduleCycleAlarm: (CycleTaskEntity) -> Unit = {},
        private val onCancelCycleAlarm: (Long) -> Unit = {},
        private val onClearAllCycleAlarms: (List<Long>) -> Unit = {},
        private val onWeeklySummaryToggle: (Boolean) -> Unit = {},
        private val onWidgetPrefsChanged: suspend () -> Unit = {},
    ) : ViewModelProvider.Factory {
        @Suppress("UNCHECKED_CAST")
        override fun <T : ViewModel> create(modelClass: Class<T>): T {
            return MainViewModel(
                repository = repository,
                themePreferences = themePreferences,
                cycleRepository = cycleRepository,
                onScheduleCycleAlarm = onScheduleCycleAlarm,
                onCancelCycleAlarm = onCancelCycleAlarm,
                onClearAllCycleAlarms = onClearAllCycleAlarms,
                onWeeklySummaryToggle = onWeeklySummaryToggle,
                onWidgetPrefsChanged = onWidgetPrefsChanged,
            ) as T
        }
    }
}
