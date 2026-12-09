package com.example.tusmindspace.screens

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.tusmindspace.R

@Composable
fun MeditationScreen(
    onBackClick: () -> Unit,
    onHistoryClick: () -> Unit,

    // Open selected meditation
    onMeditationClick: (String) -> Unit
) {

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(Color.White)
            .verticalScroll(rememberScrollState())
            .padding(24.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {

        // Back arrow and screen title
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically
        ) {

            // Click arrow to return to Home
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
                text = "Guided Meditation",
                style = MaterialTheme.typography.headlineMedium,
                color = Color.Black
            )
        }

        Spacer(modifier = Modifier.height(16.dp))

        // Display meditation image
        Image(
            painter = painterResource(
                id = R.drawable.guided_meditation
            ),
            contentDescription = "Guided Meditation",
            modifier = Modifier.size(100.dp)
        )

        Spacer(modifier = Modifier.height(12.dp))

        // Description
        Text(
            text = "Take a short break and relax with a guided exercise",
            color = Color.Black
        )

        Spacer(modifier = Modifier.height(32.dp))

        // First exercise card
        MeditationCard(
            name = "Breathing Exercise",
            duration = "5 mins",
            onClick = {
                onMeditationClick("Breathing Exercise")
            }
        )

        Spacer(modifier = Modifier.height(16.dp))

        // Second exercise card
        MeditationCard(
            name = "Relaxation",
            duration = "10 mins",
            onClick = {
                onMeditationClick("Relaxation")
            }
        )

        Spacer(modifier = Modifier.height(16.dp))

        // Third exercise card
        MeditationCard(
            name = "Stress Relief",
            duration = "10 mins",
            onClick = {
                onMeditationClick("Stress Relief")
            }
        )

        Spacer(modifier = Modifier.height(32.dp))

        // Open Meditation History
        Button(onClick = onHistoryClick) {
            Text("View Meditation History")
        }

        Spacer(modifier = Modifier.height(12.dp))

        // Return to Home
        Button(onClick = onBackClick) {
            Text("Back to Home")
        }
    }
}

// Reusable card for meditation exercises
@Composable
fun MeditationCard(
    name: String,
    duration: String,
    onClick: () -> Unit
) {

    // UPDATED: Material 3 Card component
    Card(
        onClick = onClick,
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(10.dp),
        colors = CardDefaults.cardColors(
            containerColor = Color.LightGray
        )
    ) {

        // Arrange card contents horizontally
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(18.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {

            // Play symbol
            Text(
                text = "▶",
                color = Color.Black
            )

            Spacer(modifier = Modifier.width(10.dp))

            // Exercise name
            Text(
                text = name,
                modifier = Modifier.weight(1f),
                color = Color.Black
            )

            // Duration
            Text(
                text = duration,
                color = Color.Black
            )

            Spacer(modifier = Modifier.width(8.dp))

            // Arrow
            Text(
                text = "→",
                color = Color.Black
            )
        }
    }
}