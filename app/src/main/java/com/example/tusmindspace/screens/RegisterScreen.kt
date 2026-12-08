package com.example.tusmindspace.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.google.firebase.auth.FirebaseAuth

// NEW: Firebase user profile
import com.google.firebase.auth.UserProfileChangeRequest

@Composable
fun RegisterScreen(
    onRegisterSuccess: () -> Unit,
    onLoginClick: () -> Unit
) {

    // Firebase Authentication
    val auth = remember { FirebaseAuth.getInstance() }

    // NEW: Store user's full name
    var fullName by remember { mutableStateOf("") }

    // Store user input
    var email by remember { mutableStateOf("") }
    var password by remember { mutableStateOf("") }
    var confirmPassword by remember { mutableStateOf("") }
    var message by remember { mutableStateOf("") }
    var loading by remember { mutableStateOf(false) }

    // NEW: Remember account if profile saving needs a retry
    var accountCreated by remember { mutableStateOf(false) }

    // NEW: Save name to Firebase user profile
    fun saveUserName() {

        val user = auth.currentUser

        if (user == null) {
            loading = false
            message = "Unable to access your account."
            return
        }

        val profileUpdates = UserProfileChangeRequest.Builder()
            .setDisplayName(fullName.trim())
            .build()

        user.updateProfile(profileUpdates)
            .addOnCompleteListener { profileTask ->

                loading = false

                if (profileTask.isSuccessful) {

                    // Open Home after saving the name
                    onRegisterSuccess()

                } else {

                    message = "Account created, but name could not be saved. Please retry."
                }
            }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(Color.White)
            .verticalScroll(rememberScrollState())
            .padding(24.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {

        Text(
            text = "TUSMindSpace",
            fontSize = 30.sp,
            color = Color(0xFF6750A4)
        )

        Spacer(modifier = Modifier.height(12.dp))

        Text(
            text = "Create Account",
            fontSize = 22.sp,
            color = Color.Black
        )

        Spacer(modifier = Modifier.height(24.dp))

        // NEW: Full Name field
        OutlinedTextField(
            value = fullName,
            onValueChange = { fullName = it },
            label = { Text("Full Name") },
            singleLine = true,
            enabled = !loading,
            modifier = Modifier.fillMaxWidth()
        )

        Spacer(modifier = Modifier.height(12.dp))

        // Email field
        OutlinedTextField(
            value = email,
            onValueChange = { email = it },
            label = { Text("Email") },
            singleLine = true,
            enabled = !loading && !accountCreated,
            modifier = Modifier.fillMaxWidth()
        )

        Spacer(modifier = Modifier.height(12.dp))

        // Password field
        OutlinedTextField(
            value = password,
            onValueChange = { password = it },
            label = { Text("Password") },
            visualTransformation = PasswordVisualTransformation(),
            singleLine = true,
            enabled = !loading && !accountCreated,
            modifier = Modifier.fillMaxWidth()
        )

        Spacer(modifier = Modifier.height(12.dp))

        // Confirm password field
        OutlinedTextField(
            value = confirmPassword,
            onValueChange = { confirmPassword = it },
            label = { Text("Confirm Password") },
            visualTransformation = PasswordVisualTransformation(),
            singleLine = true,
            enabled = !loading && !accountCreated,
            modifier = Modifier.fillMaxWidth()
        )

        Spacer(modifier = Modifier.height(20.dp))

        // Register button
        Button(
            enabled = !loading,
            onClick = {

                // Validate all fields
                if (fullName.isBlank() || email.isBlank()
                    || password.isBlank()
                    || confirmPassword.isBlank()
                ) {

                    message = "Please complete all fields"

                } else if (password.length < 6) {

                    message = "Password must contain at least 6 characters"

                } else if (password != confirmPassword) {

                    message = "Passwords do not match"

                } else {

                    loading = true
                    message = ""

                    // Retry saving name if account already exists
                    if (accountCreated) {

                        saveUserName()

                    } else {

                        // Create Firebase account
                        auth.createUserWithEmailAndPassword(
                            email.trim(),
                            password
                        ).addOnCompleteListener { task ->

                            if (task.isSuccessful) {

                                accountCreated = true

                                // NEW: Save name before opening Home
                                saveUserName()

                            } else {

                                loading = false
                                message = "Registration failed. Please try again."
                            }
                        }
                    }
                }
            },
            modifier = Modifier.fillMaxWidth()
        ) {

            Text(
                when {
                    loading -> "Registering..."
                    accountCreated -> "Retry Saving Name"
                    else -> "Register"
                }
            )
        }

        Spacer(modifier = Modifier.height(10.dp))

        // Return to login screen
        TextButton(
            onClick = onLoginClick,
            enabled = !loading && !accountCreated
        ) {

            Text("Already have an account? Login")
        }

        // Display error message
        Text(
            text = message,
            color = Color.Red
        )
    }
}