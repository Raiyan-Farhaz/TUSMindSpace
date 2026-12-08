package com.example.tusmindspace.screens

import android.widget.Toast
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.tusmindspace.R
import com.example.tusmindspace.viewmodel.JournalViewModel

// NEW: Scrolling and state imports
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.runtime.saveable.rememberSaveable

// This function creates the Personal Journal screen
@Composable
fun JournalScreen(
    onBackClick: () -> Unit,
    onHistoryClick: () -> Unit,
    journalViewModel: JournalViewModel
) {

    // NEW: Temporarily stores the journal title
    var journalTitle by rememberSaveable {
        mutableStateOf("")
    }

    // Temporarily stores what the user types
    var journalText by rememberSaveable {
        mutableStateOf("")
    }

    // Get context to display Toast messages
    val context = LocalContext.current

    // Column arranges everything vertically
    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(Color.White)
            .verticalScroll(rememberScrollState())
            .padding(20.dp)
    ) {

        // Top row: back arrow and screen title
        Row(
            verticalAlignment = Alignment.CenterVertically
        ) {

            // Clickable back arrow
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
                text = "Personal Journal",
                fontSize = 23.sp,
                fontWeight = FontWeight.Medium,
                color = Color.Black
            )
        }

        Spacer(modifier = Modifier.height(24.dp))

        // Description below the title
        Text(
            text = "Write down your thoughts, feelings or anything on your mind",
            fontSize = 14.sp,
            color = Color.Black
        )

        Spacer(modifier = Modifier.height(24.dp))

        // Journal prompt box
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .background(
                    Color(0xFFF0EAF8),
                    RoundedCornerShape(8.dp)
                )
                .padding(14.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {

            // Display light bulb image from drawable
            Image(
                painter = painterResource(id = R.drawable.light_img),
                contentDescription = "Journal Prompt",
                modifier = Modifier.size(32.dp)
            )

            Spacer(modifier = Modifier.width(10.dp))

            // Prompt text
            Column {

                Text(
                    text = "Journal Prompt:",
                    fontSize = 15.sp,
                    fontWeight = FontWeight.Bold,
                    color = Color(0xFF673AB7)
                )

                Text(
                    text = "What made you feel good today?",
                    fontSize = 14.sp,
                    color = Color.Black
                )
            }
        }

        Spacer(modifier = Modifier.height(24.dp))

        // NEW: Journal title label
        Text(
            text = "Journal Title",
            fontSize = 16.sp,
            fontWeight = FontWeight.Medium,
            color = Color.Black
        )

        Spacer(modifier = Modifier.height(8.dp))

        // NEW: Journal title input field
        OutlinedTextField(
            value = journalTitle,
            onValueChange = {
                journalTitle = it
            },
            placeholder = {
                Text(
                    text = "Enter a title...",
                    color = Color.DarkGray
                )
            },
            singleLine = true,
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(4.dp),
            colors = OutlinedTextFieldDefaults.colors(
                focusedContainerColor = Color(0xFFD9D9D9),
                unfocusedContainerColor = Color(0xFFD9D9D9),
                focusedTextColor = Color.Black,
                unfocusedTextColor = Color.Black
            )
        )

        Spacer(modifier = Modifier.height(16.dp))

        // NEW: Journal description label
        Text(
            text = "Description",
            fontSize = 16.sp,
            fontWeight = FontWeight.Medium,
            color = Color.Black
        )

        Spacer(modifier = Modifier.height(8.dp))

        // Large journal writing box
        OutlinedTextField(
            value = journalText,
            onValueChange = {
                journalText = it
            },
            placeholder = {
                Text(
                    text = "Start writing here...",
                    color = Color.DarkGray
                )
            },
            modifier = Modifier
                .fillMaxWidth()
                .height(220.dp),
            shape = RoundedCornerShape(4.dp),
            colors = OutlinedTextFieldDefaults.colors(
                focusedContainerColor = Color(0xFFD9D9D9),
                unfocusedContainerColor = Color(0xFFD9D9D9),
                focusedTextColor = Color.Black,
                unfocusedTextColor = Color.Black
            )
        )

        Spacer(modifier = Modifier.height(28.dp))

        // Save Entry button - connected to Room Database
        Button(
            onClick = {

                // NEW: Check both title and description
                if (
                    journalTitle.isNotBlank() &&
                    journalText.isNotBlank()
                ) {

                    // UPDATED: Save title and text using ViewModel
                    journalViewModel.saveJournal(
                        journalTitle,
                        journalText
                    )

                    // Display confirmation message
                    Toast.makeText(
                        context,
                        "Journal entry saved!",
                        Toast.LENGTH_SHORT
                    ).show()

                    // NEW: Clear both input fields
                    journalTitle = ""
                    journalText = ""

                } else {

                    // Display message if either field is empty
                    Toast.makeText(
                        context,
                        "Please enter a title and description!",
                        Toast.LENGTH_SHORT
                    ).show()
                }
            },
            modifier = Modifier
                .fillMaxWidth(0.75f)
                .align(Alignment.CenterHorizontally),
            colors = ButtonDefaults.buttonColors(
                containerColor = Color(0xFFD9D9D9),
                contentColor = Color.Black
            ),
            shape = RoundedCornerShape(4.dp)
        ) {
            Text("Save Entry")
        }

        Spacer(modifier = Modifier.height(12.dp))

        // View Journal History button
        Button(
            onClick = {

                // Navigate to Journal History screen
                onHistoryClick()
            },
            modifier = Modifier
                .fillMaxWidth(0.75f)
                .align(Alignment.CenterHorizontally),
            colors = ButtonDefaults.buttonColors(
                containerColor = Color(0xFFD9D9D9),
                contentColor = Color.Black
            ),
            shape = RoundedCornerShape(4.dp)
        ) {
            Text("View Journal History")
        }
    }
}