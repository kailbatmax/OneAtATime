package com.example.data.local

import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.Index
import androidx.room.PrimaryKey

enum class HabitMode {
    SIMPLE,
    COUNTER,
}

enum class CycleReminderScheduleType {
    INTERVAL,
    WEEKDAYS,
}

@Entity(tableName = "activity_calendars")
data class ActivityCalendarEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val name: String,
    val subtitle: String = "",
    val iconKey: String,
    val emoji: String? = null,
    val colorIndex: Int,
    val weeklyGoalDays: Int,
    val habitMode: String = HabitMode.SIMPLE.name,
    val dailyGoalCount: Int = 1,
    val showInWidget: Boolean = true,
    val isArchived: Boolean = false,
    val sortOrder: Int = 0,
    val createdAtEpochDay: Long,
) {
    val isCounterMode: Boolean
        get() = habitMode == HabitMode.COUNTER.name && dailyGoalCount > 1
}

@Entity(
    tableName = "day_completions",
    foreignKeys = [
        ForeignKey(
            entity = ActivityCalendarEntity::class,
            parentColumns = ["id"],
            childColumns = ["calendarId"],
            onDelete = ForeignKey.CASCADE,
        ),
    ],
    indices = [
        Index(value = ["calendarId", "epochDay"], unique = true),
        Index(value = ["epochDay"]),
    ],
)
data class DayCompletionEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val calendarId: Long,
    val epochDay: Long,
    val countValue: Int = 1,
)

@Entity(tableName = "cycle_tasks")
data class CycleTaskEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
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
) {
    val scheduleTypeEnum: CycleReminderScheduleType
        get() = if (reminderScheduleType == CycleReminderScheduleType.WEEKDAYS.name) {
            CycleReminderScheduleType.WEEKDAYS
        } else {
            CycleReminderScheduleType.INTERVAL
        }
}

@Entity(tableName = "daily_notes")
data class DailyNoteEntity(
    @PrimaryKey val epochDay: Long,
    val note: String,
    val updatedAtMillis: Long = System.currentTimeMillis(),
)
