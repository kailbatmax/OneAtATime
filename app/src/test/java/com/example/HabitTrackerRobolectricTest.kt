package com.example

import android.Manifest
import android.app.Application
import android.app.NotificationManager
import android.content.Context
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.hasTestTag
import androidx.compose.ui.test.junit4.createAndroidComposeRule
import androidx.compose.ui.test.onAllNodesWithTag
import androidx.compose.ui.test.onAllNodesWithText
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollTo
import androidx.compose.ui.test.performScrollToNode
import androidx.room.Room
import androidx.test.core.app.ApplicationProvider
import com.example.data.backup.BackupSerializer
import com.example.data.local.AppDatabase
import com.example.data.local.CycleReminderScheduleType
import com.example.data.local.CycleTaskEntity
import com.example.data.local.HabitMode
import com.example.data.repository.CycleRepository
import com.example.data.repository.HabitCalendarRepository
import com.example.notifications.CycleAlarmScheduler
import com.example.util.DateHelper
import com.example.util.YearMonthKey
import kotlinx.coroutines.runBlocking
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.Shadows
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [36])
class HabitTrackerRobolectricTest {

    @get:Rule
    val composeRule = createAndroidComposeRule<MainActivity>()

    @Test
    fun `date helper computes monday and sunday week starts cleanly`() {
        val sunday = DateHelper.toEpochDay(2026, 3, 1) // 2026-03-01 is Sunday
        val monday = DateHelper.toEpochDay(2026, 3, 2)
        val wednesday = DateHelper.toEpochDay(2026, 3, 4)

        assertEquals(monday, DateHelper.startOfWeekEpochDay(wednesday, startsOnSunday = false))
        assertEquals(sunday, DateHelper.startOfWeekEpochDay(wednesday, startsOnSunday = true))

        val weeks = DateHelper.monthCalendarWeeks(YearMonthKey(2026, 3), startsOnSunday = true)
        assertTrue(weeks.isNotEmpty())
        assertTrue(weeks.all { it.size == 7 })
    }

    @Test
    fun `room repository supports counter habits cycles and json backup`() = runBlocking {
        val context = ApplicationProvider.getApplicationContext<Context>()
        val db = Room.inMemoryDatabaseBuilder(context, AppDatabase::class.java)
            .allowMainThreadQueries()
            .build()
        try {
            val habitRepo = HabitCalendarRepository(db.habitDao(), db.cycleDao())
            val cycleRepo = CycleRepository(db.cycleDao())
            val today = DateHelper.todayEpochDay()

            val gymId = habitRepo.createCalendar(
                name = "Ir al gym",
                subtitle = "Fuerza",
                iconKey = "fitness",
                emoji = "🏋️",
                colorIndex = 0,
                weeklyGoalDays = 4,
                habitMode = HabitMode.SIMPLE,
                dailyGoalCount = 1,
                showInWidget = true,
            )
            val waterId = habitRepo.createCalendar(
                name = "Tomar agua",
                subtitle = "8 vasos",
                iconKey = "hydration",
                emoji = "💧",
                colorIndex = 4,
                weeklyGoalDays = 7,
                habitMode = HabitMode.COUNTER,
                dailyGoalCount = 8,
                showInWidget = true,
            )
            val cycle = cycleRepo.createCycle(
                name = "Cambiar sábanas",
                subtitle = "Cada 2 semanas",
                iconKey = "bed",
                emoji = "🛏️",
                colorIndex = 4,
                intervalDays = 14,
                reminderEnabled = true,
                reminderHour = 9,
                reminderMinute = 30,
                reminderScheduleType = CycleReminderScheduleType.INTERVAL,
                reminderDaysBefore = 1,
                snoozeMinutes = 30,
                lastCompletedEpochDay = today - 14,
            )

            assertTrue(habitRepo.toggleDayCompletion(gymId, today))
            assertEquals(3, habitRepo.adjustCounter(waterId, today, 3))
            assertEquals(5, habitRepo.adjustCounter(waterId, today, 2))

            val rows = habitRepo.getWidgetRowsOnce(today)
            assertEquals(2, rows.size)
            val waterRow = rows.first { it.calendar.id == waterId }
            assertEquals(5, waterRow.todayCount)
            assertFalse(waterRow.todayCompleted)

            val resetCycle = cycleRepo.completeCycleToday(cycle.id, today)
            assertNotNull(resetCycle)
            assertEquals(today, resetCycle!!.lastCompletedEpochDay)
            assertEquals(1, resetCycle.completedCount)

            // Export and import JSON backup including cycles
            val backupJson = habitRepo.exportBackupJson()
            val decoded = BackupSerializer.deserialize(backupJson)
            assertEquals(2, decoded.calendars.size)
            assertEquals(1, decoded.cycles.size)

            habitRepo.clearAllData()
            assertEquals(0, db.habitDao().getCalendarsOnce().size)
            assertEquals(0, db.cycleDao().getCyclesOnce().size)

            val restoredCount = habitRepo.importBackupJson(backupJson)
            assertEquals(3, restoredCount)
            assertEquals(2, db.habitDao().getCalendarsOnce().size)
            assertEquals(1, db.cycleDao().getCyclesOnce().size)
        } finally {
            db.close()
        }
    }

    @Test
    fun `cycle alarm scheduler computes interval weekday triggers and builds notification actions`() {
        val app = ApplicationProvider.getApplicationContext<Application>()
        Shadows.shadowOf(app).grantPermissions(Manifest.permission.POST_NOTIFICATIONS)

        val today = DateHelper.toEpochDay(2026, 5, 11) // Monday
        val nowBefore9 = CycleAlarmScheduler.localMillisForEpochDay(today, 8, 0)

        val intervalCycle = CycleTaskEntity(
            id = 7L,
            name = "Lavar almohadas",
            intervalDays = 30,
            lastCompletedEpochDay = today - 25,
            reminderEnabled = true,
            reminderHour = 9,
            reminderMinute = 0,
            reminderScheduleType = CycleReminderScheduleType.INTERVAL.name,
            reminderDaysBefore = 1,
            snoozeMinutes = 30,
            createdAtEpochDay = today - 25,
        )
        val expectedIntervalMillis = CycleAlarmScheduler.localMillisForEpochDay(today + 4L, 9, 0)
        assertEquals(
            expectedIntervalMillis,
            CycleAlarmScheduler.computeNextTriggerMillis(intervalCycle, nowBefore9, today),
        )

        // Wednesday bit = 1 shl (3 - 1) = 4
        val weekdayCycle = intervalCycle.copy(
            reminderScheduleType = CycleReminderScheduleType.WEEKDAYS.name,
            reminderWeekdaysMask = 1 shl 2,
        )
        val expectedWednesdayMillis = CycleAlarmScheduler.localMillisForEpochDay(today + 2L, 9, 0)
        assertEquals(
            expectedWednesdayMillis,
            CycleAlarmScheduler.computeNextTriggerMillis(weekdayCycle, nowBefore9, today),
        )

        // Verify Android notification includes both "Marcar hecho" and "Posponer" actions
        CycleAlarmScheduler.showCycleNotification(app, intervalCycle)
        val nm = app.getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager
        val posted = Shadows.shadowOf(nm).allNotifications
        assertTrue(posted.isNotEmpty())
        val actions = posted.last().actions
        assertEquals(2, actions.size)
        assertEquals("Marcar hecho", actions[0].title.toString())
        assertTrue(actions[1].title.toString().startsWith("Posponer"))
    }

    @Test
    fun `onboarding skip create habit and cycle from offline templates across 4 tabs`() {
        composeRule.waitUntil(timeoutMillis = 3_000) {
            composeRule.onAllNodesWithTag("onboarding_skip_button").fetchSemanticsNodes().isNotEmpty() ||
                composeRule.onAllNodesWithTag("empty_create_button").fetchSemanticsNodes().isNotEmpty()
        }

        if (composeRule.onAllNodesWithTag("onboarding_skip_button").fetchSemanticsNodes().isNotEmpty()) {
            composeRule.onNodeWithTag("onboarding_skip_button").performClick()
            composeRule.waitForIdle()
        }

        composeRule.waitUntil(timeoutMillis = 3_000) {
            composeRule.onAllNodesWithTag("empty_create_button").fetchSemanticsNodes().isNotEmpty()
        }
        composeRule.onNodeWithTag("empty_create_button").performClick()
        composeRule.waitUntil(timeoutMillis = 3_000) {
            composeRule.onAllNodesWithTag("templates_row").fetchSemanticsNodes().isNotEmpty()
        }

        // Tap offline habit template and save
        composeRule.onNodeWithTag("templates_row")
            .performScrollToNode(hasTestTag("template_chip_hydration"))
        composeRule.onNodeWithTag("template_chip_hydration").performClick()
        composeRule.waitForIdle()
        composeRule.onNodeWithTag("save_activity_button").performClick()
        composeRule.waitForIdle()

        composeRule.waitUntil(timeoutMillis = 3_000) {
            composeRule.onAllNodesWithTag("save_activity_button").fetchSemanticsNodes().isEmpty() &&
                composeRule.onAllNodesWithText("Tomar 8 vasos de agua").fetchSemanticsNodes().isNotEmpty()
        }
        composeRule.onNodeWithText("Tomar 8 vasos de agua").assertIsDisplayed()

        // Switch 3 Hoy views
        composeRule.onNodeWithTag("hoy_view_weekly").performClick()
        composeRule.waitForIdle()
        composeRule.onNodeWithTag("hoy_view_monthly").performClick()
        composeRule.waitForIdle()
        composeRule.onNodeWithTag("hoy_view_heatmap").performClick()
        composeRule.waitForIdle()

        // Navigate to Ciclos, create cycle from offline template, and reset it
        composeRule.onNodeWithTag("nav_ciclos").performClick()
        composeRule.waitUntil(timeoutMillis = 3_000) {
            composeRule.onAllNodesWithTag("empty_create_cycle_button").fetchSemanticsNodes().isNotEmpty()
        }
        composeRule.onNodeWithTag("empty_create_cycle_button").performClick()
        composeRule.waitUntil(timeoutMillis = 3_000) {
            composeRule.onAllNodesWithTag("cycle_templates_row").fetchSemanticsNodes().isNotEmpty()
        }
        composeRule.onNodeWithTag("cycle_template_bed").performClick()
        composeRule.waitForIdle()
        composeRule.onNodeWithTag("save_cycle_button").performClick()
        composeRule.waitUntil(timeoutMillis = 3_000) {
            composeRule.onAllNodesWithTag("save_cycle_button").fetchSemanticsNodes().isEmpty() &&
                composeRule.onAllNodesWithText("Cambiar sábanas").fetchSemanticsNodes().isNotEmpty()
        }
        composeRule.onNodeWithText("Cambiar sábanas").assertIsDisplayed()
        composeRule.onNodeWithText("Vence en 14 días").assertIsDisplayed()

        // Navigate to Progreso & Ajustes
        composeRule.onNodeWithTag("nav_progreso").performClick()
        composeRule.waitForIdle()
        composeRule.onNodeWithTag("heatmap_canvas").assertIsDisplayed()
        composeRule.onNodeWithTag("share_progress_image_button")
            .performScrollTo()
            .assertIsDisplayed()

        composeRule.onNodeWithTag("nav_ajustes").performClick()
        composeRule.waitForIdle()
        composeRule.onNodeWithText("Apariencia y ajustes").assertIsDisplayed()
        composeRule.onNodeWithTag("color_style_monochrome").assertIsDisplayed()
    }
}
