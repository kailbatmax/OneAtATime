package com.example

import android.content.Context
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.junit4.createAndroidComposeRule
import androidx.compose.ui.test.onAllNodesWithText
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollTo
import androidx.compose.ui.test.performTextInput
import androidx.room.Room
import androidx.test.core.app.ApplicationProvider
import com.example.data.local.AppDatabase
import com.example.data.repository.HabitCalendarRepository
import com.example.util.DateHelper
import com.example.util.YearMonthKey
import kotlinx.coroutines.runBlocking
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [36])
class HabitTrackerRobolectricTest {

    @get:Rule
    val composeRule = createAndroidComposeRule<MainActivity>()

    @Test
    fun `date helper computes iso week and month calendar cleanly`() {
        val monday = DateHelper.toEpochDay(2026, 3, 2) // 2026-03-02 is a Monday
        val wednesday = DateHelper.toEpochDay(2026, 3, 4)
        assertEquals(1, DateHelper.isoDayOfWeek(monday))
        assertEquals(3, DateHelper.isoDayOfWeek(wednesday))
        assertEquals(monday, DateHelper.startOfWeekEpochDay(wednesday))

        val weeks = DateHelper.monthCalendarWeeks(YearMonthKey(2026, 3))
        assertTrue(weeks.isNotEmpty())
        assertTrue(weeks.all { it.size == 7 })
    }

    @Test
    fun `room repository toggles completions and provides widget rows`() = runBlocking {
        val context = ApplicationProvider.getApplicationContext<Context>()
        val db = Room.inMemoryDatabaseBuilder(context, AppDatabase::class.java)
            .allowMainThreadQueries()
            .build()
        try {
            val repo = HabitCalendarRepository(db.habitDao())
            val today = DateHelper.todayEpochDay()

            val gymId = repo.createCalendar("Gimnasio", "fitness", 0, 2, true)
            val runId = repo.createCalendar("Correr", "run", 1, 3, true)
            repo.createCalendar("Yoga", "stretch", 2, 4, true)
            repo.createCalendar("Extra", "walk", 3, 5, false)

            assertTrue(repo.toggleDayCompletion(gymId, today))
            assertTrue(repo.toggleDayCompletion(gymId, DateHelper.startOfWeekEpochDay(today)))

            val rows = repo.getWidgetRowsOnce(today)
            assertEquals(3, rows.size)
            val gymRow = rows.first { it.calendar.id == gymId }
            assertTrue(gymRow.todayCompleted)

            // Toggle off today
            assertFalse(repo.toggleDayCompletion(gymId, today))
            val updatedRows = repo.getWidgetRowsOnce(today)
            assertFalse(updatedRows.first { it.calendar.id == gymId }.todayCompleted)

            // Undo delete snapshot check
            val snap = repo.deleteCalendarWithUndoSnapshot(runId)
            assertTrue(snap != null)
            repo.restoreCalendar(snap!!.first, snap.second)
            assertEquals(4, db.habitDao().getCalendarsOnce().size)
        } finally {
            db.close()
        }
    }

    @Test
    fun `create activity calendar and switch tabs in ui`() {
        composeRule.waitForIdle()

        // Empty state initially visible
        composeRule.onNodeWithTag("empty_create_button").assertIsDisplayed().performClick()
        composeRule.waitForIdle()

        composeRule.onNodeWithTag("activity_name_input").performTextInput("Natación")
        composeRule.onNodeWithTag("save_activity_button").performClick()
        composeRule.waitForIdle()

        composeRule.waitUntil(timeoutMillis = 3_000) {
            composeRule.onAllNodesWithText("Natación").fetchSemanticsNodes().isNotEmpty()
        }
        composeRule.onNodeWithText("Natación").assertIsDisplayed()

        // Navigate to Progreso and Ajustes
        composeRule.onNodeWithTag("nav_progress").performClick()
        composeRule.waitForIdle()
        composeRule.onNodeWithTag("concentric_rings_canvas").assertIsDisplayed()

        composeRule.onNodeWithTag("nav_settings").performClick()
        composeRule.waitForIdle()
        composeRule.onNodeWithText("Apariencia Material You").assertIsDisplayed()
        composeRule.onNodeWithText("Actividades en el Widget").assertIsDisplayed()
    }
}
