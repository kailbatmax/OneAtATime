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
import androidx.compose.ui.test.performScrollToIndex
import androidx.compose.ui.test.performScrollToNode
import androidx.room.Room
import androidx.test.core.app.ApplicationProvider
import com.example.data.backup.BackupSerializer
import com.example.data.local.AppDatabase
import com.example.data.local.CycleReminderScheduleType
import com.example.data.local.CycleTaskEntity
import com.example.data.local.HabitMode
import com.example.data.preferences.BackgroundPattern
import com.example.data.preferences.CardSkin
import com.example.data.preferences.ThemePreferencesRepository
import com.example.data.repository.CycleRepository
import com.example.data.repository.HabitCalendarRepository
import com.example.notifications.CycleAlarmScheduler
import com.example.ui.HeatmapCellData
import com.example.util.DateHelper
import com.example.util.SummaryImageExporter
import com.example.util.YearMonthKey
import kotlinx.coroutines.flow.first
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
        assertTrue(DateHelper.shortMonthAbbrev(monday).isNotBlank())
    }

    @Test
    fun `room repository supports counter habits archiving cycles and json backup`() = runBlocking {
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

            // Archive gym habit -> hidden from widget rows while preserving completion data
            val gymEntity = db.habitDao().getCalendarsOnce().first { it.id == gymId }
            habitRepo.setCalendarArchived(gymEntity, archived = true)
            assertEquals(1, habitRepo.getWidgetRowsOnce(today).size)

            // Archive and restore cycle
            val archivedCycle = cycleRepo.setCycleArchived(cycle, archived = true)
            assertTrue(archivedCycle.isArchived)
            val restoredCycle = cycleRepo.setCycleArchived(archivedCycle, archived = false)
            assertFalse(restoredCycle.isArchived)

            val resetCycle = cycleRepo.completeCycleToday(cycle.id, today)
            assertNotNull(resetCycle)
            assertEquals(today, resetCycle!!.lastCompletedEpochDay)
            assertEquals(1, resetCycle.completedCount)

            // Export and import JSON backup including archived status and cycles
            val backupJson = habitRepo.exportBackupJson()
            val decoded = BackupSerializer.deserialize(backupJson)
            assertEquals(2, decoded.calendars.size)
            assertTrue(decoded.calendars.first { it.name == "Ir al gym" }.isArchived)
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
    fun `theme preferences store ui scale waves pattern card skin opacity and hint flags`() = runBlocking {
        val context = ApplicationProvider.getApplicationContext<Context>()
        val prefsRepo = ThemePreferencesRepository(context)
        prefsRepo.setUiScale(0.92f)
        prefsRepo.setBackgroundPattern(BackgroundPattern.WAVES)
        prefsRepo.setCardSkin(CardSkin.NEON_AMOLED)
        prefsRepo.setSurfaceOpacity(0.65f)
        prefsRepo.setHasSeenCiclosHint(true)
        prefsRepo.setHasSeenProgresoHint(true)

        val current = prefsRepo.preferencesFlow.first()
        assertEquals(0.92f, current.uiScale, 0.001f)
        assertEquals(BackgroundPattern.WAVES, current.backgroundPattern)
        assertEquals(CardSkin.NEON_AMOLED, current.cardSkin)
        assertEquals(0.65f, current.surfaceOpacity, 0.001f)
        assertTrue(current.hasSeenCiclosHint)
        assertTrue(current.hasSeenProgresoHint)
    }

    @Test
    fun `heatmap month runs omit narrow leading duplicate december column`() {
        // 52 weeks starting 2025-12-22 (Mon) -> only 2 weeks in Dec 2025, ending in Dec 2026
        val start = DateHelper.toEpochDay(2025, 12, 22)
        val weeks = (0L..51L).map { w ->
            val ws = start + w * 7L
            (0L..6L).map { d ->
                HeatmapCellData(
                    epochDay = ws + d,
                    completedCalendars = emptyList(),
                    totalRatioSum = 0f,
                    weeklyGoalsMetInWeek = 0,
                )
            }
        }
        val runs = SummaryImageExporter.computeVisibleMonthRuns(weeks)
        assertTrue(runs.isNotEmpty())
        assertEquals(1, runs.first().month) // Starts cleanly on Jan, not duplicate Dec
        assertEquals(12, runs.last().month) // Ends on Dec
        assertEquals(1, runs.count { it.month == 12 })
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
    fun `onboarding skip create habit with live preview progressive disclosure and polished 4 tabs`() {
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
        composeRule.onNodeWithText("Hábitos").assertIsDisplayed()
        composeRule.onNodeWithTag("empty_create_button").performClick()
        composeRule.waitUntil(timeoutMillis = 3_000) {
            composeRule.onAllNodesWithTag("templates_row").fetchSemanticsNodes().isNotEmpty()
        }

        // Pinned live preview card, directly visible "¿Cómo lo mides?" & "Meta semanal" M3 slider, and "Más opciones"
        composeRule.onNodeWithTag("activity_live_preview").assertIsDisplayed()
        composeRule.onNodeWithText("¿Cómo lo mides?").performScrollTo().assertIsDisplayed()
        composeRule.onNodeWithTag("mode_simple_btn").performScrollTo().assertIsDisplayed()
        composeRule.onNodeWithTag("mode_counter_btn").performScrollTo().assertIsDisplayed()
        composeRule.onNodeWithTag("weekly_goal_slider").performScrollTo().assertIsDisplayed()
        composeRule.onNodeWithTag("weekly_goal_counter").assertIsDisplayed()
        composeRule.onNodeWithTag("more_options_toggle").performScrollTo().performClick()
        composeRule.waitUntil(timeoutMillis = 3_000) {
            composeRule.onAllNodesWithTag("activity_subtitle_input").fetchSemanticsNodes().isNotEmpty()
        }
        composeRule.onNodeWithTag("activity_subtitle_input").performScrollTo().assertIsDisplayed()
        composeRule.onNodeWithText("Nota corta (opcional)...").assertIsDisplayed()
        // Live preview remains pinned and visible even after scrolling down
        composeRule.onNodeWithTag("activity_live_preview").assertIsDisplayed()

        // Tap offline habit template and save
        composeRule.onNodeWithTag("templates_row")
            .performScrollTo()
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

        // Navigate to Ciclos, dismiss contextual hint, create cycle from offline template
        composeRule.onNodeWithTag("nav_ciclos").performClick()
        composeRule.waitUntil(timeoutMillis = 3_000) {
            composeRule.onAllNodesWithTag("empty_create_cycle_button").fetchSemanticsNodes().isNotEmpty()
        }
        if (composeRule.onAllNodesWithTag("dismiss_ciclos_hint").fetchSemanticsNodes().isNotEmpty()) {
            composeRule.onNodeWithTag("dismiss_ciclos_hint").performClick()
            composeRule.waitForIdle()
        }
        composeRule.onNodeWithTag("empty_create_cycle_button").performClick()
        composeRule.waitUntil(timeoutMillis = 3_000) {
            composeRule.onAllNodesWithTag("cycle_templates_row").fetchSemanticsNodes().isNotEmpty()
        }
        composeRule.onNodeWithTag("cycle_live_preview").assertIsDisplayed()
        composeRule.onNodeWithTag("cycle_more_options_toggle").performScrollTo().performClick()
        composeRule.waitUntil(timeoutMillis = 3_000) {
            composeRule.onAllNodesWithTag("cycle_subtitle_input").fetchSemanticsNodes().isNotEmpty()
        }
        composeRule.onNodeWithTag("cycle_subtitle_input").performScrollTo().assertIsDisplayed()
        // Cycle live preview remains pinned while scrolled down
        composeRule.onNodeWithTag("cycle_live_preview").assertIsDisplayed()
        composeRule.onNodeWithTag("cycle_templates_row").performScrollTo()
        composeRule.onNodeWithTag("cycle_template_bed").performClick()
        composeRule.waitForIdle()
        composeRule.onNodeWithTag("save_cycle_button").performClick()
        composeRule.waitUntil(timeoutMillis = 3_000) {
            composeRule.onAllNodesWithTag("save_cycle_button").fetchSemanticsNodes().isEmpty() &&
                composeRule.onAllNodesWithText("Cambiar sábanas").fetchSemanticsNodes().isNotEmpty()
        }
        composeRule.onNodeWithText("Cambiar sábanas").assertIsDisplayed()
        composeRule.onNodeWithText("Vence en 14 días").assertIsDisplayed()
        composeRule.onNodeWithText("14d").assertIsDisplayed()

        // Test Ciclos pill filters (Todos · Próximos · Vencidos)
        composeRule.onNodeWithTag("ciclos_filter_upcoming").performClick()
        composeRule.waitForIdle()
        composeRule.onNodeWithText("Cambiar sábanas").assertIsDisplayed()
        composeRule.onNodeWithTag("ciclos_filter_overdue").performClick()
        composeRule.waitForIdle()
        composeRule.onNodeWithTag("ciclos_filtered_empty").assertIsDisplayed()
        composeRule.onNodeWithTag("ciclos_filter_all").performClick()
        composeRule.waitForIdle()
        composeRule.onNodeWithText("Cambiar sábanas").assertIsDisplayed()

        // Navigate to Progreso -> verify "Constancia" & dismissible hint
        composeRule.onNodeWithTag("nav_progreso").performClick()
        composeRule.waitForIdle()
        if (composeRule.onAllNodesWithTag("dismiss_progreso_hint").fetchSemanticsNodes().isNotEmpty()) {
            composeRule.onNodeWithTag("dismiss_progreso_hint").performClick()
            composeRule.waitForIdle()
        }
        composeRule.onNodeWithText("Constancia").assertIsDisplayed()
        composeRule.onNodeWithTag("heatmap_canvas").assertIsDisplayed()
        composeRule.onNodeWithTag("share_progress_image_button")
            .performScrollTo()
            .assertIsDisplayed()

        // Navigate to Ajustes -> verify Dinámico, Escala de interfaz, Ondas, Elementos archivados, Explorar con datos de prueba
        composeRule.onNodeWithTag("nav_ajustes").performClick()
        composeRule.waitForIdle()
        composeRule.onNodeWithText("Apariencia y ajustes").assertIsDisplayed()
        composeRule.onNodeWithText("Dinámico").assertIsDisplayed()
        composeRule.onNodeWithTag("settings_list").performScrollToNode(hasTestTag("outlines_switch"))
        composeRule.onNodeWithTag("ui_scale_compact").performClick()
        composeRule.waitUntil(timeoutMillis = 3_000) {
            composeRule.onAllNodesWithText("92%").fetchSemanticsNodes().isNotEmpty()
        }
        composeRule.onNodeWithTag("settings_list").performScrollToNode(hasTestTag("surface_opacity_slider"))
        composeRule.onNodeWithTag("card_skin_glass").assertIsDisplayed()
        composeRule.onNodeWithTag("card_skin_neon_amoled").assertIsDisplayed()
        composeRule.onNodeWithTag("surface_opacity_slider").assertIsDisplayed()
        composeRule.onNodeWithTag("settings_list").performScrollToNode(hasTestTag("greeting_switch"))
        composeRule.onNodeWithTag("pattern_waves").assertIsDisplayed()
        composeRule.onNodeWithTag("settings_list").performScrollToNode(hasTestTag("archived_items_button"))
        composeRule.onNodeWithTag("archived_items_button").assertIsDisplayed()
        composeRule.onNodeWithTag("settings_list").performScrollToNode(hasTestTag("settings_clear_all_button"))
        composeRule.onNodeWithTag("demo_mode_button").performClick()
        composeRule.waitForIdle()
        composeRule.onNodeWithTag("settings_list").performScrollToIndex(0)
        composeRule.waitUntil(timeoutMillis = 3_000) {
            composeRule.onAllNodesWithTag("exit_demo_banner_btn").fetchSemanticsNodes().isNotEmpty()
        }
        composeRule.onNodeWithTag("exit_demo_banner_btn").assertIsDisplayed().performClick()
        composeRule.waitForIdle()
    }
}
