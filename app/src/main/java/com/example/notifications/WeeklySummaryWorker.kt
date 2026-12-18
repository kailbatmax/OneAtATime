package com.example.notifications

import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import android.os.Build
import androidx.core.app.NotificationCompat
import androidx.core.app.NotificationManagerCompat
import androidx.work.CoroutineWorker
import androidx.work.ExistingPeriodicWorkPolicy
import androidx.work.PeriodicWorkRequestBuilder
import androidx.work.WorkManager
import androidx.work.WorkerParameters
import com.example.MainActivity
import com.example.R
import com.example.data.local.AppDatabase
import com.example.util.DateHelper
import java.util.Calendar
import java.util.concurrent.TimeUnit

data class WeeklySummaryCopy(
    val title: String,
    val body: String,
)

object WeeklySummaryScheduler {
    const val CHANNEL_ID = "weekly_summary_channel"
    const val WORK_NAME = "one_at_a_time_weekly_summary"
    const val NOTIFICATION_ID = 70_001

    fun ensureChannel(context: Context) {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            val manager = context.getSystemService(Context.NOTIFICATION_SERVICE) as? NotificationManager
                ?: return
            if (manager.getNotificationChannel(CHANNEL_ID) == null) {
                val channel = NotificationChannel(
                    CHANNEL_ID,
                    "Resumen semanal",
                    NotificationManager.IMPORTANCE_DEFAULT,
                ).apply {
                    description = "Balance motivador semanal de tus hábitos"
                }
                manager.createNotificationChannel(channel)
            }
        }
    }

    fun computeInitialDelayMillis(nowMillis: Long = System.currentTimeMillis()): Long {
        val target = Calendar.getInstance().apply {
            timeInMillis = nowMillis
            set(Calendar.DAY_OF_WEEK, Calendar.SUNDAY)
            set(Calendar.HOUR_OF_DAY, 20)
            set(Calendar.MINUTE, 0)
            set(Calendar.SECOND, 0)
            set(Calendar.MILLISECOND, 0)
            if (timeInMillis <= nowMillis) {
                add(Calendar.WEEK_OF_YEAR, 1)
            }
        }
        return (target.timeInMillis - nowMillis).coerceAtLeast(TimeUnit.MINUTES.toMillis(15))
    }

    fun schedule(context: Context) {
        ensureChannel(context)
        val request = PeriodicWorkRequestBuilder<WeeklySummaryWorker>(7, TimeUnit.DAYS)
            .setInitialDelay(computeInitialDelayMillis(), TimeUnit.MILLISECONDS)
            .build()
        WorkManager.getInstance(context.applicationContext).enqueueUniquePeriodicWork(
            WORK_NAME,
            ExistingPeriodicWorkPolicy.UPDATE,
            request,
        )
    }

    fun cancel(context: Context) {
        WorkManager.getInstance(context.applicationContext).cancelUniqueWork(WORK_NAME)
    }

    fun buildWeeklySummaryCopy(
        totalCompletedMarks: Int,
        activeHabitsCount: Int,
        topHabitName: String?,
        topHabitStreakDays: Int,
    ): WeeklySummaryCopy {
        if (activeHabitsCount <= 0) {
            return WeeklySummaryCopy(
                title = "Resumen semanal",
                body = "Crea un hábito pequeño esta semana para empezar a sumar constancia.",
            )
        }
        return when {
            totalCompletedMarks >= (activeHabitsCount * 4).coerceAtLeast(8) -> {
                val streakPart = if (!topHabitName.isNullOrBlank() && topHabitStreakDays >= 2) {
                    " y tu racha en $topHabitName sigue intacta ($topHabitStreakDays días)"
                } else {
                    ""
                }
                WeeklySummaryCopy(
                    title = "¡Semana impecable! 🔥",
                    body = "Completaste $totalCompletedMarks hábitos$streakPart.",
                )
            }
            totalCompletedMarks in 1 until (activeHabitsCount * 4).coerceAtLeast(8) -> {
                val plural = if (totalCompletedMarks == 1) "vez" else "veces"
                val habitNote = if (!topHabitName.isNullOrBlank()) {
                    " Tu favorito fue $topHabitName."
                } else {
                    ""
                }
                WeeklySummaryCopy(
                    title = "Buen avance semanal",
                    body = "Cumpliste tus hábitos $totalCompletedMarks $plural esta semana.$habitNote ¿Listo para arrancar con todo mañana?",
                )
            }
            else -> {
                WeeklySummaryCopy(
                    title = "Semana tranquila",
                    body = "Tienes $activeHabitsCount hábitos listos para retomar. Mañana es un buen día para empezar con uno.",
                )
            }
        }
    }
}

class WeeklySummaryWorker(
    appContext: Context,
    params: WorkerParameters,
) : CoroutineWorker(appContext, params) {

    override suspend fun doWork(): Result {
        if (!CycleAlarmScheduler.hasNotificationPermission(applicationContext)) {
            return Result.success()
        }
        WeeklySummaryScheduler.ensureChannel(applicationContext)

        val dao = AppDatabase.getInstance(applicationContext).habitDao()
        val today = DateHelper.todayEpochDay()
        val startDay = today - 6L

        val activeCalendars = dao.getCalendarsOnce().filter { !it.isArchived }
        val weekCompletions = dao.getCompletionsInRangeOnce(startDay, today)
        val allCompletions = dao.getAllCompletionsOnce()

        val completedByCalWeek = HashMap<Long, Int>()
        var totalCompletedMarks = 0
        weekCompletions.forEach { comp ->
            val cal = activeCalendars.firstOrNull { it.id == comp.calendarId } ?: return@forEach
            val done = if (cal.isCounterMode) comp.countValue >= cal.dailyGoalCount else comp.countValue > 0
            if (done) {
                totalCompletedMarks++
                completedByCalWeek[cal.id] = (completedByCalWeek[cal.id] ?: 0) + 1
            }
        }

        val allByCal = allCompletions.groupBy { it.calendarId }
        var topHabitName: String? = null
        var topHabitStreak = 0
        activeCalendars.forEach { cal ->
            val completedDays = allByCal[cal.id]
                .orEmpty()
                .filter { c -> if (cal.isCounterMode) c.countValue >= cal.dailyGoalCount else c.countValue > 0 }
                .mapTo(HashSet()) { it.epochDay }
            var streak = 0
            var cursor = if (today in completedDays) today else today - 1L
            while (cursor in completedDays) {
                streak++
                cursor--
            }
            if (streak > topHabitStreak || (topHabitName == null && (completedByCalWeek[cal.id] ?: 0) > 0)) {
                topHabitStreak = streak
                topHabitName = cal.name
            }
        }

        val copy = WeeklySummaryScheduler.buildWeeklySummaryCopy(
            totalCompletedMarks = totalCompletedMarks,
            activeHabitsCount = activeCalendars.size,
            topHabitName = topHabitName,
            topHabitStreakDays = topHabitStreak,
        )

        val openIntent = Intent(applicationContext, MainActivity::class.java).apply {
            flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TOP
        }
        val pi = PendingIntent.getActivity(
            applicationContext,
            WeeklySummaryScheduler.NOTIFICATION_ID,
            openIntent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE,
        )

        val notification = NotificationCompat.Builder(applicationContext, WeeklySummaryScheduler.CHANNEL_ID)
            .setSmallIcon(R.drawable.ic_notification_cycle)
            .setContentTitle(copy.title)
            .setContentText(copy.body)
            .setStyle(NotificationCompat.BigTextStyle().bigText(copy.body))
            .setPriority(NotificationCompat.PRIORITY_DEFAULT)
            .setAutoCancel(true)
            .setContentIntent(pi)
            .build()

        runCatching {
            NotificationManagerCompat.from(applicationContext).notify(
                WeeklySummaryScheduler.NOTIFICATION_ID,
                notification,
            )
        }
        return Result.success()
    }
}
