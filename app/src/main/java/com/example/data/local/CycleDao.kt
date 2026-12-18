package com.example.data.local

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Transaction
import androidx.room.Update
import kotlinx.coroutines.flow.Flow

@Dao
interface CycleDao {
    @Query("SELECT * FROM cycle_tasks ORDER BY sortOrder ASC, id ASC")
    fun observeCycles(): Flow<List<CycleTaskEntity>>

    @Query("SELECT * FROM cycle_tasks ORDER BY sortOrder ASC, id ASC")
    suspend fun getCyclesOnce(): List<CycleTaskEntity>

    @Query("SELECT * FROM cycle_tasks WHERE id = :id LIMIT 1")
    suspend fun getCycleByIdOnce(id: Long): CycleTaskEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertCycle(cycle: CycleTaskEntity): Long

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertCycles(cycles: List<CycleTaskEntity>)

    @Update
    suspend fun updateCycle(cycle: CycleTaskEntity)

    @Query("DELETE FROM cycle_tasks WHERE id = :id")
    suspend fun deleteCycleById(id: Long)

    @Query("DELETE FROM cycle_tasks")
    suspend fun deleteAllCycles()

    @Transaction
    suspend fun markCycleCompleted(cycleId: Long, epochDay: Long): CycleTaskEntity? {
        val current = getCycleByIdOnce(cycleId) ?: return null
        val updated = current.copy(
            lastCompletedEpochDay = epochDay,
            completedCount = current.completedCount + 1,
        )
        updateCycle(updated)
        return updated
    }
}
