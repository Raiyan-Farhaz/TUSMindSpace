package com.example.tusmindspace.screens

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.tusmindspace.R
import com.example.tusmindspace.viewmodel.MoodViewModel
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import java.time.LocalDate
import java.time.Instant
import java.time.ZoneId
import java.time.format.DateTimeFormatter

// Creates the Mood History screen
@Composable
fun MoodHistoryScreen(
    onBackClick: () -> Unit,
    moodViewModel: MoodViewModel
) {

    // Read saved moods from Room Database
    val moods by moodViewModel.allMoods.collectAsState(
        initial = emptyList()
    )

    // Get today's date
    val today = LocalDate.now()

    // Generate the last seven days
    val lastSevenDays = (6 downTo 0).map {
        today.minusDays(it.toLong())
    }

    // Match each day with the latest saved mood
    val weeklyMoodValues = lastSevenDays.map { day ->

        val savedMood = moods.firstOrNull { mood ->

            val moodDate = Instant.ofEpochMilli(mood.date)
                .atZone(ZoneId.systemDefault())
                .toLocalDate()

            moodDate == day
        }

        savedMood?.let { moodToValue(it.mood) }
    }

    // Labels for the vertical axis
    val moodLabels = listOf(
        "Very Happy",
        "Happy",
        "Okay",
        "Sad",
        "Stressed"
    )

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(24.dp)
    ) {

        // UPDATED: Back arrow and screen heading
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically
        ) {

            // Back arrow
            Text(
                text = "←",
                fontSize = 26.sp,
                modifier = Modifier.clickable {
                    onBackClick()
                }
            )

            Spacer(modifier = Modifier.width(15.dp))

            // Screen heading
            Text(
                text = "Mood History",
                style = MaterialTheme.typography.headlineMedium
            )
        }

        Spacer(modifier = Modifier.height(20.dp))

        // Scrollable screen content
        LazyColumn(
            modifier = Modifier.weight(1f)
        ) {

            item {

                Text("Your mood changes over time")

                Spacer(modifier = Modifier.height(16.dp))

                // Mood graph card
                Card(
                    modifier = Modifier.fillMaxWidth()
                ) {

                    Column(
                        modifier = Modifier.padding(12.dp)
                    ) {

                        Text(
                            text = "Last 7 Days",
                            style = MaterialTheme.typography.titleMedium
                        )

                        Spacer(modifier = Modifier.height(16.dp))

                        Row(
                            modifier = Modifier.fillMaxWidth()
                        ) {

                            // Vertical mood labels
                            Column(
                                modifier = Modifier
                                    .width(75.dp)
                                    .height(180.dp)
                                    .padding(vertical = 3.dp),
                                verticalArrangement =
                                    Arrangement.SpaceBetween
                            ) {

                                moodLabels.forEach { label ->

                                    Text(
                                        text = label,
                                        fontSize = 10.sp
                                    )
                                }
                            }

                            // Graph drawing area
                            Canvas(
                                modifier = Modifier
                                    .weight(1f)
                                    .height(180.dp)
                            ) {

                                val padding = 10.dp.toPx()

                                val xStep =
                                    (size.width - padding * 2) / 6f

                                val yStep =
                                    (size.height - padding * 2) / 4f

                                // Draw horizontal grid lines
                                for (i in 0..4) {

                                    val y = padding + i * yStep

                                    drawLine(
                                        color = Color.LightGray,
                                        start = Offset(padding, y),
                                        end = Offset(
                                            size.width - padding,
                                            y
                                        ),
                                        strokeWidth = 1.dp.toPx()
                                    )
                                }

                                // Store the previous mood point
                                var previousPoint: Offset? = null

                                // Plot each saved mood
                                weeklyMoodValues.forEachIndexed {
                                        index, value ->

                                    if (value != null) {

                                        val x =
                                            padding + index * xStep

                                        val y =
                                            padding + (5 - value) * yStep

                                        val currentPoint = Offset(x, y)

                                        // Connect previous and current points
                                        previousPoint?.let { previous ->

                                            drawLine(
                                                color = Color.DarkGray,
                                                start = previous,
                                                end = currentPoint,
                                                strokeWidth = 2.dp.toPx()
                                            )
                                        }

                                        // Draw the mood point
                                        drawCircle(
                                            color = Color.DarkGray,
                                            radius = 4.dp.toPx(),
                                            center = currentPoint
                                        )

                                        previousPoint = currentPoint

                                    } else {

                                        // Leave a gap for missing days
                                        previousPoint = null
                                    }
                                }
                            }
                        }

                        Spacer(modifier = Modifier.height(8.dp))

                        // Horizontal day labels
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(
                                    start = 75.dp,
                                    end = 2.dp
                                ),
                            horizontalArrangement =
                                Arrangement.SpaceBetween
                        ) {

                            lastSevenDays.forEach { day ->

                                Text(
                                    text = day.format(
                                        DateTimeFormatter.ofPattern(
                                            "EEE",
                                            Locale.getDefault()
                                        )
                                    ),
                                    fontSize = 9.sp
                                )
                            }
                        }

                        // Show message if no recent moods exist
                        if (weeklyMoodValues.all { it == null }) {

                            Spacer(modifier = Modifier.height(12.dp))

                            Text(
                                text = "No moods recorded this week.",
                                fontSize = 12.sp
                            )
                        }
                    }
                }

                Spacer(modifier = Modifier.height(24.dp))

                // Recent entries heading
                Text(
                    text = "Recent Entries",
                    style = MaterialTheme.typography.titleLarge
                )

                Spacer(modifier = Modifier.height(12.dp))
            }

            // Display saved moods from Room Database
            if (moods.isEmpty()) {

                item {
                    Text("No moods saved yet.")
                }

            } else {

                items(moods) { mood ->

                    // Convert timestamp into readable date
                    val date = SimpleDateFormat(
                        "dd MMM yyyy, hh:mm a",
                        Locale.getDefault()
                    ).format(Date(mood.date))

                    // Select the correct mood image
                    val moodImage = when (mood.mood) {

                        "Very Happy" -> R.drawable.very_happy
                        "Happy" -> R.drawable.happy
                        "Okay" -> R.drawable.okay
                        "Sad" -> R.drawable.sad
                        "Stressed" -> R.drawable.stressed

                        else -> R.drawable.okay
                    }

                    // Display each mood inside a card
                    Card(
                        modifier = Modifier.fillMaxWidth()
                    ) {

                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(16.dp),
                            verticalAlignment =
                                Alignment.CenterVertically
                        ) {

                            // Mood image
                            Image(
                                painter = painterResource(moodImage),
                                contentDescription = mood.mood,
                                modifier = Modifier.size(45.dp)
                            )

                            Spacer(modifier = Modifier.width(16.dp))

                            // Mood name and date
                            Column {

                                Text(
                                    text = mood.mood,
                                    style = MaterialTheme
                                        .typography.titleMedium
                                )

                                Spacer(
                                    modifier = Modifier.height(4.dp)
                                )

                                Text(
                                    text = date,
                                    style = MaterialTheme
                                        .typography.bodySmall
                                )
                            }
                        }
                    }

                    Spacer(modifier = Modifier.height(12.dp))
                }
            }
        }

        Spacer(modifier = Modifier.height(16.dp))

        // Return to Mood Tracker
        Button(
            onClick = onBackClick,
            modifier = Modifier.fillMaxWidth()
        ) {

            Text("Back to Mood Tracker")
        }
    }
}

// Convert mood names into numbers for the graph
private fun moodToValue(mood: String): Int? {

    return when (mood) {

        "Very Happy" -> 5
        "Happy" -> 4
        "Okay" -> 3
        "Sad" -> 2
        "Stressed" -> 1

        else -> null
    }
}