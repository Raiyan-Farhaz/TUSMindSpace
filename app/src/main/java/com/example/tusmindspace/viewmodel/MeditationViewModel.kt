package com.example.tusmindspace.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.tusmindspace.database.MeditationDao
import com.example.tusmindspace.database.MeditationEntity
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.launch

// ViewModel connects meditation screens to Room Database
class MeditationViewModel(
    private val meditationDao: MeditationDao
) : ViewModel() {

    // Get all completed meditation sessions
    val allMeditations: Flow<List<MeditationEntity>> =
        meditationDao.getAllMeditations()

    // Save a completed meditation session
    fun saveMeditation(
        meditationName: String,
        duration: Int
    ) {

        // Validate the meditation name and duration
        if (meditationName.isBlank() || duration <= 0) return

        // Run database operation in a coroutine
        viewModelScope.launch {

            // Create a new meditation record
            val newMeditation = MeditationEntity(
                meditationName = meditationName,
                duration = duration
            )

            // Insert the meditation into Room Database
            meditationDao.insertMeditation(newMeditation)
        }
    }
}