package com.example.tusmindspace.database

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.Query
import kotlinx.coroutines.flow.Flow

// DAO handles saving and reading meditation sessions
@Dao
interface MeditationDao {

    // Save a completed meditation session
    @Insert
    suspend fun insertMeditation(
        meditation: MeditationEntity
    )

    // Get all completed sessions, newest first
    @Query("SELECT * FROM meditations ORDER BY date DESC")
    fun getAllMeditations(): Flow<List<MeditationEntity>>
}