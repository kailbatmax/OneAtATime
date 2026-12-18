package com.example.notifications

import android.Manifest
import android.app.AlarmManager
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.os.Build
import androidx.core.app.NotificationCompat
import androidx.core.app.NotificationManagerCompat
import androidx.core.content.ContextCompat
import com.example.MainActivity
import com.example.R
import com.example.data.local.CycleReminderScheduleType
import com.example.data.local.CycleTaskEntity
import com.example.util.DateHelper
import java.util.Calendar

object CycleAlarmScheduler {
    const val CHANNEL_ID = "cycles_reminders_channel"
    const val ACTION_SHOW_ALARM = "com.example.action.CYCLE_SHOW_ALARM"
    const val ACTION_MARK_DONE = "com.example.action.CYCLE_MARK_DONE"
    const val ACTION_SNOOZE = "com.example.action.CYCLE_SNOOZE"
    const val EXTRA_CYCLE_ID = "extra_cycle_id"
    const val EXTRA_IS_SNOOZE = "extra_is_snooze"
    const val EXTRA_OPEN_TAB = "extra_open_tab"

    fun hasNotificationPermission(context: Context): Boolean {
        return if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            ContextCompat.checkSelfPermission(
                context,
                Manifest.permission.POST_NOTIFICATIONS,
            ) == PackageManager.PERMISSION_GRANTED
        } else {
            true
        }
    }

    fun ensureChannel(context: Context) {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            val manager = context.getSystemService(Context.NOTIFICATION_SERVICE) as? NotificationManager
                ?: return
            if (manager.getNotificationChannel(CHANNEL_ID) == null) {
                val channel = NotificationChannel(
                    CHANNEL_ID,
                    "Recordatorios de ciclos",
                    NotificationManager.IMPORTANCE_HIGH,
                ).apply {
                    description = "Avisos estilo alarma para tareas periódicas"
                    enableVibration(true)
                }
                manager.createNotificationChannel(channel)
            }
        }
    }

    fun notificationIdFor(cycleId: Long): Int = (20_000 + (cycleId % 100_000L)).toInt()

    private fun alarmRequestCode(cycleId: Long, isSnooze: Boolean): Int {
        val base = (cycleId % 100_000L).toInt()
        return if (isSnooze) 400_000 + base else 300_000 + base
    }

    fun computeNextTriggerMillis(
        cycle: CycleTaskEntity,
        nowMillis: Long = System.currentTimeMillis(),
        todayEpochDay: Long = DateHelper.todayEpochDay(),
    ): Long? {
        if (!cycle.reminderEnabled) return null

        val hour = cycle.reminderHour.coerceIn(0, 23)
        val minute = cycle.reminderMinute.coerceIn(0, 59)

        return when (cycle.scheduleTypeEnum) {
            CycleReminderScheduleType.INTERVAL -> {
                val dueDay = cycle.lastCompletedEpochDay + cycle.intervalDays.coerceAtLeast(1)
                val targetDay = dueDay - cycle.reminderDaysBefore.coerceAtLeast(0)
                val firstCandidate = localMillisForEpochDay(targetDay, hour, minute)
                if (firstCandidate > nowMillis) {
                    firstCandidate
                } else if (targetDay <= todayEpochDay) {
                    // Already due or overdue: fire at chosen time today if still ahead, else tomorrow
                    val todayCandidate = localMillisForEpochDay(todayEpochDay, hour, minute)
                    if (todayCandidate > nowMillis) {
                        todayCandidate
                    } else {
                        localMillisForEpochDay(todayEpochDay + 1L, hour, minute)
                    }
                } else {
                    firstCandidate
                }
            }

            CycleReminderScheduleType.WEEKDAYS -> {
                val mask = cycle.reminderWeekdaysMask
                if (mask == 0) return null
                for (offset in 0L..7L) {
                    val day = todayEpochDay + offset
                    val iso = DateHelper.isoDayOfWeek(day) // 1..7
                    if ((mask and (1 shl (iso - 1))) != 0) {
                        val candidate = localMillisForEpochDay(day, hour, minute)
                        if (candidate > nowMillis) {
                            return candidate
                        }
                    }
                }
                null
            }
        }
    }

    fun localMillisForEpochDay(epochDay: Long, hour: Int, minute: Int): Long {
        val cal = Calendar.getInstance().apply {
            clear()
            set(
                DateHelper.yearOf(epochDay),
                DateHelper.monthOfYear(epochDay) - 1,
                DateHelper.dayOfMonth(epochDay),
                hour,
                minute,
                0,
            )
            set(Calendar.MILLISECOND, 0)
        }
        return cal.timeInMillis
    }

    fun scheduleCycleReminder(context: Context, cycle: CycleTaskEntity) {
        if (cycle.id <= 0L || !cycle.reminderEnabled) {
            if (cycle.id > 0L) cancelCycleReminder(context, cycle.id)
            return
        }
        ensureChannel(context)
        val triggerAtMillis = computeNextTriggerMillis(cycle) ?: run {
            cancelCycleReminder(context, cycle.id)
            return
        }
        scheduleExactOrFallback(
            context = context,
            triggerAtMillis = triggerAtMillis,
            pendingIntent = showAlarmPendingIntent(context, cycle.id, isSnooze = false),
        )
    }

    fun scheduleSnoozeReminder(
        context: Context,
        cycle: CycleTaskEntity,
        nowMillis: Long = System.currentTimeMillis(),
    ) {
        if (cycle.id <= 0L) return
        ensureChannel(context)
        val snoozeMins = cycle.snoozeMinutes.coerceIn(5, 180)
        val triggerAtMillis = nowMillis + snoozeMins * 60_000L
        scheduleExactOrFallback(
            context = context,
            triggerAtMillis = triggerAtMillis,
            pendingIntent = showAlarmPendingIntent(context, cycle.id, isSnooze = true),
        )
    }

    fun cancelCycleReminder(context: Context, cycleId: Long) {
        val alarmManager = context.getSystemService(Context.ALARM_SERVICE) as? AlarmManager ?: return
        alarmManager.cancel(showAlarmPendingIntent(context, cycleId, isSnooze = false))
        alarmManager.cancel(showAlarmPendingIntent(context, cycleId, isSnooze = true))
        dismissNotification(context, cycleId)
    }

    fun dismissNotification(context: Context, cycleId: Long) {
        runCatching {
            NotificationManagerCompat.from(context).cancel(notificationIdFor(cycleId))
        }
    }

    fun rescheduleAllCycles(context: Context, cycles: List<CycleTaskEntity>) {
        ensureChannel(context)
        cycles.forEach { cycle ->
            if (cycle.reminderEnabled) {
                scheduleCycleReminder(context, cycle)
            } else if (cycle.id > 0L) {
                cancelCycleReminder(context, cycle.id)
            }
        }
    }

    fun showCycleNotification(context: Context, cycle: CycleTaskEntity) {
        ensureChannel(context)
        if (!hasNotificationPermission(context)) return

        val today = DateHelper.todayEpochDay()
        val dueDay = cycle.lastCompletedEpochDay + cycle.intervalDays.coerceAtLeast(1)
        val daysLeft = (dueDay - today).toInt()
        val defaultBody = when {
            daysLeft < 0 -> {
                val overdue = -daysLeft
                if (overdue == 1) "1 día de retraso · Toca para completar" else "$overdue días de retraso · Toca para completar"
            }
            daysLeft == 0 -> "Vence hoy · Toca para completar"
            daysLeft == 1 -> "Vence mañana · Cada ${cycle.intervalDays} días"
            else -> "Vence en $daysLeft días · Cada ${cycle.intervalDays} días"
        }
        val body = cycle.reminderMessage.takeIf { it.isNotBlank() } ?: defaultBody
        val titlePrefix = cycle.emoji?.takeIf { it.isNotBlank() }?.let { "$it " } ?: ""

        val openAppIntent = Intent(context, MainActivity::class.java).apply {
            flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TOP
            putExtra(EXTRA_OPEN_TAB, "ciclos")
        }
        val contentPi = PendingIntent.getActivity(
            context,
            notificationIdFor(cycle.id),
            openAppIntent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE,
        )

        val doneIntent = Intent(context, CycleAlarmReceiver::class.java).apply {
            action = ACTION_MARK_DONE
            putExtra(EXTRA_CYCLE_ID, cycle.id)
        }
        val donePi = PendingIntent.getBroadcast(
            context,
            500_000 + (cycle.id % 100_000L).toInt(),
            doneIntent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE,
        )

        val snoozeIntent = Intent(context, CycleAlarmReceiver::class.java).apply {
            action = ACTION_SNOOZE
            putExtra(EXTRA_CYCLE_ID, cycle.id)
        }
        val snoozePi = PendingIntent.getBroadcast(
            context,
            600_000 + (cycle.id % 100_000L).toInt(),
            snoozeIntent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE,
        )

        val snoozeLabel = when (cycle.snoozeMinutes) {
            60 -> "Posponer 1 h"
            else -> "Posponer ${cycle.snoozeMinutes} min"
        }

        val notification = NotificationCompat.Builder(context, CHANNEL_ID)
            .setSmallIcon(R.drawable.ic_notification_cycle)
            .setContentTitle("$titlePrefix${cycle.name}")
            .setContentText(body)
            .setStyle(NotificationCompat.BigTextStyle().bigText(body))
            .setPriority(NotificationCompat.PRIORITY_HIGH)
            .setCategory(NotificationCompat.CATEGORY_REMINDER)
            .setAutoCancel(true)
            .setContentIntent(contentPi)
            .addAction(0, "Marcar hecho", donePi)
            .addAction(0, snoozeLabel, snoozePi)
            .build()

        runCatching {
            NotificationManagerCompat.from(context).notify(notificationIdFor(cycle.id), notification)
        }
    }

    const val DEMO_CYCLE_ID = 999_999L

    fun showDemoCycleNotification(context: Context): Boolean {
        ensureChannel(context)
        if (!hasNotificationPermission(context)) return false
        val today = DateHelper.todayEpochDay()
        val sample = CycleTaskEntity(
            id = DEMO_CYCLE_ID,
            name = "Ejemplo: Regar plantas",
            subtitle = "Notificación de prueba",
            emoji = "🪴",
            intervalDays = 7,
            lastCompletedEpochDay = today - 7,
            reminderEnabled = true,
            reminderHour = 9,
            reminderMinute = 0,
            reminderMessage = "Así lucen tus recordatorios · Prueba los botones de abajo",
            snoozeMinutes = 30,
            createdAtEpochDay = today - 7,
        )
        showCycleNotification(context, sample)
        return true
    }

    private fun showAlarmPendingIntent(
        context: Context,
        cycleId: Long,
        isSnooze: Boolean,
    ): PendingIntent {
        val intent = Intent(context, CycleAlarmReceiver::class.java).apply {
            action = ACTION_SHOW_ALARM
            putExtra(EXTRA_CYCLE_ID, cycleId)
            putExtra(EXTRA_IS_SNOOZE, isSnooze)
        }
        return PendingIntent.getBroadcast(
            context,
            alarmRequestCode(cycleId, isSnooze),
            intent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE,
        )
    }

    private fun scheduleExactOrFallback(
        context: Context,
        triggerAtMillis: Long,
        pendingIntent: PendingIntent,
    ) {
        val alarmManager = context.getSystemService(Context.ALARM_SERVICE) as? AlarmManager ?: return
        val canExact = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
            runCatching { alarmManager.canScheduleExactAlarms() }.getOrDefault(false)
        } else {
            true
        }
        try {
            if (canExact) {
                alarmManager.setExactAndAllowWhileIdle(
                    AlarmManager.RTC_WAKEUP,
                    triggerAtMillis,
                    pendingIntent,
                )
            } else {
                alarmManager.setAndAllowWhileIdle(
                    AlarmManager.RTC_WAKEUP,
                    triggerAtMillis,
                    pendingIntent,
                )
            }
        } catch (_: SecurityException) {
            alarmManager.setAndAllowWhileIdle(
                AlarmManager.RTC_WAKEUP,
                triggerAtMillis,
                pendingIntent,
            )
        }
    }
}
