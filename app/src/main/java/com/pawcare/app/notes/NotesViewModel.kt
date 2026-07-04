package com.pawcare.app.notes

import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.pawcare.app.data.models.HealthNote
import com.pawcare.app.data.repository.HealthNoteRepository
import kotlinx.coroutines.launch

class NotesViewModel : ViewModel() {

    private val repo = HealthNoteRepository()

    private val _notes = MutableLiveData<List<HealthNote>>()
    val notes: LiveData<List<HealthNote>> = _notes

    private val _error = MutableLiveData<String?>()
    val error: LiveData<String?> = _error

    fun loadNotes(petId: String) {
        viewModelScope.launch {
            runCatching { repo.getNotes(petId) }
                .onSuccess { _notes.value = it }
                .onFailure { _error.value = it.message }
        }
    }

    fun deleteNote(noteId: String) {
        viewModelScope.launch {
            runCatching { repo.deleteNote(noteId) }
                .onFailure { _error.value = it.message }
        }
    }

    suspend fun addNote(note: HealthNote): Result<HealthNote> = runCatching { repo.addNote(note) }

    suspend fun updateNote(note: HealthNote): Result<Unit> = runCatching { repo.updateNote(note) }
}
