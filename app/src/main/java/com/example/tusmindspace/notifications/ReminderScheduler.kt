package com.example.tusmindspace.notifications

import android.app.AlarmManager
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import android.os.Build
import android.util.Log
import java.util.Calendar

object ReminderScheduler {

    // Check whether exact alarms are allowed
    fun canScheduleExactAlarms(context: Context): Boolean {

        val alarmManager = context.getSystemService(
            Context.ALARM_SERVICE
        ) as AlarmManager

        return if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
            alarmManager.canScheduleExactAlarms()
        } else {
            true
        }
    }

    // Create a PendingIntent for the reminder
    private fun getPendingIntent(
        context: Context,
        userId: String,
        hour: Int = 18,
        minute: Int = 0
    ): PendingIntent {

        val intent = Intent(
            context,
            ReminderReceiver::class.java
        )

        intent.putExtra("userId", userId)

        // NEW: Store reminder time for the next day
        intent.putExtra("hour", hour)
        intent.putExtra("minute", minute)
        intent.putExtra("isScheduledReminder", true)

        return PendingIntent.getBroadcast(
            context,
            1001,
            intent,
            PendingIntent.FLAG_UPDATE_CURRENT or
                    PendingIntent.FLAG_IMMUTABLE
        )
    }

    // Schedule a daily mood reminder
    fun scheduleReminder(
        context: Context,
        userId: String,
        hour: Int,
        minute: Int
    ) {

        val alarmManager = context.getSystemService(
            Context.ALARM_SERVICE
        ) as AlarmManager

        val pendingIntent = getPendingIntent(
            context,
            userId,
            hour,
            minute
        )

        // Set the selected reminder time
        val calendar = Calendar.getInstance().apply {

            set(Calendar.HOUR_OF_DAY, hour)
            set(Calendar.MINUTE, minute)
            set(Calendar.SECOND, 0)
            set(Calendar.MILLISECOND, 0)

            // If the time has passed, schedule for tomorrow
            if (timeInMillis <= System.currentTimeMillis()) {
                add(Calendar.DAY_OF_YEAR, 1)
            }
        }

        // Cancel previous reminder
        alarmManager.cancel(pendingIntent)

        // NEW: Schedule an exact alarm when permitted
        try {

            if (canScheduleExactAlarms(context)) {

                alarmManager.setExactAndAllowWhileIdle(
                    AlarmManager.RTC_WAKEUP,
                    calendar.timeInMillis,
                    pendingIntent
                )

            } else {

                // Fallback when exact alarm access is unavailable
                alarmManager.setAndAllowWhileIdle(
                    AlarmManager.RTC_WAKEUP,
                    calendar.timeInMillis,
                    pendingIntent
                )
            }

        } catch (e: SecurityException) {

            alarmManager.setAndAllowWhileIdle(
                AlarmManager.RTC_WAKEUP,
                calendar.timeInMillis,
                pendingIntent
            )
        }

        // Debugging message for Logcat
        Log.d(
            "MoodReminder",
            "Reminder scheduled for ${calendar.time}"
        )
    }

    // Cancel the daily reminder
    fun cancelReminder(
        context: Context,
        userId: String
    ) {

        val alarmManager = context.getSystemService(
            Context.ALARM_SERVICE
        ) as AlarmManager

        val pendingIntent = getPendingIntent(
            context,
            userId
        )

        alarmManager.cancel(pendingIntent)
        pendingIntent.cancel()
    }

    // Test notification immediately
    fun testNotification(
        context: Context,
        userId: String
    ) {

        val intent = Intent(
            context,
            ReminderReceiver::class.java
        )

        intent.putExtra("userId", userId)

        // Test notifications must not schedule another reminder
        intent.putExtra("isScheduledReminder", false)

        context.sendBroadcast(intent)
    }
}