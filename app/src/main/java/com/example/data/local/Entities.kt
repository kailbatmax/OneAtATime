package com.example.data.local

import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.Index
import androidx.room.PrimaryKey

@Entity(tableName = "activity_calendars")
data class ActivityCalendarEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val name: String,
    val iconKey: String,
    val colorIndex: Int,
    val weeklyGoalDays: Int,
    val showInWidget: Boolean = true,
    val sortOrder: Int = 0,
    val createdAtEpochDay: Long,
)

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
)
