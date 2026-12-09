package com.example.tusmindspace

import android.os.Bundle
import android.util.Log
import android.net.Uri
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.setValue
import androidx.compose.runtime.key
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.ui.platform.LocalContext

// Navigation imports
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import androidx.navigation.NavType
import androidx.navigation.navArgument

// Room Database imports
import androidx.room.Room
import com.example.tusmindspace.database.AppDatabase

// ViewModel imports
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.tusmindspace.viewmodel.MoodViewModel
import com.example.tusmindspace.viewmodel.JournalViewModel
import com.example.tusmindspace.viewmodel.MeditationViewModel

// NEW: Settings ViewModel
import com.example.tusmindspace.viewmodel.SettingsViewModel

// Firebase Authentication
import com.google.firebase.auth.FirebaseAuth

// Firebase Firestore imports
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.SetOptions

// Login and Registration screens
import com.example.tusmindspace.screens.LoginScreen
import com.example.tusmindspace.screens.RegisterScreen

// Import existing screens
import com.example.tusmindspace.screens.HomeScreen
import com.example.tusmindspace.screens.MoodScreen
import com.example.tusmindspace.screens.JournalScreen
import com.example.tusmindspace.screens.MeditationScreen
import com.example.tusmindspace.screens.WellbeingResourcesScreen
import com.example.tusmindspace.screens.SettingsScreen

// Import history screens
import com.example.tusmindspace.screens.MoodHistoryScreen
import com.example.tusmindspace.screens.JournalHistoryScreen
import com.example.tusmindspace.screens.MeditationHistoryScreen

// Details screens
import com.example.tusmindspace.screens.JournalDetailsScreen
import com.example.tusmindspace.screens.MeditationDetailsScreen

// App theme
import com.example.tusmindspace.ui.theme.TUSMindSpaceTheme

// Notification imports
import android.Manifest
import android.app.NotificationChannel
import android.app.NotificationManager
import android.os.Build
import android.content.pm.PackageManager
import androidx.activity.result.contract.ActivityResultContracts
import androidx.core.content.ContextCompat

// NEW: Reminder scheduler imports
import com.example.tusmindspace.notifications.ReminderScheduler
import androidx.core.app.NotificationManagerCompat
import kotlinx.coroutines.flow.first


class MainActivity : ComponentActivity() {

    // Request notification permission
    private val requestPermission = registerForActivityResult(
        ActivityResultContracts.RequestPermission()
    ) { granted ->

        if (granted) {
            Log.d("Notifications", "Permission granted")
        } else {
            Log.d("Notifications", "Permission denied")
        }
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        // Create notification channel
        createNotificationChannel()

        // Request permission on Android 13 and above
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {

            if (ContextCompat.checkSelfPermission(
                    this,
                    Manifest.permission.POST_NOTIFICATIONS
                ) != PackageManager.PERMISSION_GRANTED
            ) {

                requestPermission.launch(
                    Manifest.permission.POST_NOTIFICATIONS
                )
            }
        }

        // Start the Jetpack Compose UI
        setContent {
            TUSMindSpaceTheme {
                TUSMindSpaceApp()
            }
        }
    }

    // Create daily mood reminder notification channel
    private fun createNotificationChannel() {

        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {

            val channel = NotificationChannel(
                "mood_reminder",
                "Daily Mood Reminder",
                NotificationManager.IMPORTANCE_DEFAULT
            )

            channel.description =
                "Daily reminders to record your mood"

            val manager = getSystemService(
                NotificationManager::class.java
            )

            manager.createNotificationChannel(channel)
        }
    }
}


// Manage Firebase Authentication
@Composable
fun TUSMindSpaceApp() {

    val auth = remember {
        FirebaseAuth.getInstance()
    }

    // Connect to Cloud Firestore
    val firestore = remember {
        FirebaseFirestore.getInstance()
    }

    // Check whether a user is already logged in
    var userId by remember {
        mutableStateOf(auth.currentUser?.uid)
    }

    val currentUserId = userId

    // Store user information in Cloud Firestore
    LaunchedEffect(currentUserId) {

        val user = auth.currentUser

        if (user != null && user.uid == currentUserId) {

            val userData = hashMapOf(
                "uid" to user.uid,
                "email" to user.email,
                "createdAt" to user.metadata?.creationTimestamp
            )

            if (!user.displayName.isNullOrBlank()) {
                userData["fullName"] = user.displayName
            }

            firestore.collection("users")
                .document(user.uid)
                .set(userData, SetOptions.merge())
                .addOnSuccessListener {
                    Log.d(
                        "Firestore",
                        "User information saved"
                    )
                }
                .addOnFailureListener { error ->
                    Log.e(
                        "Firestore",
                        "Failed to save user",
                        error
                    )
                }
        }
    }

    if (currentUserId == null) {

        val navController = rememberNavController()

        NavHost(
            navController = navController,
            startDestination = "login"
        ) {

            // Login screen
            composable("login") {

                LoginScreen(
                    onLoginSuccess = {
                        userId = auth.currentUser?.uid
                    },
                    onRegisterClick = {
                        navController.navigate("register")
                    }
                )
            }

            // Registration screen
            composable("register") {

                RegisterScreen(
                    onRegisterSuccess = {
                        userId = auth.currentUser?.uid
                    },
                    onLoginClick = {
                        navController.popBackStack()
                    }
                )
            }
        }

    } else {

        // Open existing app after authentication
        key(currentUserId) {

            MainAppScreens(
                userId = currentUserId,

                // Firebase Logout functionality
                onLogout = {
                    auth.signOut()
                    userId = null
                }
            )
        }
    }
}


// Manage existing application screens
@Composable
fun MainAppScreens(
    userId: String,
    onLogout: () -> Unit
) {

    // Get application context
    val context = LocalContext.current.applicationContext

    // Get user's full name
    val userName = FirebaseAuth.getInstance()
        .currentUser?.displayName.orEmpty()

    // Create a separate Room database for each user
    val database = remember(userId) {

        Room.databaseBuilder(
            context,
            AppDatabase::class.java,
            "tusmindspace_database_$userId"
        )

            // UPDATED: Register all database migrations
            .addMigrations(
                AppDatabase.MIGRATION_2_3,
                AppDatabase.MIGRATION_3_4,
                AppDatabase.MIGRATION_4_5
            )

            .build()
    }

    // Create MoodViewModel and connect it to MoodDao
    val moodViewModel: MoodViewModel = viewModel(
        key = "mood_$userId",
        factory = object : ViewModelProvider.Factory {

            @Suppress("UNCHECKED_CAST")
            override fun <T : ViewModel> create(
                modelClass: Class<T>
            ): T {
                return MoodViewModel(database.moodDao()) as T
            }
        }
    )

    // Create JournalViewModel and connect it to JournalDao
    val journalViewModel: JournalViewModel = viewModel(
        key = "journal_$userId",
        factory = object : ViewModelProvider.Factory {

            @Suppress("UNCHECKED_CAST")
            override fun <T : ViewModel> create(
                modelClass: Class<T>
            ): T {
                return JournalViewModel(database.journalDao()) as T
            }
        }
    )

    // Create MeditationViewModel
    val meditationViewModel: MeditationViewModel = viewModel(
        key = "meditation_$userId",
        factory = object : ViewModelProvider.Factory {

            @Suppress("UNCHECKED_CAST")
            override fun <T : ViewModel> create(
                modelClass: Class<T>
            ): T {
                return MeditationViewModel(
                    database.meditationDao()
                ) as T
            }
        }
    )

    // NEW: Create SettingsViewModel
    val settingsViewModel: SettingsViewModel = viewModel(
        key = "settings_$userId",
        factory = object : ViewModelProvider.Factory {

            @Suppress("UNCHECKED_CAST")
            override fun <T : ViewModel> create(
                modelClass: Class<T>
            ): T {
                return SettingsViewModel(
                    database.userPreferencesDao()
                ) as T
            }
        }
    )

    // NEW: Restore saved reminder when user opens the app
    LaunchedEffect(userId) {

        val preferences =
            database.userPreferencesDao()
                .getPreferences()
                .first()

        // Check that the same user is still logged in
        if (FirebaseAuth.getInstance().currentUser?.uid == userId) {

            if (
                preferences != null &&
                preferences.notificationsEnabled &&
                NotificationManagerCompat
                    .from(context)
                    .areNotificationsEnabled()
            ) {

                ReminderScheduler.scheduleReminder(
                    context = context,
                    userId = userId,
                    hour = preferences.reminderHour,
                    minute = preferences.reminderMinute
                )

            } else {

                ReminderScheduler.cancelReminder(
                    context = context,
                    userId = userId
                )
            }
        }
    }

    // Create navigation controller
    val navController = rememberNavController()

    // Define all existing screens and routes
    NavHost(
        navController = navController,
        startDestination = "home"
    ) {

        // Home screen
        composable("home") {

            HomeScreen(
                onMoodClick = {
                    navController.navigate("mood")
                },
                onJournalClick = {
                    navController.navigate("journal")
                },
                onMeditationClick = {
                    navController.navigate("med")
                },
                onResourcesClick = {
                    navController.navigate("resources")
                },
                onSettingsClick = {
                    navController.navigate("settings")
                },

                // Pass user's name to Home screen
                userName = userName
            )
        }

        // UPDATED: Settings screen
        composable("settings") {

            SettingsScreen(
                onBackClick = {
                    navController.popBackStack()
                },

                onLogoutClick = {

                    // NEW: Cancel reminders when logging out
                    ReminderScheduler.cancelReminder(
                        context = context,
                        userId = userId
                    )

                    // Remove existing mood reminder notification
                    NotificationManagerCompat
                        .from(context)
                        .cancel(1001)

                    // Existing Firebase logout
                    onLogout()
                },

                // NEW: Connect SettingsViewModel
                settingsViewModel = settingsViewModel
            )
        }

        // Mood Tracker screen
        composable("mood") {

            MoodScreen(
                onBackClick = {
                    navController.popBackStack()
                },
                onHistoryClick = {
                    navController.navigate("mood_history")
                },
                moodViewModel = moodViewModel
            )
        }

        // Mood History screen
        composable("mood_history") {

            MoodHistoryScreen(
                onBackClick = {
                    navController.popBackStack()
                },
                moodViewModel = moodViewModel
            )
        }

        // Personal Journal screen
        composable("journal") {

            JournalScreen(
                onBackClick = {
                    navController.popBackStack()
                },
                onHistoryClick = {
                    navController.navigate("journal_history")
                },
                journalViewModel = journalViewModel
            )
        }

        // Journal History screen
        composable("journal_history") {

            JournalHistoryScreen(
                onBackClick = {
                    navController.popBackStack()
                },

                // Open selected journal using its ID
                onDetailsClick = { journalId ->
                    navController.navigate(
                        "journal_details/$journalId"
                    )
                },

                journalViewModel = journalViewModel
            )
        }

        // Journal Details screen
        composable(
            route = "journal_details/{journalId}",

            // Define journalId as an integer argument
            arguments = listOf(
                navArgument("journalId") {
                    type = NavType.IntType
                }
            )

        ) { backStackEntry ->

            // Retrieve the selected journal ID
            val journalId =
                backStackEntry.arguments?.getInt("journalId")

            if (journalId != null) {

                JournalDetailsScreen(
                    journalId = journalId,

                    onBackClick = {
                        navController.popBackStack()
                    },

                    journalViewModel = journalViewModel
                )
            }
        }

        // Guided Meditation screen
        composable("med") {

            MeditationScreen(
                onBackClick = {
                    navController.popBackStack()
                },

                onHistoryClick = {
                    navController.navigate("meditation_history")
                },

                // Open selected meditation
                onMeditationClick = { meditationName ->

                    navController.navigate(
                        "meditation_details/${Uri.encode(meditationName)}"
                    )
                }
            )
        }

        // Meditation Details screen
        composable(
            route = "meditation_details/{meditationName}",

            // Define meditationName as a String argument
            arguments = listOf(
                navArgument("meditationName") {
                    type = NavType.StringType
                }
            )

        ) { backStackEntry ->

            // Retrieve the selected meditation name
            val meditationName =
                backStackEntry.arguments?.getString(
                    "meditationName"
                )

            if (meditationName != null) {

                MeditationDetailsScreen(
                    meditationName = meditationName,

                    onBackClick = {
                        navController.popBackStack()
                    },

                    meditationViewModel = meditationViewModel
                )
            }
        }

        // Meditation History screen
        composable("meditation_history") {

            MeditationHistoryScreen(
                onBackClick = {
                    navController.popBackStack()
                },

                meditationViewModel = meditationViewModel
            )
        }

        // Wellbeing Resources screen
        composable("resources") {

            WellbeingResourcesScreen(
                onBackClick = {
                    navController.popBackStack()
                }
            )
        }
    }
}