package com.example.data.local

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import androidx.room.migration.Migration
import androidx.sqlite.db.SupportSQLiteDatabase

@Database(
    entities = [
        ActivityCalendarEntity::class,
        DayCompletionEntity::class,
        CycleTaskEntity::class,
        DailyNoteEntity::class,
    ],
    version = 5,
    exportSchema = false,
)
abstract class AppDatabase : RoomDatabase() {
    abstract fun habitDao(): HabitDao
    abstract fun cycleDao(): CycleDao

    companion object {
        val MIGRATION_1_2 = object : Migration(1, 2) {
            override fun migrate(db: SupportSQLiteDatabase) {
                db.execSQL("ALTER TABLE activity_calendars ADD COLUMN subtitle TEXT NOT NULL DEFAULT ''")
                db.execSQL("ALTER TABLE activity_calendars ADD COLUMN emoji TEXT")
                db.execSQL("ALTER TABLE activity_calendars ADD COLUMN habitMode TEXT NOT NULL DEFAULT 'SIMPLE'")
                db.execSQL("ALTER TABLE activity_calendars ADD COLUMN dailyGoalCount INTEGER NOT NULL DEFAULT 1")
                db.execSQL("ALTER TABLE day_completions ADD COLUMN countValue INTEGER NOT NULL DEFAULT 1")
            }
        }

        val MIGRATION_2_3 = object : Migration(2, 3) {
            override fun migrate(db: SupportSQLiteDatabase) {
                db.execSQL(
                    """
                    CREATE TABLE IF NOT EXISTS cycle_tasks (
                        id INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL,
                        name TEXT NOT NULL,
                        subtitle TEXT NOT NULL DEFAULT '',
                        iconKey TEXT NOT NULL DEFAULT 'schedule',
                        emoji TEXT,
                        colorIndex INTEGER NOT NULL DEFAULT 0,
                        intervalDays INTEGER NOT NULL DEFAULT 7,
                        lastCompletedEpochDay INTEGER NOT NULL,
                        completedCount INTEGER NOT NULL DEFAULT 0,
                        reminderEnabled INTEGER NOT NULL DEFAULT 0,
                        reminderHour INTEGER NOT NULL DEFAULT 9,
                        reminderMinute INTEGER NOT NULL DEFAULT 0,
                        reminderScheduleType TEXT NOT NULL DEFAULT 'INTERVAL',
                        reminderDaysBefore INTEGER NOT NULL DEFAULT 0,
                        reminderWeekdaysMask INTEGER NOT NULL DEFAULT 0,
                        reminderMessage TEXT NOT NULL DEFAULT '',
                        snoozeMinutes INTEGER NOT NULL DEFAULT 15,
                        sortOrder INTEGER NOT NULL DEFAULT 0,
                        createdAtEpochDay INTEGER NOT NULL
                    )
                    """.trimIndent(),
                )
            }
        }

        val MIGRATION_3_4 = object : Migration(3, 4) {
            override fun migrate(db: SupportSQLiteDatabase) {
                db.execSQL("ALTER TABLE activity_calendars ADD COLUMN isArchived INTEGER NOT NULL DEFAULT 0")
                db.execSQL("ALTER TABLE cycle_tasks ADD COLUMN isArchived INTEGER NOT NULL DEFAULT 0")
            }
        }

        val MIGRATION_4_5 = object : Migration(4, 5) {
            override fun migrate(db: SupportSQLiteDatabase) {
                db.execSQL(
                    """
                    CREATE TABLE IF NOT EXISTS daily_notes (
                        epochDay INTEGER NOT NULL PRIMARY KEY,
                        note TEXT NOT NULL,
                        updatedAtMillis INTEGER NOT NULL DEFAULT 0
                    )
                    """.trimIndent(),
                )
            }
        }

        @Volatile
        private var instance: AppDatabase? = null

        fun getInstance(context: Context): AppDatabase {
            return instance ?: synchronized(this) {
                instance ?: Room.databaseBuilder(
                    context.applicationContext,
                    AppDatabase::class.java,
                    "one_at_a_time.db",
                )
                    .addMigrations(MIGRATION_1_2, MIGRATION_2_3, MIGRATION_3_4, MIGRATION_4_5)
                    .fallbackToDestructiveMigration(dropAllTables = true)
                    .build()
                    .also { instance = it }
            }
        }
    }
}
