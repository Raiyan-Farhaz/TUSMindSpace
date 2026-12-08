package com.example.tusmindspace.database

import androidx.room.Database
import androidx.room.RoomDatabase

// Migration imports
import androidx.room.migration.Migration
import androidx.sqlite.db.SupportSQLiteDatabase

// Define Room database for moods, journals and meditations
@Database(
    entities = [
        MoodEntity::class,
        JournalEntity::class,
        MeditationEntity::class
    ],
    version = 4,
    exportSchema = false
)
abstract class AppDatabase : RoomDatabase() {

    // Gives access to MoodDao functions
    abstract fun moodDao(): MoodDao

    // Gives access to JournalDao functions
    abstract fun journalDao(): JournalDao

    // NEW: Gives access to MeditationDao functions
    abstract fun meditationDao(): MeditationDao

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

        // NEW: Upgrade database from version 3 to version 4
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
    }
}