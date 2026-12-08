package com.example.tusmindspace.database

import androidx.room.Database
import androidx.room.RoomDatabase

// NEW: Migration imports
import androidx.room.migration.Migration
import androidx.sqlite.db.SupportSQLiteDatabase

// Define Room database for moods and journals
@Database(
    entities = [
        MoodEntity::class,
        JournalEntity::class
    ],
    version = 3,
    exportSchema = false
)
abstract class AppDatabase : RoomDatabase() {

    // Gives access to MoodDao functions
    abstract fun moodDao(): MoodDao

    // Gives access to JournalDao functions
    abstract fun journalDao(): JournalDao

    // NEW: Database migration
    companion object {

        // Upgrade database from version 2 to version 3
        val MIGRATION_2_3 = object : Migration(2, 3) {

            override fun migrate(db: SupportSQLiteDatabase) {

                // Add title column without deleting existing records
                db.execSQL(
                    "ALTER TABLE journals ADD COLUMN title TEXT NOT NULL DEFAULT 'Untitled'"
                )
            }
        }
    }
}