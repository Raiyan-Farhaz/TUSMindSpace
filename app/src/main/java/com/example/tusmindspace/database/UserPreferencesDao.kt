package com.example.tusmindspace.database

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import kotlinx.coroutines.flow.Flow

@Dao
interface UserPreferencesDao {

    // Save or update user preferences
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun savePreferences(
        preferences: UserPreferencesEntity
    )

    // Retrieve saved user preferences
    @Query("SELECT * FROM user_preferences WHERE id = 1")
    fun getPreferences(): Flow<UserPreferencesEntity?>
}