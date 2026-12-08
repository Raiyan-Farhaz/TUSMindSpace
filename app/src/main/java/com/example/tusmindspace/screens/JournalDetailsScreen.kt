package com.example.tusmindspace.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.tusmindspace.viewmodel.JournalViewModel
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

// Screen that displays a complete journal entry
@Composable
fun JournalDetailsScreen(
    journalId: Int,
    onBackClick: () -> Unit,
    journalViewModel: JournalViewModel
) {

    // Retrieve the selected journal from Room Database
    val journalFlow = remember(journalId, journalViewModel) {
        journalViewModel.getJournalById(journalId)
    }

    val journal by journalFlow.collectAsState(
        initial = null
    )

    // Format the saved date and time
    val dateFormat = remember {
        SimpleDateFormat(
            "dd MMM yyyy, hh:mm a",
            Locale.getDefault()
        )
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(Color.White)
            .padding(20.dp)
    ) {

        // Top row: back arrow and screen title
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
                text = "Journal Details",
                fontSize = 23.sp,
                fontWeight = FontWeight.Medium,
                color = Color.Black
            )
        }

        Spacer(modifier = Modifier.height(24.dp))

        // Check whether the journal is available
        val selectedJournal = journal

        if (selectedJournal != null) {

            // Scrollable journal content
            Column(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxWidth()
                    .verticalScroll(rememberScrollState())
            ) {

                // Display journal title
                Text(
                    text = selectedJournal.title,
                    fontSize = 24.sp,
                    fontWeight = FontWeight.Bold,
                    color = Color.Black
                )

                Spacer(modifier = Modifier.height(12.dp))

                // Display date and time
                Text(
                    text = dateFormat.format(
                        Date(selectedJournal.date)
                    ),
                    fontSize = 13.sp,
                    color = Color(0xFF673AB7)
                )

                Spacer(modifier = Modifier.height(20.dp))

                HorizontalDivider(
                    color = Color.LightGray
                )

                Spacer(modifier = Modifier.height(20.dp))

                // Description heading
                Text(
                    text = "Description",
                    fontSize = 17.sp,
                    fontWeight = FontWeight.Bold,
                    color = Color.Black
                )

                Spacer(modifier = Modifier.height(12.dp))

                // Display the complete journal description
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(
                            Color(0xFFF0EAF8),
                            RoundedCornerShape(8.dp)
                        )
                        .padding(16.dp)
                ) {

                    Text(
                        text = selectedJournal.content,
                        fontSize = 16.sp,
                        lineHeight = 24.sp,
                        color = Color.Black
                    )
                }
            }

        } else {

            Text(
                text = "Loading journal or entry unavailable.",
                fontSize = 15.sp,
                color = Color.Gray
            )

            Spacer(modifier = Modifier.weight(1f))
        }

        Spacer(modifier = Modifier.height(20.dp))

        // Return to Journal History
        Button(
            onClick = onBackClick,
            modifier = Modifier
                .fillMaxWidth(0.75f)
                .align(Alignment.CenterHorizontally),
            colors = ButtonDefaults.buttonColors(
                containerColor = Color(0xFFD9D9D9),
                contentColor = Color.Black
            ),
            shape = RoundedCornerShape(4.dp)
        ) {

            Text("Back to History")
        }
    }
}

