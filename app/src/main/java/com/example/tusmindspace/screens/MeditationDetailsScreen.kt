package com.example.tusmindspace.screens

import android.widget.Toast
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.foundation.shape.RoundedCornerShape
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
import com.example.tusmindspace.viewmodel.MeditationViewModel
import kotlinx.coroutines.delay
import java.util.Locale

// Screen that displays guided meditation instructions
@Composable
fun MeditationDetailsScreen(
    meditationName: String,
    onBackClick: () -> Unit,
    meditationViewModel: MeditationViewModel
) {

    // Get context for Toast messages
    val context = LocalContext.current

    // Set duration depending on the selected meditation
    val durationMinutes = when (meditationName) {

        "Breathing Exercise" -> 5
        "Relaxation" -> 10
        "Stress Relief" -> 10

        else -> 5
    }

    // Convert minutes into seconds
    val totalSeconds = durationMinutes * 60

    // Store the remaining time
    var remainingSeconds by rememberSaveable(meditationName) {
        mutableStateOf(totalSeconds)
    }

    // Check whether the timer is running
    var isRunning by rememberSaveable(meditationName) {
        mutableStateOf(false)
    }

    // Prevent saving the same session twice
    var isCompleted by rememberSaveable(meditationName) {
        mutableStateOf(false)
    }

    // Instructions for each meditation
    val instructions = when (meditationName) {

        "Breathing Exercise" -> listOf(
            "Sit comfortably and relax your shoulders.",
            "Breathe in slowly through your nose for 4 seconds.",
            "Breathe out gently for 6 seconds, if comfortable.",
            "Repeat the breathing exercise at a comfortable pace.",
            "Return to your normal breathing when finished."
        )

        "Relaxation" -> listOf(
            "Find a quiet and comfortable place to sit.",
            "Close your eyes if you feel comfortable.",
            "Take slow and natural breaths.",
            "Gradually relax your muscles from head to toe.",
            "Focus on resting your body and mind."
        )

        "Stress Relief" -> listOf(
            "Sit somewhere peaceful and comfortable.",
            "Take slow and comfortable breaths.",
            "Notice your thoughts without judging them.",
            "Gently return your attention to your breathing.",
            "Finish by noticing how your body feels."
        )

        else -> listOf(
            "Find a comfortable place to sit.",
            "Relax your body and breathe naturally.",
            "Focus your attention on your breathing."
        )
    }

    // Countdown timer
    LaunchedEffect(isRunning, remainingSeconds) {

        if (isRunning && remainingSeconds > 0) {

            // Wait for one second
            delay(1000L)

            // Reduce the remaining time
            remainingSeconds--

            // Stop the timer when it reaches zero
            if (remainingSeconds == 0) {
                isRunning = false
            }
        }
    }

    // Convert remaining seconds into minutes and seconds
    val minutes = remainingSeconds / 60
    val seconds = remainingSeconds % 60

    // Format the timer as MM:SS
    val timerText = String.format(
        Locale.getDefault(),
        "%02d:%02d",
        minutes,
        seconds
    )

    // Calculate actual meditation timer duration
    val elapsedSeconds = totalSeconds - remainingSeconds

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(Color.White)
            .verticalScroll(rememberScrollState())
            .padding(20.dp)
    ) {

        // Top row: back arrow and meditation title
        Row(
            verticalAlignment = Alignment.CenterVertically
        ) {

            Text(
                text = "←",
                fontSize = 26.sp,
                color = Color.Black,
                modifier = Modifier.clickable {
                    onBackClick()
                }
            )

            Spacer(modifier = Modifier.width(20.dp))

            Text(
                text = meditationName,
                fontSize = 23.sp,
                fontWeight = FontWeight.Medium,
                color = Color.Black
            )
        }

        Spacer(modifier = Modifier.height(16.dp))

        // Display suggested duration
        Text(
            text = "Suggested duration: $durationMinutes minutes",
            fontSize = 14.sp,
            color = Color.DarkGray
        )

        Spacer(modifier = Modifier.height(24.dp))

        // Timer card
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .background(
                    Color(0xFFF0EAF8),
                    RoundedCornerShape(12.dp)
                )
                .padding(20.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {

            Text(
                text = "Meditation Timer",
                fontSize = 17.sp,
                fontWeight = FontWeight.Medium,
                color = Color(0xFF673AB7)
            )

            Spacer(modifier = Modifier.height(12.dp))

            // Display countdown timer
            Text(
                text = timerText,
                fontSize = 48.sp,
                fontWeight = FontWeight.Bold,
                color = Color.Black
            )

            Spacer(modifier = Modifier.height(16.dp))

            // Start, Pause and Reset buttons
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.Center
            ) {

                // Start or Pause button
                Button(
                    onClick = {
                        isRunning = !isRunning
                    },
                    enabled = remainingSeconds > 0 &&
                            !isCompleted,
                    colors = ButtonDefaults.buttonColors(
                        containerColor = Color(0xFF46598F),
                        contentColor = Color.White
                    )
                ) {

                    Text(
                        if (isRunning) "Pause" else "Start"
                    )
                }

                Spacer(modifier = Modifier.width(12.dp))

                // Reset button
                OutlinedButton(
                    onClick = {

                        // Stop timer and restore original time
                        isRunning = false
                        remainingSeconds = totalSeconds
                    },
                    enabled = !isCompleted
                ) {

                    Text("Reset")
                }
            }

            // Display message when timer finishes
            if (remainingSeconds == 0) {

                Spacer(modifier = Modifier.height(12.dp))

                Text(
                    text = "Your meditation time is complete!",
                    fontSize = 14.sp,
                    color = Color(0xFF388E3C)
                )
            }
        }

        Spacer(modifier = Modifier.height(24.dp))

        // Instructions heading
        Text(
            text = "Step-by-Step Instructions",
            fontSize = 20.sp,
            fontWeight = FontWeight.Bold,
            color = Color.Black
        )

        Spacer(modifier = Modifier.height(16.dp))

        // Display each meditation instruction
        instructions.forEachIndexed { index, instruction ->

            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(
                        Color(0xFFF0EAF8),
                        RoundedCornerShape(8.dp)
                    )
                    .padding(14.dp)
            ) {

                // Display step number
                Text(
                    text = "Step ${index + 1}",
                    fontSize = 16.sp,
                    fontWeight = FontWeight.Bold,
                    color = Color(0xFF673AB7)
                )

                Spacer(modifier = Modifier.height(6.dp))

                // Display instruction
                Text(
                    text = instruction,
                    fontSize = 15.sp,
                    lineHeight = 22.sp,
                    color = Color.Black
                )
            }

            Spacer(modifier = Modifier.height(12.dp))
        }

        Text(
            text = "Stop the exercise if you feel uncomfortable or dizzy.",
            fontSize = 13.sp,
            color = Color.DarkGray
        )

        Spacer(modifier = Modifier.height(20.dp))

        // Complete Session button
        Button(
            onClick = {

                // Stop the timer
                isRunning = false

                // Prevent repeated completion
                isCompleted = true

                // Save completed meditation to Room Database
                meditationViewModel.saveMeditation(
                    meditationName = meditationName,
                    duration = elapsedSeconds
                )

                // Display confirmation message
                Toast.makeText(
                    context,
                    "Session completion recorded!",
                    Toast.LENGTH_SHORT
                ).show()

                // Return to Guided Meditation screen
                onBackClick()
            },

            // Only allow completion after using the timer
            enabled = elapsedSeconds > 0 && !isCompleted,

            modifier = Modifier
                .fillMaxWidth()
                .height(50.dp),

            colors = ButtonDefaults.buttonColors(
                containerColor = Color(0xFF46598F),
                contentColor = Color.White
            ),

            shape = RoundedCornerShape(8.dp)
        ) {

            Text(
                text = "Complete Session",
                fontSize = 16.sp
            )
        }

        Spacer(modifier = Modifier.height(12.dp))

        // Return without saving a session
        OutlinedButton(
            onClick = onBackClick,
            modifier = Modifier.fillMaxWidth()
        ) {

            Text("Back to Meditation")
        }

        Spacer(modifier = Modifier.height(16.dp))
    }
}