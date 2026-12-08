package com.example.tusmindspace.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.tusmindspace.database.JournalDao
import com.example.tusmindspace.database.JournalEntity
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.launch

// ViewModel connects the Journal screens to the database
class JournalViewModel(
    private val journalDao: JournalDao
) : ViewModel() {

    // Get all saved journal entries from Room Database
    val allJournals: Flow<List<JournalEntity>> =
        journalDao.getAllJournals()

    // NEW: Get a specific journal using its ID
    fun getJournalById(journalId: Int): Flow<JournalEntity?> {
        return journalDao.getJournalById(journalId)
    }

    // UPDATED: Save the journal title and text
    fun saveJournal(journalTitle: String, journalText: String) {

        // Don't save an empty journal entry
        if (journalTitle.isBlank() || journalText.isBlank()) return

        // Run database operation in a coroutine
        viewModelScope.launch {

            // Create a new journal record
            val newJournal = JournalEntity(
                title = journalTitle.trim(),
                content = journalText.trim()
            )

            // Insert the journal into the database
            journalDao.insertJournal(newJournal)
        }
    }
}