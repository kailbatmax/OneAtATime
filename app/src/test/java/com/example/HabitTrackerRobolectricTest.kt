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
import androidx.compose.ui.test.performTextReplacement
import com.example.data.preferences.AppLanguage
import com.example.data.preferences.AppLauncherIcon
import com.example.data.preferences.AppearancePreferences
import com.example.data.preferences.BackgroundPattern
import com.example.data.preferences.CardSkin
import com.example.data.preferences.ColorStyle
import com.example.data.preferences.ThemeMode
import com.example.data.preferences.ThemePreferencesRepository
import com.example.data.repository.CycleRepository
import com.example.data.repository.HabitCalendarRepository
import com.example.notifications.CycleAlarmScheduler
import com.example.notifications.WeeklySummaryScheduler
import com.example.ui.HeatmapCellData
import com.example.ui.YearRewindSummary
import com.example.util.DateHelper
import com.example.util.SummaryImageExporter
import com.example.util.YearMonthKey
import com.example.widget.CycleWidgetUndoSnapshot
import com.example.widget.HabitWidgetUndoSnapshot
import com.example.widget.WidgetThemeResolver
import com.example.widget.WidgetUndoStore
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.runBlocking
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.Shadows
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [36], qualifiers = "es")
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

        assertTrue(DateHelper.fullWeekdayName(1).isNotBlank())
        assertTrue(DateHelper.fullWeekdayName(7).isNotBlank())
        val weekRange = DateHelper.formatWeekRange(monday)
        assertTrue(weekRange.isNotBlank())
        assertTrue(weekRange.contains("–") || weekRange.contains("-"))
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

            // Save daily note & verify persistence + backup roundtrip
            habitRepo.saveDailyNote(today, "Día muy productivo cumpliendo hábitos")
            val notesMap = habitRepo.dailyNotesFlow.first()
            assertEquals("Día muy productivo cumpliendo hábitos", notesMap[today])

            // Export and import JSON backup v2 including archived status, cycles, and daily notes
            val backupJson = habitRepo.exportBackupJson()
            assertTrue(backupJson.contains("\"backupVersion\": 2"))
            assertTrue(backupJson.contains("\"habits\""))
            assertTrue(backupJson.contains("\"habitLogs\""))
            assertTrue(backupJson.contains("\"date\": \"${DateHelper.toIsoDate(today)}\""))

            val decoded = BackupSerializer.deserialize(backupJson)
            assertEquals(2, decoded.calendars.size)
            assertTrue(decoded.calendars.first { it.name == "Ir al gym" }.isArchived)
            assertEquals(1, decoded.cycles.size)
            assertEquals(1, decoded.dailyNotes.size)
            assertEquals("Día muy productivo cumpliendo hábitos", decoded.dailyNotes.first().note)

            // Backward compatibility: legacy v3 ("calendars"/"completions") still imports cleanly
            val legacyJson = """
                {
                  "version": 3,
                  "exportedAtMillis": 1700000000000,
                  "calendars": [
                    {
                      "oldId": 99,
                      "name": "Legado",
                      "iconKey": "book",
                      "colorIndex": 2,
                      "weeklyGoalDays": 3,
                      "createdAtEpochDay": $today
                    }
                  ],
                  "completions": [
                    {
                      "calendarOldId": 99,
                      "epochDay": $today,
                      "countValue": 1
                    }
                  ],
                  "cycles": [],
                  "dailyNotes": []
                }
            """.trimIndent()
            val legacyDecoded = BackupSerializer.deserialize(legacyJson)
            assertEquals(1, legacyDecoded.calendars.size)
            assertEquals("Legado", legacyDecoded.calendars.first().name)
            assertEquals(1, legacyDecoded.completions.size)

            habitRepo.clearAllData()
            assertEquals(0, db.habitDao().getCalendarsOnce().size)
            assertEquals(0, db.cycleDao().getCyclesOnce().size)
            assertTrue(habitRepo.dailyNotesFlow.first().isEmpty())

            val restoredCount = habitRepo.importBackupJson(backupJson)
            assertEquals(3, restoredCount)
            assertEquals(2, db.habitDao().getCalendarsOnce().size)
            assertEquals(1, db.cycleDao().getCyclesOnce().size)
            assertEquals("Día muy productivo cumpliendo hábitos", habitRepo.dailyNotesFlow.first()[today])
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
        prefsRepo.setAppLauncherIcon(AppLauncherIcon.NEON)
        prefsRepo.setPureWhiteGlass(true)
        prefsRepo.setWeeklySummaryEnabled(true)
        prefsRepo.setPatternIntensity(0.75f)
        prefsRepo.setHeatmapVisibleWeeks(26)

        val current = prefsRepo.preferencesFlow.first()
        assertEquals(0.92f, current.uiScale, 0.001f)
        assertEquals(BackgroundPattern.WAVES, current.backgroundPattern)
        assertEquals(CardSkin.NEON_AMOLED, current.cardSkin)
        assertEquals(0.65f, current.surfaceOpacity, 0.001f)
        assertTrue(current.hasSeenCiclosHint)
        assertTrue(current.hasSeenProgresoHint)
        assertEquals(AppLauncherIcon.NEON, current.appLauncherIcon)
        assertTrue(current.pureWhiteGlass)
        assertTrue(current.weeklySummaryEnabled)
        assertEquals(0.75f, current.patternIntensity, 0.001f)
        assertEquals(26, current.heatmapVisibleWeeks)

        assertEquals(12, BackgroundPattern.entries.size)
        listOf(
            BackgroundPattern.HEXAGONS,
            BackgroundPattern.BOTANICAL,
            BackgroundPattern.SHAPES,
            BackgroundPattern.RANDOM,
        ).forEach { pattern ->
            prefsRepo.setBackgroundPattern(pattern)
            assertEquals(pattern, prefsRepo.preferencesFlow.first().backgroundPattern)
        }

        prefsRepo.setSurfaceOpacity(0.15f)
        assertEquals(0.15f, prefsRepo.preferencesFlow.first().surfaceOpacity, 0.001f)

        prefsRepo.setHasSeenGuidedTour(true)
        prefsRepo.setAppLanguage(AppLanguage.EN)
        prefsRepo.setWidgetBgOpacity(0.8f)
        prefsRepo.setWidgetShowOutlines(false)
        prefsRepo.setWidgetAccentOverride(3)
        val updated = prefsRepo.preferencesFlow.first()
        assertTrue(updated.hasSeenGuidedTour)
        assertEquals(AppLanguage.EN, updated.appLanguage)
        assertEquals(0.8f, updated.widgetBgOpacity, 0.001f)
        assertFalse(updated.widgetShowOutlines)
        assertEquals(3, updated.widgetAccentOverride)
    }

    @Test
    fun `widget theme resolver produces high contrast light palette and honors overrides`() {
        val context = ApplicationProvider.getApplicationContext<Context>()
        val lightPrefs = AppearancePreferences(
            themeMode = ThemeMode.LIGHT,
            colorStyle = ColorStyle.MONOCHROME,
            widgetBgOpacity = 0.96f,
            widgetShowOutlines = true,
            widgetAccentOverride = -1,
        )
        val lightPalette = WidgetThemeResolver.resolve(context, lightPrefs)
        assertFalse(lightPalette.isDark)
        assertTrue(lightPalette.showOutlines)
        assertEquals(androidx.compose.ui.graphics.Color(0xFF0F172A), lightPalette.onSurface.getColor(context))

        val darkAmoledPrefs = AppearancePreferences(
            themeMode = ThemeMode.DARK,
            pureBlack = true,
            widgetBgOpacity = 1f,
            widgetShowOutlines = false,
            widgetAccentOverride = 0,
        )
        val darkPalette = WidgetThemeResolver.resolve(context, darkAmoledPrefs)
        assertTrue(darkPalette.isDark)
        assertFalse(darkPalette.showOutlines)
        assertEquals(androidx.compose.ui.graphics.Color(0xFF000000), darkPalette.background.getColor(context))

        val enCtx = WidgetThemeResolver.localizedContext(context, AppLanguage.EN)
        assertEquals("Habits", enCtx.getString(R.string.nav_habits))
        assertEquals("Cycles", enCtx.getString(R.string.nav_cycles))
        assertEquals("Progress", enCtx.getString(R.string.nav_progress))
        assertEquals("Settings", enCtx.getString(R.string.nav_settings))
    }

    @Test
    fun `reordering habits and cycles and cycle undo snapshot restore cleanly`() = runBlocking {
        val context = ApplicationProvider.getApplicationContext<Context>()
        val db = Room.inMemoryDatabaseBuilder(context, AppDatabase::class.java)
            .allowMainThreadQueries()
            .build()
        try {
            val habitRepo = HabitCalendarRepository(db.habitDao(), db.cycleDao())
            val cycleRepo = CycleRepository(db.cycleDao())
            val today = DateHelper.todayEpochDay()

            val h1 = habitRepo.createCalendar("Primero", "", "fitness", null, 0, 3)
            val h2 = habitRepo.createCalendar("Segundo", "", "book", null, 1, 5)
            habitRepo.moveCalendar(h2, -1)
            val orderedHabits = db.habitDao().getCalendarsOnce()
            assertEquals(listOf(h2, h1), orderedHabits.map { it.id })

            val c1 = cycleRepo.createCycle("Sábanas", intervalDays = 14, lastCompletedEpochDay = today - 10)
            val c2 = cycleRepo.createCycle("Almohadas", intervalDays = 30, lastCompletedEpochDay = today - 20)
            cycleRepo.moveCycle(c2.id, -1)
            val orderedCycles = db.cycleDao().getCyclesOnce()
            assertEquals(listOf(c2.id, c1.id), orderedCycles.map { it.id })

            val updated = cycleRepo.completeCycleToday(c1.id, today)
            assertNotNull(updated)
            assertEquals(today, updated!!.lastCompletedEpochDay)
            assertEquals(1, updated.completedCount)

            val restored = cycleRepo.restoreCycleSnapshot(c1)
            assertNotNull(restored)
            assertEquals(today - 10, restored!!.lastCompletedEpochDay)
            assertEquals(0, restored.completedCount)
        } finally {
            db.close()
        }
    }

    @Test
    fun `widget undo store and weekly summary copy variants work correctly`() {
        val context = ApplicationProvider.getApplicationContext<Context>()
        WidgetUndoStore.clearHabitUndo(context)
        WidgetUndoStore.clearCycleUndo(context)
        assertNull(WidgetUndoStore.getHabitUndo(context))
        assertNull(WidgetUndoStore.getCycleUndo(context))

        val habitSnap = HabitWidgetUndoSnapshot(calendarId = 4L, epochDay = 20_000L, hadRow = true, previousCount = 3)
        WidgetUndoStore.saveHabitUndo(context, habitSnap)
        assertEquals(habitSnap, WidgetUndoStore.getHabitUndo(context))
        WidgetUndoStore.clearHabitUndo(context)
        assertNull(WidgetUndoStore.getHabitUndo(context))

        val cycleSnap = CycleWidgetUndoSnapshot(cycleId = 9L, previousLastCompletedEpochDay = 19_990L, previousCompletedCount = 2)
        WidgetUndoStore.saveCycleUndo(context, cycleSnap)
        assertEquals(cycleSnap, WidgetUndoStore.getCycleUndo(context))
        WidgetUndoStore.clearCycleUndo(context)
        assertNull(WidgetUndoStore.getCycleUndo(context))

        val highWeek = WeeklySummaryScheduler.buildWeeklySummaryCopy(18, 3, "Gym", 6)
        assertTrue(highWeek.title.contains("impecable"))
        assertTrue(highWeek.body.contains("18"))
        assertTrue(highWeek.body.contains("Gym"))

        val lowWeek = WeeklySummaryScheduler.buildWeeklySummaryCopy(0, 2, null, 0)
        assertTrue(lowWeek.title.contains("tranquila"))

        // Verify shortcuts XML resource and adaptive monochrome launcher icon exist
        val shortcutsResId = context.resources.getIdentifier("shortcuts", "xml", context.packageName)
        assertTrue(shortcutsResId != 0)
        val monoIconResId = context.resources.getIdentifier("ic_launcher_monochrome", "drawable", context.packageName)
        assertTrue(monoIconResId != 0)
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

        // Verify demo notification posts cleanly with interactive actions
        assertTrue(CycleAlarmScheduler.showDemoCycleNotification(app))
        val afterDemo = Shadows.shadowOf(nm).allNotifications
        assertTrue(afterDemo.size >= 2)
        val demoActions = afterDemo.last().actions
        assertEquals(2, demoActions.size)
        assertEquals("Marcar hecho", demoActions[0].title.toString())
        assertTrue(demoActions[1].title.toString().startsWith("Posponer"))

        // Verify Rewind share bitmap uses vertical 9:16 Instagram Stories dimensions
        val rewindSample = YearRewindSummary(
            year = 2026,
            totalCompletions = 184,
            activeDaysCount = 120,
            topHabitName = "Ir al gym",
            topHabitEmoji = "🏋️",
            topHabitIconKey = "fitness",
            topHabitColorIndex = 0,
            topHabitCount = 72,
            bestStreakDays = 21,
            bestMonthName = "Octubre",
            bestMonthCount = 28,
            weeklyGoalsMetTotal = 34,
            bestWeekdayName = "Lunes",
            bestWeekdayCount = 31,
            consistencyPercent = 76,
            miniGridIntensities = List(52) { (it % 4) / 3f },
        )
        val storiesBmp = SummaryImageExporter.renderRewindBitmap(
            rewind = rewindSample,
            cardIndex = 0,
            isDark = true,
            primaryArgb = 0xFF34D399.toInt(),
        )
        assertEquals(1080, storiesBmp.width)
        assertEquals(1920, storiesBmp.height)
    }

    @Test
    fun `onboarding skip create habit with live preview progressive disclosure and polished 4 tabs`() {
        composeRule.waitUntil(timeoutMillis = 3_000) {
            composeRule.onAllNodesWithTag("onboarding_skip_button").fetchSemanticsNodes().isNotEmpty() ||
                composeRule.onAllNodesWithTag("empty_create_button").fetchSemanticsNodes().isNotEmpty()
        }

        if (composeRule.onAllNodesWithTag("onboarding_skip_button").fetchSemanticsNodes().isNotEmpty()) {
            composeRule.onNodeWithTag("onboarding_brand_badge").assertIsDisplayed()
            composeRule.onNodeWithTag("onboarding_trial_check_button").performScrollTo().assertIsDisplayed().performClick()
            composeRule.waitForIdle()
            composeRule.onNodeWithText("¡Así de fácil!").assertIsDisplayed()
            composeRule.onNodeWithTag("onboarding_skip_button").performClick()
            composeRule.waitForIdle()
        }

        // Dismiss auto-started interactive guided tour
        composeRule.waitUntil(timeoutMillis = 3_000) {
            composeRule.onAllNodesWithTag("tour_skip_button").fetchSemanticsNodes().isNotEmpty() ||
                composeRule.onAllNodesWithTag("empty_create_button").fetchSemanticsNodes().isNotEmpty()
        }
        if (composeRule.onAllNodesWithTag("tour_skip_button").fetchSemanticsNodes().isNotEmpty()) {
            composeRule.onNodeWithTag("tour_card").assertIsDisplayed()
            composeRule.onNodeWithTag("tour_skip_button").performClick()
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

        // Tap offline habit template, verify unsaved-changes confirmation on Cancel, keep editing, then save
        composeRule.onNodeWithTag("templates_row")
            .performScrollTo()
            .performScrollToNode(hasTestTag("template_chip_hydration"))
        composeRule.onNodeWithTag("template_chip_hydration").performClick()
        composeRule.waitForIdle()
        composeRule.onNodeWithTag("cancel_activity_button").performClick()
        composeRule.waitUntil(timeoutMillis = 3_000) {
            composeRule.onAllNodesWithTag("discard_changes_dialog").fetchSemanticsNodes().isNotEmpty()
        }
        composeRule.onNodeWithTag("discard_keep_editing_btn").performClick()
        composeRule.waitForIdle()
        composeRule.onNodeWithTag("save_activity_button").performClick()
        composeRule.waitForIdle()

        composeRule.waitUntil(timeoutMillis = 3_000) {
            composeRule.onAllNodesWithTag("save_activity_button").fetchSemanticsNodes().isEmpty() &&
                composeRule.onAllNodesWithText("Tomar 8 vasos de agua").fetchSemanticsNodes().isNotEmpty()
        }
        composeRule.onNodeWithText("Tomar 8 vasos de agua").assertIsDisplayed()

        // Switch 3 Hoy views and verify weekly navigation header
        composeRule.onNodeWithTag("hoy_view_weekly").performClick()
        composeRule.waitForIdle()
        composeRule.onNodeWithTag("week_title_button").assertIsDisplayed()
        composeRule.onNodeWithTag("prev_week_button").assertIsDisplayed()
        composeRule.onNodeWithTag("next_week_button").assertIsDisplayed()
        composeRule.onNodeWithTag("hoy_view_monthly").performClick()
        composeRule.waitForIdle()
        composeRule.onNodeWithTag("hoy_view_heatmap").performClick()
        composeRule.waitForIdle()

        // Test Daily Note card and discreet archived button in Hábitos
        composeRule.onNodeWithTag("hoy_list").performScrollToNode(hasTestTag("hoy_archived_button"))
        composeRule.waitForIdle()
        composeRule.onNodeWithTag("daily_note_card").assertIsDisplayed()
        composeRule.onNodeWithTag("hoy_archived_button").assertIsDisplayed()
        composeRule.onNodeWithTag("daily_note_toggle_btn").performClick()
        composeRule.waitUntil(timeoutMillis = 3_000) {
            composeRule.onAllNodesWithTag("daily_note_input").fetchSemanticsNodes().isNotEmpty()
        }
        composeRule.onNodeWithTag("hoy_list").performScrollToNode(hasTestTag("hoy_archived_button"))
        composeRule.onNodeWithTag("daily_note_input").performTextReplacement("Excelente arranque de día")
        composeRule.onNodeWithTag("hoy_list").performScrollToNode(hasTestTag("hoy_archived_button"))
        composeRule.onNodeWithTag("daily_note_save_btn").performClick()
        composeRule.waitUntil(timeoutMillis = 3_000) {
            composeRule.onAllNodesWithText("Excelente arranque de día").fetchSemanticsNodes().isNotEmpty()
        }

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
        composeRule.onNodeWithTag("ciclos_archived_button").performScrollTo().assertIsDisplayed()

        // Navigate to Progreso -> verify Year Dropdown, Rewind dialog, & "Constancia"
        composeRule.onNodeWithTag("nav_progreso").performClick()
        composeRule.waitForIdle()
        if (composeRule.onAllNodesWithTag("dismiss_progreso_hint").fetchSemanticsNodes().isNotEmpty()) {
            composeRule.onNodeWithTag("dismiss_progreso_hint").performClick()
            composeRule.waitForIdle()
        }
        val currentYear = DateHelper.currentYearMonth().year
        composeRule.onNodeWithTag("prev_year_button").assertIsDisplayed()
        composeRule.onNodeWithTag("next_year_button").assertIsDisplayed()
        composeRule.onNodeWithTag("year_dropdown_button").assertIsDisplayed().performClick()
        composeRule.waitUntil(timeoutMillis = 3_000) {
            composeRule.onAllNodesWithTag("year_chip_${currentYear - 1}").fetchSemanticsNodes().isNotEmpty()
        }
        composeRule.onNodeWithTag("year_chip_${currentYear - 1}").performClick()
        composeRule.waitForIdle()
        composeRule.onNodeWithTag("year_dropdown_button").performClick()
        composeRule.waitUntil(timeoutMillis = 3_000) {
            composeRule.onAllNodesWithTag("year_chip_$currentYear").fetchSemanticsNodes().isNotEmpty()
        }
        composeRule.onNodeWithTag("year_chip_$currentYear").performClick()
        composeRule.waitForIdle()
        composeRule.onNodeWithTag("open_rewind_button").assertIsDisplayed().performClick()
        composeRule.waitUntil(timeoutMillis = 3_000) {
            composeRule.onAllNodesWithTag("rewind_pager").fetchSemanticsNodes().isNotEmpty()
        }
        composeRule.onNodeWithTag("rewind_prev_year_button").assertIsDisplayed()
        composeRule.onNodeWithTag("rewind_next_year_button").assertIsDisplayed()
        composeRule.onNodeWithTag("share_rewind_card_button").assertIsDisplayed()
        composeRule.onNodeWithTag("close_rewind_button").performClick()
        composeRule.waitUntil(timeoutMillis = 3_000) {
            composeRule.onAllNodesWithTag("rewind_pager").fetchSemanticsNodes().isEmpty()
        }

        composeRule.onNodeWithText("Constancia").assertIsDisplayed()
        composeRule.onNodeWithTag("heatmap_visible_weeks_label").assertIsDisplayed()
        composeRule.onNodeWithTag("heatmap_weeks_26").performScrollTo().performClick()
        composeRule.waitForIdle()
        composeRule.onNodeWithTag("heatmap_canvas").assertIsDisplayed()
        composeRule.onNodeWithTag("share_progress_image_button")
            .performScrollTo()
            .assertIsDisplayed()

        // Navigate to Ajustes -> verify search bar, collapsible accordions, contextual theme toggles, Demo notification
        composeRule.onNodeWithTag("nav_ajustes").performClick()
        composeRule.waitForIdle()
        composeRule.onNodeWithText("Apariencia y ajustes").assertIsDisplayed()
        composeRule.onNodeWithTag("settings_search_input").assertIsDisplayed()
        composeRule.onNodeWithTag("bottom_nav_gradient_scrim").assertExists()

        // Accordion 1 (Tema y colores) starts expanded
        composeRule.onNodeWithText("Dinámico").assertIsDisplayed()
        composeRule.onNodeWithTag("theme_mode_light").performClick()
        composeRule.waitForIdle()
        composeRule.onNodeWithTag("settings_list").performScrollToNode(hasTestTag("app_icon_classic"))
        composeRule.onNodeWithTag("pure_white_glass_switch").assertIsDisplayed()
        assertTrue(composeRule.onAllNodesWithTag("pure_black_switch").fetchSemanticsNodes().isEmpty())

        composeRule.onNodeWithTag("settings_list").performScrollToIndex(0)
        composeRule.onNodeWithTag("theme_mode_dark").performClick()
        composeRule.waitForIdle()
        composeRule.onNodeWithTag("settings_list").performScrollToNode(hasTestTag("app_icon_classic"))
        composeRule.onNodeWithTag("pure_black_switch").assertIsDisplayed()
        assertTrue(composeRule.onAllNodesWithTag("pure_white_glass_switch").fetchSemanticsNodes().isEmpty())
        composeRule.onNodeWithTag("settings_list").performScrollToNode(hasTestTag("settings_accordion_escala"))
        composeRule.onNodeWithTag("app_icon_neon").performClick()
        composeRule.waitForIdle()

        // Collapse Tema so lower accordions stay comfortably above bottom pill bar
        composeRule.onNodeWithTag("settings_list").performScrollToNode(hasTestTag("settings_accordion_tema"))
        composeRule.onNodeWithTag("settings_accordion_tema").performClick()
        composeRule.waitForIdle()

        // Expand Accordion 2 (Escala e interfaz)
        composeRule.onNodeWithTag("settings_list").performScrollToNode(hasTestTag("settings_accordion_escala"))
        composeRule.onNodeWithTag("settings_accordion_escala").performClick()
        composeRule.waitUntil(timeoutMillis = 3_000) {
            composeRule.onAllNodesWithTag("ui_scale_compact").fetchSemanticsNodes().isNotEmpty()
        }
        composeRule.onNodeWithTag("settings_list").performScrollToNode(hasTestTag("greeting_switch"))
        composeRule.onNodeWithTag("ui_scale_compact").performClick()
        composeRule.waitUntil(timeoutMillis = 3_000) {
            composeRule.onAllNodesWithText("92%").fetchSemanticsNodes().isNotEmpty()
        }
        composeRule.onNodeWithTag("settings_list").performScrollToNode(hasTestTag("language_en"))
        composeRule.onNodeWithTag("language_system").assertIsDisplayed()
        composeRule.onNodeWithTag("language_es").assertIsDisplayed()
        composeRule.onNodeWithTag("language_en").assertIsDisplayed()
        composeRule.onNodeWithTag("settings_list").performScrollToNode(hasTestTag("start_guided_tour_button"))
        composeRule.onNodeWithTag("start_guided_tour_button").assertIsDisplayed()
        composeRule.onNodeWithTag("settings_list").performScrollToNode(hasTestTag("settings_accordion_escala"))
        composeRule.onNodeWithTag("settings_accordion_escala").performClick()
        composeRule.waitForIdle()

        // Expand Accordion 3 (Efectos y patrones)
        composeRule.onNodeWithTag("settings_list").performScrollToNode(hasTestTag("settings_accordion_efectos"))
        composeRule.onNodeWithTag("settings_accordion_efectos").performClick()
        composeRule.waitUntil(timeoutMillis = 3_000) {
            composeRule.onAllNodesWithTag("outlines_switch").fetchSemanticsNodes().isNotEmpty()
        }
        composeRule.onNodeWithTag("settings_list").performScrollToNode(hasTestTag("surface_opacity_slider"))
        composeRule.onNodeWithTag("card_skin_glass").assertIsDisplayed()
        composeRule.onNodeWithTag("card_skin_neon_amoled").performClick()
        composeRule.waitForIdle()
        composeRule.onNodeWithTag("surface_opacity_slider").assertIsDisplayed()
        composeRule.onNodeWithTag("settings_list").performScrollToNode(hasTestTag("pattern_grid"))
        composeRule.onNodeWithTag("pattern_random").assertIsDisplayed()
        composeRule.onNodeWithTag("settings_list").performScrollToNode(hasTestTag("pattern_mosaic"))
        composeRule.onNodeWithTag("pattern_waves").assertIsDisplayed()
        composeRule.onNodeWithTag("pattern_hexagons").performClick()
        composeRule.waitForIdle()
        composeRule.onNodeWithTag("settings_list").performScrollToNode(hasTestTag("settings_accordion_notificaciones"))
        composeRule.onNodeWithTag("pattern_intensity_slider").assertIsDisplayed()
        composeRule.onNodeWithTag("settings_list").performScrollToNode(hasTestTag("settings_accordion_efectos"))
        composeRule.onNodeWithTag("settings_accordion_efectos").performClick()
        composeRule.waitForIdle()

        // Expand Accordion 5 (Datos y respaldos) and enter Demo Mode
        composeRule.onNodeWithTag("settings_list").performScrollToNode(hasTestTag("settings_accordion_datos"))
        composeRule.onNodeWithTag("settings_accordion_datos").performClick()
        composeRule.waitUntil(timeoutMillis = 3_000) {
            composeRule.onAllNodesWithTag("archived_items_button").fetchSemanticsNodes().isNotEmpty()
        }
        composeRule.onNodeWithTag("settings_list").performScrollToNode(hasTestTag("settings_clear_all_button"))
        composeRule.onNodeWithTag("archived_items_button").assertIsDisplayed()
        composeRule.onNodeWithTag("demo_mode_button").performClick()
        composeRule.waitForIdle()

        // Expand Accordion 4 (Notificaciones y widget) and verify demo notification button appears
        composeRule.onNodeWithTag("settings_list").performScrollToNode(hasTestTag("settings_accordion_notificaciones"))
        composeRule.onNodeWithTag("settings_accordion_notificaciones").performClick()
        composeRule.waitUntil(timeoutMillis = 3_000) {
            composeRule.onAllNodesWithTag("demo_test_notification_button").fetchSemanticsNodes().isNotEmpty()
        }
        composeRule.onNodeWithTag("weekly_summary_switch").assertIsDisplayed()
        composeRule.onNodeWithTag("demo_test_notification_button").assertIsDisplayed()
        composeRule.onNodeWithTag("settings_list").performScrollToNode(hasTestTag("widget_opacity_slider"))
        composeRule.onNodeWithTag("widget_opacity_slider").assertIsDisplayed()
        composeRule.onNodeWithTag("settings_list").performScrollToNode(hasTestTag("widget_outlines_switch"))
        composeRule.onNodeWithTag("widget_outlines_switch").assertIsDisplayed()

        // Expand Accordion 6 (Acerca de) and verify version & GitHub update link
        composeRule.onNodeWithTag("settings_list").performScrollToNode(hasTestTag("settings_accordion_acerca"))
        composeRule.onNodeWithTag("settings_accordion_acerca").performClick()
        composeRule.waitUntil(timeoutMillis = 3_000) {
            composeRule.onAllNodesWithTag("check_github_updates_button").fetchSemanticsNodes().isNotEmpty()
        }
        composeRule.onNodeWithTag("settings_list").performScrollToNode(hasTestTag("check_github_updates_button"))
        composeRule.onNodeWithTag("about_version_text").assertIsDisplayed()
        composeRule.onNodeWithTag("check_github_updates_button").assertIsDisplayed()

        // Exit Demo Mode from top banner
        composeRule.onNodeWithTag("settings_list").performScrollToIndex(0)
        composeRule.waitUntil(timeoutMillis = 3_000) {
            composeRule.onAllNodesWithTag("exit_demo_banner_btn").fetchSemanticsNodes().isNotEmpty()
        }
        composeRule.onNodeWithTag("exit_demo_banner_btn").assertIsDisplayed().performClick()
        composeRule.waitForIdle()
    }
}
