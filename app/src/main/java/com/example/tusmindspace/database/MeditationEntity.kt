package com.example.tusmindspace.database

import androidx.room.Entity
import androidx.room.PrimaryKey

// Create a database table called "meditations"
@Entity(tableName = "meditations")
data class MeditationEntity(

    // Unique ID for each completed meditation
    @PrimaryKey(autoGenerate = true)
    val id: Int = 0,

    // Name of the meditation exercise
    val meditationName: String,

    // Actual session duration in seconds
    val duration: Int,

    // Date and time when the session was completed
    val date: Long = System.currentTimeMillis()
)