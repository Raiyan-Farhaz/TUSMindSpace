package com.example.tusmindspace.notifications

import android.Manifest
import android.app.PendingIntent
import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.os.Build
import android.util.Log
import androidx.core.app.NotificationCompat
import androidx.core.app.NotificationManagerCompat
import androidx.core.content.ContextCompat
import com.example.tusmindspace.MainActivity
import com.google.firebase.auth.FirebaseAuth

class ReminderReceiver : BroadcastReceiver() {

    override fun onReceive(
        context: Context,
        intent: Intent
    ) {

        // Do not notify logged-out users
        val currentUserId =
            FirebaseAuth.getInstance().currentUser?.uid

        if (currentUserId == null ||
            currentUserId != intent.getStringExtra("userId")
        ) {
            return
        }

        // NEW: Check whether this is an automatic reminder
        val isScheduledReminder = intent.getBooleanExtra(
            "isScheduledReminder",
            false
        )

        // NEW: Schedule the next day's reminder
        if (isScheduledReminder) {

            val hour = intent.getIntExtra("hour", 18)
            val minute = intent.getIntExtra("minute", 0)

            ReminderScheduler.scheduleReminder(
                context = context,
                userId = currentUserId,
                hour = hour,
                minute = minute
            )

            Log.d(
                "MoodReminder",
                "Next daily reminder scheduled"
            )
        }

        // Check notification permission
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {

            if (ContextCompat.checkSelfPermission(
                    context,
                    Manifest.permission.POST_NOTIFICATIONS
                ) != PackageManager.PERMISSION_GRANTED
            ) {
                return
            }
        }

        // Open TUSMindSpace when notification is clicked
        val openAppIntent = Intent(
            context,
            MainActivity::class.java
        )

        val pendingIntent = PendingIntent.getActivity(
            context,
            0,
            openAppIntent,
            PendingIntent.FLAG_UPDATE_CURRENT or
                    PendingIntent.FLAG_IMMUTABLE
        )

        // Build notification
        val notification = NotificationCompat.Builder(
            context,
            "mood_reminder"
        )
            .setSmallIcon(android.R.drawable.ic_dialog_info)
            .setContentTitle("Daily Mood Reminder")
            .setContentText(
                "How are you feeling today? Remember to log your mood."
            )
            .setPriority(NotificationCompat.PRIORITY_DEFAULT)
            .setContentIntent(pendingIntent)
            .setAutoCancel(true)
            .build()

        // Display notification
        NotificationManagerCompat.from(context)
            .notify(1001, notification)

        Log.d(
            "MoodReminder",
            "Mood notification displayed"
        )
    }
}