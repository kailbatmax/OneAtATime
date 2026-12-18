package com.example.data.repository

import com.example.data.local.CycleDao
import com.example.data.local.CycleReminderScheduleType
import com.example.data.local.CycleTaskEntity
import com.example.util.DateHelper
import kotlinx.coroutines.flow.Flow

class CycleRepository(
    private val cycleDao: CycleDao,
    private val onCyclesChangedForWidget: suspend () -> Unit = {},
) {
    val cyclesFlow: Flow<List<CycleTaskEntity>> = cycleDao.observeCycles()

    suspend fun getCyclesOnce(): List<CycleTaskEntity> = cycleDao.getCyclesOnce()

    suspend fun getCycleById(id: Long): CycleTaskEntity? = cycleDao.getCycleByIdOnce(id)

    suspend fun createCycle(
        name: String,
        subtitle: String = "",
        iconKey: String = "schedule",
        emoji: String? = null,
        colorIndex: Int = 0,
        intervalDays: Int = 7,
        reminderEnabled: Boolean = false,
        reminderHour: Int = 9,
        reminderMinute: Int = 0,
        reminderScheduleType: CycleReminderScheduleType = CycleReminderScheduleType.INTERVAL,
        reminderDaysBefore: Int = 0,
        reminderWeekdaysMask: Int = 0,
        reminderMessage: String = "",
        snoozeMinutes: Int = 15,
        lastCompletedEpochDay: Long = DateHelper.todayEpochDay(),
    ): CycleTaskEntity {
        val existingCount = cycleDao.getCyclesOnce().size
        val entity = CycleTaskEntity(
            name = name.trim(),
            subtitle = subtitle.trim(),
            iconKey = iconKey,
            emoji = emoji?.takeIf { it.isNotBlank() },
            colorIndex = colorIndex,
            intervalDays = intervalDays.coerceIn(1, 3650),
            lastCompletedEpochDay = lastCompletedEpochDay,
            completedCount = 0,
            reminderEnabled = reminderEnabled,
            reminderHour = reminderHour.coerceIn(0, 23),
            reminderMinute = reminderMinute.coerceIn(0, 59),
            reminderScheduleType = reminderScheduleType.name,
            reminderDaysBefore = reminderDaysBefore.coerceIn(0, 30),
            reminderWeekdaysMask = reminderWeekdaysMask,
            reminderMessage = reminderMessage.trim(),
            snoozeMinutes = snoozeMinutes.let { if (it in listOf(15, 30, 60)) it else 15 },
            sortOrder = existingCount,
            createdAtEpochDay = DateHelper.todayEpochDay(),
        )
        val newId = cycleDao.insertCycle(entity)
        onCyclesChangedForWidget()
        return entity.copy(id = newId)
    }

    suspend fun updateCycle(cycle: CycleTaskEntity): CycleTaskEntity {
        val clean = cycle.copy(
            name = cycle.name.trim(),
            subtitle = cycle.subtitle.trim(),
            emoji = cycle.emoji?.takeIf { it.isNotBlank() },
            intervalDays = cycle.intervalDays.coerceIn(1, 3650),
            reminderHour = cycle.reminderHour.coerceIn(0, 23),
            reminderMinute = cycle.reminderMinute.coerceIn(0, 59),
            reminderDaysBefore = cycle.reminderDaysBefore.coerceIn(0, 30),
            reminderMessage = cycle.reminderMessage.trim(),
            snoozeMinutes = cycle.snoozeMinutes.let { if (it in listOf(15, 30, 60)) it else 15 },
        )
        cycleDao.updateCycle(clean)
        onCyclesChangedForWidget()
        return clean
    }

    suspend fun completeCycleToday(
        cycleId: Long,
        todayEpochDay: Long = DateHelper.todayEpochDay(),
    ): CycleTaskEntity? {
        val updated = cycleDao.markCycleCompleted(cycleId, todayEpochDay)
        if (updated != null) onCyclesChangedForWidget()
        return updated
    }

    suspend fun restoreCycleSnapshot(snapshot: CycleTaskEntity): CycleTaskEntity? {
        val current = cycleDao.getCycleByIdOnce(snapshot.id) ?: return null
        val restored = current.copy(
            lastCompletedEpochDay = snapshot.lastCompletedEpochDay,
            completedCount = snapshot.completedCount.coerceAtLeast(0),
        )
        cycleDao.updateCycle(restored)
        onCyclesChangedForWidget()
        return restored
    }

    suspend fun deleteCycle(cycleId: Long): CycleTaskEntity? {
        val existing = cycleDao.getCycleByIdOnce(cycleId) ?: return null
        cycleDao.deleteCycleById(cycleId)
        onCyclesChangedForWidget()
        return existing
    }

    suspend fun restoreCycle(cycle: CycleTaskEntity): CycleTaskEntity {
        val newId = cycleDao.insertCycle(cycle.copy(id = 0))
        onCyclesChangedForWidget()
        return cycle.copy(id = newId)
    }

    suspend fun setCycleArchived(cycle: CycleTaskEntity, archived: Boolean): CycleTaskEntity {
        val updated = cycle.copy(isArchived = archived)
        cycleDao.updateCycle(updated)
        onCyclesChangedForWidget()
        return updated
    }

    suspend fun moveCycle(cycleId: Long, delta: Int) {
        val active = cycleDao.getCyclesOnce().filter { !it.isArchived }.toMutableList()
        val index = active.indexOfFirst { it.id == cycleId }
        val target = index + delta
        if (index < 0 || target !in active.indices) return
        val item = active.removeAt(index)
        active.add(target, item)
        active.forEachIndexed { idx, cycle ->
            if (cycle.sortOrder != idx) {
                cycleDao.updateCycle(cycle.copy(sortOrder = idx))
            }
        }
        onCyclesChangedForWidget()
    }

    companion object {
        fun buildDemoSampleCycles(today: Long = DateHelper.todayEpochDay()): List<CycleTaskEntity> {
            return listOf(
                CycleTaskEntity(
                    id = -101L,
                    name = "Cambiar sábanas",
                    subtitle = "Ropa de cama fresca",
                    iconKey = "bed",
                    emoji = "🛏️",
                    colorIndex = 4,
                    intervalDays = 14,
                    lastCompletedEpochDay = today - 9,
                    completedCount = 4,
                    reminderEnabled = true,
                    reminderHour = 10,
                    reminderMinute = 0,
                    reminderScheduleType = CycleReminderScheduleType.INTERVAL.name,
                    reminderDaysBefore = 0,
                    snoozeMinutes = 30,
                    sortOrder = 0,
                    createdAtEpochDay = today - 60,
                ),
                CycleTaskEntity(
                    id = -102L,
                    name = "Organizar escritorio",
                    subtitle = "Limpieza de cables y notas",
                    iconKey = "work",
                    emoji = "🗂️",
                    colorIndex = 2,
                    intervalDays = 7,
                    lastCompletedEpochDay = today - 6,
                    completedCount = 6,
                    reminderEnabled = false,
                    sortOrder = 1,
                    createdAtEpochDay = today - 60,
                ),
                CycleTaskEntity(
                    id = -103L,
                    name = "Lavar almohadas",
                    subtitle = "Ciclo delicado y secado",
                    iconKey = "clean",
                    emoji = "🫧",
                    colorIndex = 8,
                    intervalDays = 30,
                    lastCompletedEpochDay = today - 32,
                    completedCount = 2,
                    reminderEnabled = true,
                    reminderHour = 9,
                    reminderMinute = 30,
                    reminderScheduleType = CycleReminderScheduleType.INTERVAL.name,
                    reminderDaysBefore = 1,
                    snoozeMinutes = 15,
                    sortOrder = 2,
                    createdAtEpochDay = today - 90,
                ),
            )
        }
    }
}
