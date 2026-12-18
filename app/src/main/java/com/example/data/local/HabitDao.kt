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

    @Query("SELECT * FROM activity_calendars WHERE id = :id LIMIT 1")
    suspend fun getCalendarByIdOnce(id: Long): ActivityCalendarEntity?

    @Query("SELECT * FROM day_completions")
    fun observeAllCompletions(): Flow<List<DayCompletionEntity>>

    @Query("SELECT * FROM day_completions")
    suspend fun getAllCompletionsOnce(): List<DayCompletionEntity>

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

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertCompletion(completion: DayCompletionEntity): Long

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertCompletions(completions: List<DayCompletionEntity>)

    @Query("DELETE FROM day_completions WHERE calendarId = :calendarId AND epochDay = :epochDay")
    suspend fun deleteCompletion(calendarId: Long, epochDay: Long): Int

    @Query("SELECT * FROM day_completions WHERE calendarId = :calendarId AND epochDay = :epochDay LIMIT 1")
    suspend fun getCompletion(calendarId: Long, epochDay: Long): DayCompletionEntity?

    @Transaction
    suspend fun toggleCompletion(calendarId: Long, epochDay: Long): Boolean {
        val cal = getCalendarByIdOnce(calendarId)
        val existing = getCompletion(calendarId, epochDay)
        if (cal != null && cal.isCounterMode) {
            val goal = cal.dailyGoalCount.coerceAtLeast(2)
            return if (existing != null && existing.countValue >= goal) {
                deleteCompletion(calendarId, epochDay)
                false
            } else {
                insertCompletion(
                    DayCompletionEntity(
                        calendarId = calendarId,
                        epochDay = epochDay,
                        countValue = goal,
                    ),
                )
                true
            }
        }
        return if (existing != null) {
            deleteCompletion(calendarId, epochDay)
            false
        } else {
            insertCompletion(DayCompletionEntity(calendarId = calendarId, epochDay = epochDay, countValue = 1))
            true
        }
    }

    @Transaction
    suspend fun adjustCounterCompletion(calendarId: Long, epochDay: Long, delta: Int): Int {
        val existing = getCompletion(calendarId, epochDay)
        val current = existing?.countValue ?: 0
        val next = (current + delta).coerceIn(0, 999)
        if (next <= 0) {
            if (existing != null) deleteCompletion(calendarId, epochDay)
            return 0
        }
        if (existing != null) {
            insertCompletion(existing.copy(countValue = next))
        } else {
            insertCompletion(DayCompletionEntity(calendarId = calendarId, epochDay = epochDay, countValue = next))
        }
        return next
    }

    @Transaction
    suspend fun widgetActionToday(calendarId: Long, epochDay: Long): Boolean {
        val cal = getCalendarByIdOnce(calendarId) ?: return false
        return if (cal.isCounterMode) {
            val existing = getCompletion(calendarId, epochDay)?.countValue ?: 0
            if (existing >= cal.dailyGoalCount) {
                deleteCompletion(calendarId, epochDay)
                false
            } else {
                val next = existing + 1
                adjustCounterCompletion(calendarId, epochDay, 1)
                next >= cal.dailyGoalCount
            }
        } else {
            toggleCompletion(calendarId, epochDay)
        }
    }

    @Query("SELECT * FROM daily_notes ORDER BY epochDay DESC")
    fun observeAllDailyNotes(): Flow<List<DailyNoteEntity>>

    @Query("SELECT * FROM daily_notes ORDER BY epochDay DESC")
    suspend fun getAllDailyNotesOnce(): List<DailyNoteEntity>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertDailyNote(dailyNote: DailyNoteEntity)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertDailyNotes(notes: List<DailyNoteEntity>)

    @Query("DELETE FROM daily_notes WHERE epochDay = :epochDay")
    suspend fun deleteDailyNote(epochDay: Long)

    @Query("DELETE FROM daily_notes")
    suspend fun deleteAllDailyNotes()
}
