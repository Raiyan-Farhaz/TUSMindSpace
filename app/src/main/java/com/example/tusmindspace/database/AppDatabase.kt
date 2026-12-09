package com.example.tusmindspace.database

import androidx.room.Database
import androidx.room.RoomDatabase

// Migration imports
import androidx.room.migration.Migration
import androidx.sqlite.db.SupportSQLiteDatabase

// Define Room database
@Database(
    entities = [
        MoodEntity::class,
        JournalEntity::class,
        MeditationEntity::class,

        // NEW: User preferences
        UserPreferencesEntity::class
    ],
    version = 5,
    exportSchema = false
)
abstract class AppDatabase : RoomDatabase() {

    // Gives access to MoodDao functions
    abstract fun moodDao(): MoodDao

    // Gives access to JournalDao functions
    abstract fun journalDao(): JournalDao

    // Gives access to MeditationDao functions
    abstract fun meditationDao(): MeditationDao

    // NEW: Gives access to UserPreferencesDao
    abstract fun userPreferencesDao(): UserPreferencesDao

    companion object {

        // Existing migration from version 2 to version 3
        val MIGRATION_2_3 = object : Migration(2, 3) {

            override fun migrate(db: SupportSQLiteDatabase) {

                // Add title column without deleting existing records
                db.execSQL(
                    "ALTER TABLE journals ADD COLUMN title TEXT NOT NULL DEFAULT 'Untitled'"
                )
            }
        }

        // Existing migration from version 3 to version 4
        val MIGRATION_3_4 = object : Migration(3, 4) {

            override fun migrate(db: SupportSQLiteDatabase) {

                // Create meditation table
                db.execSQL(
                    """
                    CREATE TABLE IF NOT EXISTS meditations (
                        id INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL,
                        meditationName TEXT NOT NULL,
                        duration INTEGER NOT NULL,
                        date INTEGER NOT NULL
                    )
                    """.trimIndent()
                )
            }
        }

        // NEW: Upgrade database from version 4 to version 5
        val MIGRATION_4_5 = object : Migration(4, 5) {

            override fun migrate(db: SupportSQLiteDatabase) {

                // Create user preferences table
                db.execSQL(
                    """
                    CREATE TABLE IF NOT EXISTS user_preferences (
                        id INTEGER NOT NULL PRIMARY KEY,
                        notificationsEnabled INTEGER NOT NULL,
                        reminderHour INTEGER NOT NULL,
                        reminderMinute INTEGER NOT NULL
                    )
                    """.trimIndent()
                )
            }
        }
    }
}