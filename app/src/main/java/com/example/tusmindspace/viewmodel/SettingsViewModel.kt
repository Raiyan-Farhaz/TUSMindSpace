package com.example.tusmindspace.viewmodel

import android.content.Context
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.tusmindspace.database.UserPreferencesDao
import com.example.tusmindspace.database.UserPreferencesEntity
import com.example.tusmindspace.notifications.ReminderScheduler
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.launch

class SettingsViewModel(
    private val preferencesDao: UserPreferencesDao
) : ViewModel() {

    // Retrieve saved preferences
    val preferences: Flow<UserPreferencesEntity?> =
        preferencesDao.getPreferences()

    // Save notification preferences
    fun savePreferences(
        context: Context,
        userId: String,
        notificationsEnabled: Boolean,
        reminderHour: Int,
        reminderMinute: Int
    ) {

        if (reminderHour !in 0..23 ||
            reminderMinute !in 0..59
        ) {
            return
        }

        viewModelScope.launch {

            // Create preferences record
            val newPreferences = UserPreferencesEntity(
                id = 1,
                notificationsEnabled = notificationsEnabled,
                reminderHour = reminderHour,
                reminderMinute = reminderMinute
            )

            // Save preferences in Room
            preferencesDao.savePreferences(newPreferences)

            // Schedule or cancel notification
            if (notificationsEnabled) {

                ReminderScheduler.scheduleReminder(
                    context.applicationContext,
                    userId,
                    reminderHour,
                    reminderMinute
                )

            } else {

                ReminderScheduler.cancelReminder(
                    context.applicationContext,
                    userId
                )
            }
        }
    }
}