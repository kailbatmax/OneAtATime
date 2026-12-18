package com.example.notifications

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import com.example.data.local.AppDatabase
import com.example.util.DateHelper
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch

class CycleAlarmReceiver : BroadcastReceiver() {
    override fun onReceive(context: Context, intent: Intent) {
        val cycleId = intent.getLongExtra(CycleAlarmScheduler.EXTRA_CYCLE_ID, -1L)
        if (cycleId <= 0L) return

        val action = intent.action ?: return
        val appContext = context.applicationContext
        if (cycleId == CycleAlarmScheduler.DEMO_CYCLE_ID) {
            CycleAlarmScheduler.dismissNotification(appContext, cycleId)
            return
        }
        val pendingResult = goAsync()

        CoroutineScope(Dispatchers.IO).launch {
            try {
                val dao = AppDatabase.getInstance(appContext).cycleDao()
                when (action) {
                    CycleAlarmScheduler.ACTION_SHOW_ALARM -> {
                        val cycle = dao.getCycleByIdOnce(cycleId) ?: return@launch
                        if (cycle.reminderEnabled) {
                            CycleAlarmScheduler.showCycleNotification(appContext, cycle)
                            // Schedule next occurrence cleanly
                            CycleAlarmScheduler.scheduleCycleReminder(appContext, cycle)
                        }
                    }

                    CycleAlarmScheduler.ACTION_MARK_DONE -> {
                        val updated = dao.markCycleCompleted(cycleId, DateHelper.todayEpochDay())
                        CycleAlarmScheduler.dismissNotification(appContext, cycleId)
                        if (updated != null && updated.reminderEnabled) {
                            CycleAlarmScheduler.scheduleCycleReminder(appContext, updated)
                        } else {
                            CycleAlarmScheduler.cancelCycleReminder(appContext, cycleId)
                        }
                    }

                    CycleAlarmScheduler.ACTION_SNOOZE -> {
                        val cycle = dao.getCycleByIdOnce(cycleId)
                        CycleAlarmScheduler.dismissNotification(appContext, cycleId)
                        if (cycle != null && cycle.reminderEnabled) {
                            CycleAlarmScheduler.scheduleSnoozeReminder(appContext, cycle)
                        }
                    }
                }
            } finally {
                pendingResult.finish()
            }
        }
    }
}
