package com.example.data.repository

import com.example.data.backup.BackupSerializer
import com.example.data.local.ActivityCalendarEntity
import com.example.data.local.CycleDao
import com.example.data.local.CycleTaskEntity
import com.example.data.local.DailyNoteEntity
import com.example.data.local.DayCompletionEntity
import com.example.data.local.HabitDao
import com.example.data.local.HabitMode
import com.example.util.DateHelper
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.map

data class CalendarWithCompletions(
    val calendar: ActivityCalendarEntity,
    val completedCounts: Map<Long, Int>,
) {
    fun countOn(epochDay: Long): Int = completedCounts[epochDay] ?: 0

    fun isCompletedOn(epochDay: Long): Boolean {
        val c = countOn(epochDay)
        return if (calendar.isCounterMode) c >= calendar.dailyGoalCount else c > 0
    }

    fun ratioOn(epochDay: Long): Float {
        val c = countOn(epochDay)
        if (c <= 0) return 0f
        return if (calendar.isCounterMode) {
            (c.toFloat() / calendar.dailyGoalCount.coerceAtLeast(1)).coerceIn(0.15f, 1f)
        } else {
            1f
        }
    }
}

data class WidgetActivityRow(
    val calendar: ActivityCalendarEntity,
    val weekDays: List<Long>,
    val completedWeekCounts: Map<Long, Int>,
    val todayCount: Int,
    val todayCompleted: Boolean,
    val weeklyGoalMet: Boolean,
) {
    val completedWeekDaysCount: Int
        get() = weekDays.count { day ->
            val c = completedWeekCounts[day] ?: 0
            if (calendar.isCounterMode) c >= calendar.dailyGoalCount else c > 0
        }
}

class HabitCalendarRepository(
    private val habitDao: HabitDao,
    private val cycleDao: CycleDao? = null,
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
            val map = byCalendar[cal.id]?.associate { it.epochDay to it.countValue } ?: emptyMap()
            CalendarWithCompletions(calendar = cal, completedCounts = map)
        }
    }

    val dailyNotesFlow: Flow<Map<Long, String>> = habitDao.observeAllDailyNotes().map { list ->
        list.associate { it.epochDay to it.note }
    }

    fun observeWidgetRows(
        todayEpochDay: Long = DateHelper.todayEpochDay(),
        startsOnSunday: Boolean = false,
    ): Flow<List<WidgetActivityRow>> {
        val weekDays = DateHelper.weekEpochDays(todayEpochDay, startsOnSunday)
        val weekSet = weekDays.toSet()
        return calendarsWithCompletionsFlow.map { items ->
            val active = items.filter { !it.calendar.isArchived }
            val prioritized = active.filter { it.calendar.showInWidget }
                .ifEmpty { active }
                .take(3)
            prioritized.map { item ->
                val weekCounts = item.completedCounts.filterKeys { it in weekSet }
                val row = WidgetActivityRow(
                    calendar = item.calendar,
                    weekDays = weekDays,
                    completedWeekCounts = weekCounts,
                    todayCount = item.countOn(todayEpochDay),
                    todayCompleted = item.isCompletedOn(todayEpochDay),
                    weeklyGoalMet = false,
                )
                row.copy(weeklyGoalMet = row.completedWeekDaysCount >= item.calendar.weeklyGoalDays)
            }
        }
    }

    suspend fun getWidgetRowsOnce(
        todayEpochDay: Long = DateHelper.todayEpochDay(),
        startsOnSunday: Boolean = false,
    ): List<WidgetActivityRow> {
        val weekDays = DateHelper.weekEpochDays(todayEpochDay, startsOnSunday)
        val start = weekDays.first()
        val end = weekDays.last()
        val calendars = habitDao.getCalendarsOnce().filter { !it.isArchived }
        val prioritized = calendars.filter { it.showInWidget }
            .ifEmpty { calendars }
            .take(3)
        val completions = habitDao.getCompletionsInRangeOnce(start, end)
        val byCalendar = completions.groupBy { it.calendarId }
        return prioritized.map { cal ->
            val weekCounts = byCalendar[cal.id]?.associate { it.epochDay to it.countValue } ?: emptyMap()
            val todayCount = weekCounts[todayEpochDay] ?: 0
            val todayCompleted = if (cal.isCounterMode) todayCount >= cal.dailyGoalCount else todayCount > 0
            val temp = WidgetActivityRow(
                calendar = cal,
                weekDays = weekDays,
                completedWeekCounts = weekCounts,
                todayCount = todayCount,
                todayCompleted = todayCompleted,
                weeklyGoalMet = false,
            )
            temp.copy(weeklyGoalMet = temp.completedWeekDaysCount >= cal.weeklyGoalDays)
        }
    }

    suspend fun createCalendar(
        name: String,
        subtitle: String = "",
        iconKey: String,
        emoji: String? = null,
        colorIndex: Int,
        weeklyGoalDays: Int,
        habitMode: HabitMode = HabitMode.SIMPLE,
        dailyGoalCount: Int = 1,
        showInWidget: Boolean = true,
    ): Long {
        val existingCount = habitDao.getCalendarsOnce().size
        val entity = ActivityCalendarEntity(
            name = name.trim(),
            subtitle = subtitle.trim(),
            iconKey = iconKey,
            emoji = emoji?.takeIf { it.isNotBlank() },
            colorIndex = colorIndex,
            weeklyGoalDays = weeklyGoalDays.coerceIn(1, 7),
            habitMode = habitMode.name,
            dailyGoalCount = if (habitMode == HabitMode.COUNTER) dailyGoalCount.coerceIn(2, 999) else 1,
            showInWidget = showInWidget,
            isArchived = false,
            sortOrder = existingCount,
            createdAtEpochDay = DateHelper.todayEpochDay(),
        )
        val id = habitDao.insertCalendar(entity)
        onDataChangedForWidget()
        return id
    }

    suspend fun updateCalendar(calendar: ActivityCalendarEntity) {
        val cleanCount = if (calendar.habitMode == HabitMode.COUNTER.name) {
            calendar.dailyGoalCount.coerceIn(2, 999)
        } else {
            1
        }
        habitDao.updateCalendar(
            calendar.copy(
                name = calendar.name.trim(),
                subtitle = calendar.subtitle.trim(),
                emoji = calendar.emoji?.takeIf { it.isNotBlank() },
                weeklyGoalDays = calendar.weeklyGoalDays.coerceIn(1, 7),
                dailyGoalCount = cleanCount,
            ),
        )
        onDataChangedForWidget()
    }

    suspend fun setCalendarArchived(calendar: ActivityCalendarEntity, archived: Boolean) {
        habitDao.updateCalendar(calendar.copy(isArchived = archived))
        onDataChangedForWidget()
    }

    suspend fun toggleWidgetVisibility(calendar: ActivityCalendarEntity, show: Boolean) {
        habitDao.updateCalendar(calendar.copy(showInWidget = show))
        onDataChangedForWidget()
    }

    suspend fun moveCalendar(calendarId: Long, delta: Int) {
        val active = habitDao.getCalendarsOnce().filter { !it.isArchived }.toMutableList()
        val index = active.indexOfFirst { it.id == calendarId }
        val target = index + delta
        if (index < 0 || target !in active.indices) return
        val item = active.removeAt(index)
        active.add(target, item)
        active.forEachIndexed { idx, cal ->
            if (cal.sortOrder != idx) {
                habitDao.updateCalendar(cal.copy(sortOrder = idx))
            }
        }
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
            habitDao.insertCompletions(
                completions.map {
                    DayCompletionEntity(
                        calendarId = newId,
                        epochDay = it.epochDay,
                        countValue = it.countValue,
                    )
                },
            )
        }
        onDataChangedForWidget()
    }

    suspend fun toggleDayCompletion(calendarId: Long, epochDay: Long): Boolean {
        val nowCompleted = habitDao.toggleCompletion(calendarId, epochDay)
        onDataChangedForWidget()
        return nowCompleted
    }

    suspend fun adjustCounter(calendarId: Long, epochDay: Long, delta: Int): Int {
        val next = habitDao.adjustCounterCompletion(calendarId, epochDay, delta)
        onDataChangedForWidget()
        return next
    }

    suspend fun saveDailyNote(epochDay: Long, rawNote: String) {
        val cleaned = rawNote.trim().take(160)
        if (cleaned.isEmpty()) {
            habitDao.deleteDailyNote(epochDay)
        } else {
            habitDao.upsertDailyNote(
                DailyNoteEntity(
                    epochDay = epochDay,
                    note = cleaned,
                    updatedAtMillis = System.currentTimeMillis(),
                ),
            )
        }
    }

    suspend fun clearAllData() {
        habitDao.deleteAllCalendars()
        habitDao.deleteAllDailyNotes()
        cycleDao?.deleteAllCycles()
        onDataChangedForWidget()
    }

    suspend fun exportBackupJson(): String {
        val calendars = habitDao.getCalendarsOnce()
        val completions = habitDao.getAllCompletionsOnce()
        val cycles = cycleDao?.getCyclesOnce().orEmpty()
        val notes = habitDao.getAllDailyNotesOnce()
        return BackupSerializer.serialize(calendars, completions, cycles, notes)
    }

    suspend fun importBackupJson(rawJson: String): Int {
        val payload = BackupSerializer.deserialize(rawJson)
        habitDao.deleteAllCalendars()
        habitDao.deleteAllDailyNotes()
        cycleDao?.deleteAllCycles()
        val idMap = HashMap<Long, Long>()
        payload.calendars.forEach { cal ->
            val newId = habitDao.insertCalendar(
                ActivityCalendarEntity(
                    name = cal.name,
                    subtitle = cal.subtitle,
                    iconKey = cal.iconKey,
                    emoji = cal.emoji,
                    colorIndex = cal.colorIndex,
                    weeklyGoalDays = cal.weeklyGoalDays.coerceIn(1, 7),
                    habitMode = cal.habitMode,
                    dailyGoalCount = cal.dailyGoalCount.coerceAtLeast(1),
                    showInWidget = cal.showInWidget,
                    isArchived = cal.isArchived,
                    sortOrder = cal.sortOrder,
                    createdAtEpochDay = cal.createdAtEpochDay,
                ),
            )
            idMap[cal.oldId] = newId
        }
        val mappedCompletions = payload.completions.mapNotNull { comp ->
            val mappedId = idMap[comp.calendarOldId] ?: return@mapNotNull null
            DayCompletionEntity(
                calendarId = mappedId,
                epochDay = comp.epochDay,
                countValue = comp.countValue.coerceAtLeast(1),
            )
        }
        if (mappedCompletions.isNotEmpty()) {
            habitDao.insertCompletions(mappedCompletions)
        }
        if (cycleDao != null && payload.cycles.isNotEmpty()) {
            cycleDao.insertCycles(
                payload.cycles.map { c ->
                    CycleTaskEntity(
                        name = c.name,
                        subtitle = c.subtitle,
                        iconKey = c.iconKey,
                        emoji = c.emoji,
                        colorIndex = c.colorIndex,
                        intervalDays = c.intervalDays.coerceAtLeast(1),
                        lastCompletedEpochDay = c.lastCompletedEpochDay,
                        completedCount = c.completedCount.coerceAtLeast(0),
                        reminderEnabled = c.reminderEnabled,
                        reminderHour = c.reminderHour.coerceIn(0, 23),
                        reminderMinute = c.reminderMinute.coerceIn(0, 59),
                        reminderScheduleType = c.reminderScheduleType,
                        reminderDaysBefore = c.reminderDaysBefore.coerceAtLeast(0),
                        reminderWeekdaysMask = c.reminderWeekdaysMask,
                        reminderMessage = c.reminderMessage,
                        snoozeMinutes = c.snoozeMinutes,
                        isArchived = c.isArchived,
                        sortOrder = c.sortOrder,
                        createdAtEpochDay = c.createdAtEpochDay,
                    )
                },
            )
        }
        val notes = payload.dailyNotes
            .mapNotNull { n ->
                val text = n.note.trim().take(160)
                if (text.isEmpty()) null else DailyNoteEntity(n.epochDay, text, n.updatedAtMillis)
            }
        if (notes.isNotEmpty()) {
            habitDao.insertDailyNotes(notes)
        }
        onDataChangedForWidget()
        return payload.calendars.size + payload.cycles.size
    }

    companion object {
        fun buildDemoSampleData(today: Long = DateHelper.todayEpochDay()): List<CalendarWithCompletions> {
            val gym = ActivityCalendarEntity(
                id = -1L,
                name = "Ir al gym",
                subtitle = "Fuerza y resistencia",
                iconKey = "fitness",
                emoji = "🏋️",
                colorIndex = 0,
                weeklyGoalDays = 4,
                habitMode = HabitMode.SIMPLE.name,
                dailyGoalCount = 1,
                showInWidget = true,
                sortOrder = 0,
                createdAtEpochDay = today - 60,
            )
            val water = ActivityCalendarEntity(
                id = -2L,
                name = "Tomar agua",
                subtitle = "8 vasos al día",
                iconKey = "hydration",
                emoji = "💧",
                colorIndex = 4,
                weeklyGoalDays = 7,
                habitMode = HabitMode.COUNTER.name,
                dailyGoalCount = 8,
                showInWidget = true,
                sortOrder = 1,
                createdAtEpochDay = today - 60,
            )
            val read = ActivityCalendarEntity(
                id = -3L,
                name = "Leer",
                subtitle = "20 páginas diarias",
                iconKey = "book",
                emoji = "📚",
                colorIndex = 2,
                weeklyGoalDays = 5,
                habitMode = HabitMode.COUNTER.name,
                dailyGoalCount = 20,
                showInWidget = true,
                sortOrder = 2,
                createdAtEpochDay = today - 60,
            )

            val gymMap = listOf(0, 2, 4, 5, 7, 9, 11, 13, 15, 17, 19, 21, 23, 25, 28, 30, 32, 34, 37, 39, 41, 44, 46, 49)
                .associate { (today - it) to 1 }
            val waterMap = (0..45).associate { offset ->
                val count = when {
                    offset == 0 -> 5
                    offset % 5 == 0 -> 4
                    offset % 3 == 0 -> 6
                    else -> 8
                }
                (today - offset) to count
            }
            val readMap = (0..40).filter { it % 4 != 2 }.associate { offset ->
                val count = if (offset == 0) 12 else if (offset % 3 == 0) 20 else 15
                (today - offset) to count
            }

            return listOf(
                CalendarWithCompletions(gym, gymMap),
                CalendarWithCompletions(water, waterMap),
                CalendarWithCompletions(read, readMap),
            )
        }
    }
}
