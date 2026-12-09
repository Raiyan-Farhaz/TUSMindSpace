package com.example.tusmindspace.screens

import android.content.Intent
import android.content.ActivityNotFoundException
import android.net.Uri
import android.widget.Toast
import androidx.compose.ui.platform.LocalContext

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.tusmindspace.R

import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.ui.draw.clip

// NEW: Google Maps imports
import com.google.android.gms.maps.model.CameraPosition
import com.google.android.gms.maps.model.LatLng
import com.google.maps.android.compose.GoogleMap
import com.google.maps.android.compose.Marker
import com.google.maps.android.compose.MarkerState
import com.google.maps.android.compose.MapUiSettings
import com.google.maps.android.compose.rememberCameraPositionState

// Creates the Wellbeing Resources screen
@Composable
fun WellbeingResourcesScreen(onBackClick: () -> Unit) {

    val context = LocalContext.current

    // NEW: Approximate TUS Moylish location
    val tusLocation = LatLng(52.6747, -8.6490)

    // NEW: Initial map position and zoom level
    val cameraPositionState = rememberCameraPositionState {
        position = CameraPosition.fromLatLngZoom(
            tusLocation,
            14f
        )
    }

    // Function to open the phone dialler
    fun openDialler(phoneNumber: String) {

        val intent = Intent(
            Intent.ACTION_DIAL,
            Uri.parse("tel:$phoneNumber")
        )

        try {
            context.startActivity(intent)

        } catch (e: ActivityNotFoundException) {

            Toast.makeText(
                context,
                "Phone dialler is not available",
                Toast.LENGTH_SHORT
            ).show()
        }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(Color.White)
            .verticalScroll(rememberScrollState())
            .padding(20.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {

        // Back arrow and screen title
        Row(
            modifier = Modifier.fillMaxWidth(),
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

            Spacer(modifier = Modifier.width(15.dp))

            Text(
                text = "Wellbeing Resources",
                fontSize = 22.sp,
                fontWeight = FontWeight.Medium,
                color = Color.Black
            )
        }

        Spacer(modifier = Modifier.height(30.dp))

        // Location icon
        Image(
            painter = painterResource(id = R.drawable.location),
            contentDescription = "Location icon",
            modifier = Modifier.size(55.dp)
        )

        Spacer(modifier = Modifier.height(22.dp))

        // Description
        Text(
            text = "Find nearby support services at TUS and in Limerick.",
            fontSize = 15.sp,
            color = Color.Black,
            textAlign = TextAlign.Center
        )

        Spacer(modifier = Modifier.height(30.dp))

        // NEW: Interactive Google Maps
        GoogleMap(
            modifier = Modifier
                .fillMaxWidth()
                .height(250.dp)
                .clip(RoundedCornerShape(10.dp)),

            cameraPositionState = cameraPositionState,

            uiSettings = MapUiSettings(
                zoomControlsEnabled = true
            )
        ) {

            // NEW: TUS Moylish marker
            Marker(
                state = MarkerState(
                    position = tusLocation
                ),
                title = "TUS Moylish Campus",
                snippet = "Student support and wellbeing services"
            )
        }

        Spacer(modifier = Modifier.height(10.dp))

        // NEW: Map instructions
        Text(
            text = "Tap a map marker to view location information.",
            fontSize = 12.sp,
            color = Color.DarkGray,
            textAlign = TextAlign.Center
        )

        Spacer(modifier = Modifier.height(30.dp))

        // Contact Us heading
        Text(
            text = "Contact Us",
            fontSize = 22.sp,
            fontWeight = FontWeight.Bold,
            color = Color.Black
        )

        Spacer(modifier = Modifier.height(10.dp))

        Text(
            text = "Contact TUS for support and guidance.",
            fontSize = 14.sp,
            color = Color.DarkGray
        )

        Spacer(modifier = Modifier.height(20.dp))

        // TUS contact card
        ContactCard(
            title = "TUS Moylish Reception",
            phoneNumber = "061 293000",
            onClick = {
                openDialler("+35361293000")
            }
        )

        Spacer(modifier = Modifier.height(15.dp))

        // Counselling contact card
        ContactCard(
            title = "Counselling Services",
            phoneNumber = "061 293129",
            onClick = {
                openDialler("+35361293129")
            }
        )

        Spacer(modifier = Modifier.height(15.dp))

        // Instructions for the user
        Text(
            text = "Tap a contact to open your phone dialler.",
            fontSize = 12.sp,
            color = Color.DarkGray,
            textAlign = TextAlign.Center
        )

        Spacer(modifier = Modifier.height(24.dp))
    }
}

// Reusable contact card
@Composable
fun ContactCard(
    title: String,
    phoneNumber: String,
    onClick: () -> Unit
) {

    Card(
        onClick = onClick,
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(10.dp),
        colors = CardDefaults.cardColors(
            containerColor = Color(0xFFF0EAF8)
        )
    ) {

        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(18.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {

            Column(
                modifier = Modifier.weight(1f)
            ) {

                // Contact name
                Text(
                    text = title,
                    fontSize = 16.sp,
                    fontWeight = FontWeight.Medium,
                    color = Color.Black
                )

                Spacer(modifier = Modifier.height(6.dp))

                // Contact phone number
                Text(
                    text = phoneNumber,
                    fontSize = 14.sp,
                    color = Color.DarkGray
                )
            }

            // Phone symbol
            Text(
                text = "☎",
                fontSize = 26.sp,
                color = Color(0xFF46598F)
            )
        }
    }
}