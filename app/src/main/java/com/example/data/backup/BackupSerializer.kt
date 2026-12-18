package com.example.data.backup

import com.example.data.local.ActivityCalendarEntity
import com.example.data.local.CycleReminderScheduleType
import com.example.data.local.CycleTaskEntity
import com.example.data.local.DailyNoteEntity
import com.example.data.local.DayCompletionEntity
import kotlinx.serialization.Serializable
import kotlinx.serialization.encodeToString
import kotlinx.serialization.json.Json

@Serializable
data class BackupCalendar(
    val oldId: Long,
    val name: String,
    val subtitle: String = "",
    val iconKey: String,
    val emoji: String? = null,
    val colorIndex: Int,
    val weeklyGoalDays: Int,
    val habitMode: String = "SIMPLE",
    val dailyGoalCount: Int = 1,
    val showInWidget: Boolean = true,
    val isArchived: Boolean = false,
    val sortOrder: Int = 0,
    val createdAtEpochDay: Long,
)

@Serializable
data class BackupCompletion(
    val calendarOldId: Long,
    val epochDay: Long,
    val countValue: Int = 1,
)

@Serializable
data class BackupCycle(
    val name: String,
    val subtitle: String = "",
    val iconKey: String = "schedule",
    val emoji: String? = null,
    val colorIndex: Int = 0,
    val intervalDays: Int = 7,
    val lastCompletedEpochDay: Long,
    val completedCount: Int = 0,
    val reminderEnabled: Boolean = false,
    val reminderHour: Int = 9,
    val reminderMinute: Int = 0,
    val reminderScheduleType: String = CycleReminderScheduleType.INTERVAL.name,
    val reminderDaysBefore: Int = 0,
    val reminderWeekdaysMask: Int = 0,
    val reminderMessage: String = "",
    val snoozeMinutes: Int = 15,
    val isArchived: Boolean = false,
    val sortOrder: Int = 0,
    val createdAtEpochDay: Long,
)

@Serializable
data class BackupDailyNote(
    val epochDay: Long,
    val note: String,
    val updatedAtMillis: Long = 0L,
)

@Serializable
data class HabitBackupPayload(
    val version: Int = 3,
    val exportedAtMillis: Long = System.currentTimeMillis(),
    val calendars: List<BackupCalendar>,
    val completions: List<BackupCompletion>,
    val cycles: List<BackupCycle> = emptyList(),
    val dailyNotes: List<BackupDailyNote> = emptyList(),
)

object BackupSerializer {
    private val json = Json {
        prettyPrint = true
        ignoreUnknownKeys = true
        encodeDefaults = true
    }

    fun serialize(
        calendars: List<ActivityCalendarEntity>,
        completions: List<DayCompletionEntity>,
        cycles: List<CycleTaskEntity> = emptyList(),
        dailyNotes: List<DailyNoteEntity> = emptyList(),
    ): String {
        val payload = HabitBackupPayload(
            calendars = calendars.map {
                BackupCalendar(
                    oldId = it.id,
                    name = it.name,
                    subtitle = it.subtitle,
                    iconKey = it.iconKey,
                    emoji = it.emoji,
                    colorIndex = it.colorIndex,
                    weeklyGoalDays = it.weeklyGoalDays,
                    habitMode = it.habitMode,
                    dailyGoalCount = it.dailyGoalCount,
                    showInWidget = it.showInWidget,
                    isArchived = it.isArchived,
                    sortOrder = it.sortOrder,
                    createdAtEpochDay = it.createdAtEpochDay,
                )
            },
            completions = completions.map {
                BackupCompletion(
                    calendarOldId = it.calendarId,
                    epochDay = it.epochDay,
                    countValue = it.countValue,
                )
            },
            cycles = cycles.map {
                BackupCycle(
                    name = it.name,
                    subtitle = it.subtitle,
                    iconKey = it.iconKey,
                    emoji = it.emoji,
                    colorIndex = it.colorIndex,
                    intervalDays = it.intervalDays,
                    lastCompletedEpochDay = it.lastCompletedEpochDay,
                    completedCount = it.completedCount,
                    reminderEnabled = it.reminderEnabled,
                    reminderHour = it.reminderHour,
                    reminderMinute = it.reminderMinute,
                    reminderScheduleType = it.reminderScheduleType,
                    reminderDaysBefore = it.reminderDaysBefore,
                    reminderWeekdaysMask = it.reminderWeekdaysMask,
                    reminderMessage = it.reminderMessage,
                    snoozeMinutes = it.snoozeMinutes,
                    isArchived = it.isArchived,
                    sortOrder = it.sortOrder,
                    createdAtEpochDay = it.createdAtEpochDay,
                )
            },
            dailyNotes = dailyNotes.map {
                BackupDailyNote(
                    epochDay = it.epochDay,
                    note = it.note,
                    updatedAtMillis = it.updatedAtMillis,
                )
            },
        )
        return json.encodeToString(payload)
    }

    fun deserialize(rawJson: String): HabitBackupPayload {
        return json.decodeFromString(rawJson)
    }
}
