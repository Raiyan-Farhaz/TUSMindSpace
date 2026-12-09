package com.example.tusmindspace.screens

import android.app.TimePickerDialog
import android.content.Intent
import android.net.Uri
import android.os.Build
import android.provider.Settings
import androidx.core.app.NotificationManagerCompat
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.google.firebase.auth.FirebaseAuth
import com.example.tusmindspace.viewmodel.SettingsViewModel
import com.example.tusmindspace.notifications.ReminderScheduler
import java.util.Locale

@Composable
fun SettingsScreen(
    onBackClick: () -> Unit,
    onLogoutClick: () -> Unit,
    settingsViewModel: SettingsViewModel
) {

    // Get application context
    val context = LocalContext.current

    // Get current user's information from Firebase
    val auth = remember {
        FirebaseAuth.getInstance()
    }

    val email = auth.currentUser?.email
        ?: "No email available"

    val userId = auth.currentUser?.uid.orEmpty()

    // Retrieve preferences from Room
    val savedPreferences by settingsViewModel.preferences
        .collectAsState(initial = null)

    // Notification states
    var notificationsEnabled by rememberSaveable {
        mutableStateOf(false)
    }

    var reminderHour by rememberSaveable {
        mutableStateOf(18)
    }

    var reminderMinute by rememberSaveable {
        mutableStateOf(0)
    }

    var hasUnsavedChanges by rememberSaveable {
        mutableStateOf(false)
    }

    var statusMessage by rememberSaveable {
        mutableStateOf("")
    }

    // Load previously saved preferences
    LaunchedEffect(savedPreferences) {

        if (!hasUnsavedChanges) {
            savedPreferences?.let { preferences ->

                notificationsEnabled =
                    preferences.notificationsEnabled

                reminderHour =
                    preferences.reminderHour

                reminderMinute =
                    preferences.reminderMinute
            }
        }
    }

    // Format reminder time
    val formattedTime = String.format(
        Locale.getDefault(),
        "%02d:%02d",
        reminderHour,
        reminderMinute
    )

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(Color.White)
            .verticalScroll(rememberScrollState())
            .padding(24.dp)
    ) {

        // Back arrow and page title
        Row(
            verticalAlignment = Alignment.CenterVertically
        ) {

            IconButton(onClick = onBackClick) {

                Icon(
                    imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                    contentDescription = "Back",
                    tint = Color.Black
                )
            }

            Text(
                text = "Settings",
                fontSize = 25.sp,
                fontWeight = FontWeight.Medium,
                color = Color.Black
            )
        }

        Spacer(modifier = Modifier.height(32.dp))

        // Account information
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .background(
                    Color(0xFFF0EAF8),
                    RoundedCornerShape(10.dp)
                )
                .padding(20.dp)
        ) {

            Text(
                text = "My Account",
                fontSize = 18.sp,
                fontWeight = FontWeight.Medium,
                color = Color.Black
            )

            Spacer(modifier = Modifier.height(8.dp))

            Text(
                text = email,
                fontSize = 14.sp,
                color = Color.DarkGray
            )
        }

        Spacer(modifier = Modifier.height(32.dp))

        // Preferences section
        Text(
            text = "Preferences",
            fontSize = 18.sp,
            fontWeight = FontWeight.Medium,
            color = Color.Black
        )

        Spacer(modifier = Modifier.height(16.dp))

        // Daily mood notification preference
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {

            Column(
                modifier = Modifier.weight(1f)
            ) {

                Text(
                    text = "Daily Mood Reminder",
                    fontSize = 16.sp,
                    color = Color.Black
                )

                Spacer(modifier = Modifier.height(4.dp))

                Text(
                    text = "Remind me to log my mood daily.",
                    fontSize = 12.sp,
                    color = Color.Gray
                )
            }

            // Notification switch
            Switch(
                checked = notificationsEnabled,
                onCheckedChange = {

                    notificationsEnabled = it
                    hasUnsavedChanges = true
                    statusMessage = ""
                }
            )
        }

        HorizontalDivider()

        Spacer(modifier = Modifier.height(16.dp))

        // Reminder time selection
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {

            Text(
                text = "Reminder Time",
                color = Color.Black
            )

            OutlinedButton(

                enabled = notificationsEnabled,

                onClick = {

                    // Open Android time picker
                    TimePickerDialog(
                        context,
                        { _, selectedHour, selectedMinute ->

                            reminderHour = selectedHour
                            reminderMinute = selectedMinute
                            hasUnsavedChanges = true
                            statusMessage = ""
                        },
                        reminderHour,
                        reminderMinute,
                        true
                    ).show()
                }
            ) {

                Text(text = formattedTime)
            }
        }

        Spacer(modifier = Modifier.height(8.dp))

        Text(
            text = "Receive a daily reminder around your selected time.",
            fontSize = 12.sp,
            color = Color.Gray
        )

        Spacer(modifier = Modifier.height(20.dp))

        // UPDATED: Save preferences button
        Button(
            onClick = {

                // Check whether Android notifications are allowed
                if (
                    notificationsEnabled &&
                    !NotificationManagerCompat
                        .from(context)
                        .areNotificationsEnabled()
                ) {

                    statusMessage =
                        "Please allow notifications in Android settings."

                    // NEW: Check exact alarm permission
                } else if (
                    notificationsEnabled &&
                    Build.VERSION.SDK_INT >= Build.VERSION_CODES.S &&
                    !ReminderScheduler.canScheduleExactAlarms(context)
                ) {

                    statusMessage =
                        "Allow alarm access, then press Save Preferences again."

                    // Open Android alarm permission settings
                    val intent = Intent(
                        Settings.ACTION_REQUEST_SCHEDULE_EXACT_ALARM,
                        Uri.parse("package:${context.packageName}")
                    )

                    context.startActivity(intent)

                } else if (userId.isNotBlank()) {

                    // Save preferences using ViewModel
                    settingsViewModel.savePreferences(
                        context = context,
                        userId = userId,
                        notificationsEnabled = notificationsEnabled,
                        reminderHour = reminderHour,
                        reminderMinute = reminderMinute
                    )

                    hasUnsavedChanges = false

                    statusMessage =
                        "Preferences submitted for saving."
                }
            },

            modifier = Modifier.fillMaxWidth(),

            colors = ButtonDefaults.buttonColors(
                containerColor = Color(0xFF46598F)
            )
        ) {

            Text(
                text = "Save Preferences",
                color = Color.White
            )
        }




        // Display feedback message
        if (statusMessage.isNotBlank()) {

            Spacer(modifier = Modifier.height(8.dp))

            Text(
                text = statusMessage,
                fontSize = 12.sp,
                color = Color.DarkGray
            )
        }

        Spacer(modifier = Modifier.height(24.dp))

        HorizontalDivider()

        // Existing Dark Mode preference
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {

            Text(
                text = "Dark Mode",
                color = Color.Black
            )

            Switch(
                checked = false,
                onCheckedChange = null,
                enabled = false
            )
        }

        HorizontalDivider()

        Spacer(modifier = Modifier.height(8.dp))

        Text(
            text = "Dark mode coming soon",
            fontSize = 12.sp,
            color = Color.Gray
        )

        Spacer(modifier = Modifier.height(40.dp))

        // Existing Logout button
        Button(
            onClick = onLogoutClick,
            modifier = Modifier.fillMaxWidth(),

            colors = ButtonDefaults.buttonColors(
                containerColor = Color(0xFF6750A4)
            )
        ) {

            Text(
                text = "Logout",
                color = Color.White
            )
        }
    }
}