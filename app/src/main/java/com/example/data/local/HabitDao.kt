package com.example.data.local

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Transaction
import androidx.room.Update
import kotlinx.coroutines.flow.Flow

@Dao
interface HabitDao {
    @Query("SELECT * FROM activity_calendars ORDER BY sortOrder ASC, id ASC")
    fun observeCalendars(): Flow<List<ActivityCalendarEntity>>

    @Query("SELECT * FROM activity_calendars ORDER BY sortOrder ASC, id ASC")
    suspend fun getCalendarsOnce(): List<ActivityCalendarEntity>

    @Query("SELECT * FROM day_completions")
    fun observeAllCompletions(): Flow<List<DayCompletionEntity>>

    @Query("SELECT * FROM day_completions WHERE epochDay BETWEEN :startEpochDay AND :endEpochDay")
    suspend fun getCompletionsInRangeOnce(startEpochDay: Long, endEpochDay: Long): List<DayCompletionEntity>

    @Query("SELECT * FROM day_completions WHERE calendarId = :calendarId")
    suspend fun getCompletionsForCalendarOnce(calendarId: Long): List<DayCompletionEntity>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertCalendar(calendar: ActivityCalendarEntity): Long

    @Update
    suspend fun updateCalendar(calendar: ActivityCalendarEntity)

    @Query("DELETE FROM activity_calendars WHERE id = :id")
    suspend fun deleteCalendarById(id: Long)

    @Query("DELETE FROM activity_calendars")
    suspend fun deleteAllCalendars()

    @Insert(onConflict = OnConflictStrategy.IGNORE)
    suspend fun insertCompletion(completion: DayCompletionEntity): Long

    @Insert(onConflict = OnConflictStrategy.IGNORE)
    suspend fun insertCompletions(completions: List<DayCompletionEntity>)

    @Query("DELETE FROM day_completions WHERE calendarId = :calendarId AND epochDay = :epochDay")
    suspend fun deleteCompletion(calendarId: Long, epochDay: Long): Int

    @Query("SELECT EXISTS(SELECT 1 FROM day_completions WHERE calendarId = :calendarId AND epochDay = :epochDay)")
    suspend fun hasCompletion(calendarId: Long, epochDay: Long): Boolean

    @Transaction
    suspend fun toggleCompletion(calendarId: Long, epochDay: Long): Boolean {
        return if (hasCompletion(calendarId, epochDay)) {
            deleteCompletion(calendarId, epochDay)
            false
        } else {
            insertCompletion(DayCompletionEntity(calendarId = calendarId, epochDay = epochDay))
            true
        }
    }
}
