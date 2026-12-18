package com.example.widget

import android.content.Context

data class HabitWidgetUndoSnapshot(
    val calendarId: Long,
    val epochDay: Long,
    val hadRow: Boolean,
    val previousCount: Int,
)

data class CycleWidgetUndoSnapshot(
    val cycleId: Long,
    val previousLastCompletedEpochDay: Long,
    val previousCompletedCount: Int,
)

object WidgetUndoStore {
    private const val PREFS_NAME = "one_at_a_time_widget_undo"

    private const val KEY_HABIT_VALID = "habit_valid"
    private const val KEY_HABIT_CAL_ID = "habit_cal_id"
    private const val KEY_HABIT_DAY = "habit_day"
    private const val KEY_HABIT_HAD_ROW = "habit_had_row"
    private const val KEY_HABIT_PREV_COUNT = "habit_prev_count"

    private const val KEY_CYCLE_VALID = "cycle_valid"
    private const val KEY_CYCLE_ID = "cycle_id"
    private const val KEY_CYCLE_PREV_DAY = "cycle_prev_day"
    private const val KEY_CYCLE_PREV_COUNT = "cycle_prev_count"

    private fun prefs(context: Context) =
        context.applicationContext.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)

    fun saveHabitUndo(context: Context, snapshot: HabitWidgetUndoSnapshot) {
        prefs(context).edit()
            .putBoolean(KEY_HABIT_VALID, true)
            .putLong(KEY_HABIT_CAL_ID, snapshot.calendarId)
            .putLong(KEY_HABIT_DAY, snapshot.epochDay)
            .putBoolean(KEY_HABIT_HAD_ROW, snapshot.hadRow)
            .putInt(KEY_HABIT_PREV_COUNT, snapshot.previousCount)
            .apply()
    }

    fun getHabitUndo(context: Context): HabitWidgetUndoSnapshot? {
        val p = prefs(context)
        if (!p.getBoolean(KEY_HABIT_VALID, false)) return null
        val calId = p.getLong(KEY_HABIT_CAL_ID, -1L)
        if (calId <= 0L) return null
        return HabitWidgetUndoSnapshot(
            calendarId = calId,
            epochDay = p.getLong(KEY_HABIT_DAY, 0L),
            hadRow = p.getBoolean(KEY_HABIT_HAD_ROW, false),
            previousCount = p.getInt(KEY_HABIT_PREV_COUNT, 0),
        )
    }

    fun clearHabitUndo(context: Context) {
        prefs(context).edit()
            .putBoolean(KEY_HABIT_VALID, false)
            .apply()
    }

    fun saveCycleUndo(context: Context, snapshot: CycleWidgetUndoSnapshot) {
        prefs(context).edit()
            .putBoolean(KEY_CYCLE_VALID, true)
            .putLong(KEY_CYCLE_ID, snapshot.cycleId)
            .putLong(KEY_CYCLE_PREV_DAY, snapshot.previousLastCompletedEpochDay)
            .putInt(KEY_CYCLE_PREV_COUNT, snapshot.previousCompletedCount)
            .apply()
    }

    fun getCycleUndo(context: Context): CycleWidgetUndoSnapshot? {
        val p = prefs(context)
        if (!p.getBoolean(KEY_CYCLE_VALID, false)) return null
        val cycleId = p.getLong(KEY_CYCLE_ID, -1L)
        if (cycleId <= 0L) return null
        return CycleWidgetUndoSnapshot(
            cycleId = cycleId,
            previousLastCompletedEpochDay = p.getLong(KEY_CYCLE_PREV_DAY, 0L),
            previousCompletedCount = p.getInt(KEY_CYCLE_PREV_COUNT, 0),
        )
    }

    fun clearCycleUndo(context: Context) {
        prefs(context).edit()
            .putBoolean(KEY_CYCLE_VALID, false)
            .apply()
    }
}
