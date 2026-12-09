package com.example.tusmindspace.database

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "user_preferences")
data class UserPreferencesEntity(

    @PrimaryKey
    val id: Int = 1,

    // Whether mood reminders are enabled
    val notificationsEnabled: Boolean = false,

    // Default reminder time: 6 PM
    val reminderHour: Int = 18,

    val reminderMinute: Int = 0
)