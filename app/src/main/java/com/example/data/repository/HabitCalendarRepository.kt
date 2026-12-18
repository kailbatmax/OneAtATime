package com.example.data.repository

import com.example.data.local.ActivityCalendarEntity
import com.example.data.local.DayCompletionEntity
import com.example.data.local.HabitDao
import com.example.util.DateHelper
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.map

data class CalendarWithCompletions(
    val calendar: ActivityCalendarEntity,
    val completedDays: Set<Long>,
)

data class WidgetActivityRow(
    val calendar: ActivityCalendarEntity,
    val weekDays: List<Long>,
    val completedWeekDays: Set<Long>,
    val todayCompleted: Boolean,
    val weeklyGoalMet: Boolean,
)

class HabitCalendarRepository(
    private val habitDao: HabitDao,
    private val onDataChangedForWidget: suspend () -> Unit = {},
) {
    val calendarsFlow: Flow<List<ActivityCalendarEntity>> = habitDao.observeCalendars()

    val completionsFlow: Flow<List<DayCompletionEntity>> = habitDao.observeAllCompletions()

    val calendarsWithCompletionsFlow: Flow<List<CalendarWithCompletions>> = combine(
        calendarsFlow,
        completionsFlow,
    ) { calendars, completions ->
        val byCalendar = completions.groupBy { it.calendarId }
        calendars.map { cal ->
            val days = byCalendar[cal.id]?.mapTo(HashSet()) { it.epochDay } ?: emptySet()
            CalendarWithCompletions(calendar = cal, completedDays = days)
        }
    }

    fun observeWidgetRows(todayEpochDay: Long = DateHelper.todayEpochDay()): Flow<List<WidgetActivityRow>> {
        val weekDays = DateHelper.weekEpochDays(todayEpochDay)
        val weekSet = weekDays.toSet()
        return calendarsWithCompletionsFlow.map { items ->
            val prioritized = items.filter { it.calendar.showInWidget }
                .ifEmpty { items }
                .take(3)
            prioritized.map { item ->
                val weekDone = item.completedDays.intersect(weekSet)
                WidgetActivityRow(
                    calendar = item.calendar,
                    weekDays = weekDays,
                    completedWeekDays = weekDone,
                    todayCompleted = todayEpochDay in item.completedDays,
                    weeklyGoalMet = weekDone.size >= item.calendar.weeklyGoalDays,
                )
            }
        }
    }

    suspend fun getWidgetRowsOnce(todayEpochDay: Long = DateHelper.todayEpochDay()): List<WidgetActivityRow> {
        val weekDays = DateHelper.weekEpochDays(todayEpochDay)
        val start = weekDays.first()
        val end = weekDays.last()
        val calendars = habitDao.getCalendarsOnce()
        val prioritized = calendars.filter { it.showInWidget }
            .ifEmpty { calendars }
            .take(3)
        val completions = habitDao.getCompletionsInRangeOnce(start, end)
        val byCalendar = completions.groupBy { it.calendarId }
        return prioritized.map { cal ->
            val weekDone = byCalendar[cal.id]?.mapTo(HashSet()) { it.epochDay } ?: emptySet()
            WidgetActivityRow(
                calendar = cal,
                weekDays = weekDays,
                completedWeekDays = weekDone,
                todayCompleted = todayEpochDay in weekDone,
                weeklyGoalMet = weekDone.size >= cal.weeklyGoalDays,
            )
        }
    }

    suspend fun createCalendar(
        name: String,
        iconKey: String,
        colorIndex: Int,
        weeklyGoalDays: Int,
        showInWidget: Boolean,
    ): Long {
        val existingCount = habitDao.getCalendarsOnce().size
        val entity = ActivityCalendarEntity(
            name = name.trim(),
            iconKey = iconKey,
            colorIndex = colorIndex,
            weeklyGoalDays = weeklyGoalDays.coerceIn(1, 7),
            showInWidget = showInWidget,
            sortOrder = existingCount,
            createdAtEpochDay = DateHelper.todayEpochDay(),
        )
        val id = habitDao.insertCalendar(entity)
        onDataChangedForWidget()
        return id
    }

    suspend fun updateCalendar(calendar: ActivityCalendarEntity) {
        habitDao.updateCalendar(calendar.copy(weeklyGoalDays = calendar.weeklyGoalDays.coerceIn(1, 7)))
        onDataChangedForWidget()
    }

    suspend fun toggleWidgetVisibility(calendar: ActivityCalendarEntity, show: Boolean) {
        habitDao.updateCalendar(calendar.copy(showInWidget = show))
        onDataChangedForWidget()
    }

    suspend fun deleteCalendarWithUndoSnapshot(calendarId: Long): Pair<ActivityCalendarEntity, List<DayCompletionEntity>>? {
        val calendar = habitDao.getCalendarsOnce().find { it.id == calendarId } ?: return null
        val completions = habitDao.getCompletionsForCalendarOnce(calendarId)
        habitDao.deleteCalendarById(calendarId)
        onDataChangedForWidget()
        return calendar to completions
    }

    suspend fun restoreCalendar(calendar: ActivityCalendarEntity, completions: List<DayCompletionEntity>) {
        val newId = habitDao.insertCalendar(calendar.copy(id = 0))
        if (completions.isNotEmpty()) {
            habitDao.insertCompletions(completions.map { DayCompletionEntity(calendarId = newId, epochDay = it.epochDay) })
        }
        onDataChangedForWidget()
    }

    suspend fun toggleDayCompletion(calendarId: Long, epochDay: Long): Boolean {
        val nowCompleted = habitDao.toggleCompletion(calendarId, epochDay)
        onDataChangedForWidget()
        return nowCompleted
    }

    suspend fun clearAllData() {
        habitDao.deleteAllCalendars()
        onDataChangedForWidget()
    }

    suspend fun seedSampleActivities() {
        val today = DateHelper.todayEpochDay()
        val existingCount = habitDao.getCalendarsOnce().size
        val samples = listOf(
            ActivityCalendarEntity(
                name = "Gimnasio",
                iconKey = "fitness",
                colorIndex = 0,
                weeklyGoalDays = 4,
                showInWidget = true,
                sortOrder = existingCount,
                createdAtEpochDay = today - 60,
            ),
            ActivityCalendarEntity(
                name = "Correr",
                iconKey = "run",
                colorIndex = 1,
                weeklyGoalDays = 3,
                showInWidget = true,
                sortOrder = existingCount + 1,
                createdAtEpochDay = today - 60,
            ),
            ActivityCalendarEntity(
                name = "Movilidad",
                iconKey = "stretch",
                colorIndex = 2,
                weeklyGoalDays = 5,
                showInWidget = true,
                sortOrder = existingCount + 2,
                createdAtEpochDay = today - 60,
            ),
        )
        val patterns = listOf(
            listOf(0, 2, 4, 5, 7, 9, 11, 13, 15, 17, 19, 21, 23, 25, 28, 30, 32, 34, 37, 39, 41, 44, 46, 49, 51),
            listOf(1, 3, 6, 8, 10, 12, 16, 18, 22, 24, 27, 31, 35, 38, 42, 45, 48, 52),
            listOf(0, 1, 2, 3, 5, 7, 8, 10, 11, 12, 14, 15, 16, 18, 20, 21, 22, 24, 26, 28, 29, 31, 33, 35, 36),
        )
        samples.forEachIndexed { idx, cal ->
            val id = habitDao.insertCalendar(cal)
            val entries = patterns[idx].map { offset ->
                DayCompletionEntity(calendarId = id, epochDay = today - offset)
            }
            habitDao.insertCompletions(entries)
        }
        onDataChangedForWidget()
    }
}
