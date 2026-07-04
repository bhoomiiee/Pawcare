package com.pawcare.app.data.repository

import com.pawcare.app.data.SupabaseClient
import com.pawcare.app.data.models.HealthNote
import io.github.jan.supabase.postgrest.from
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

class HealthNoteRepository {

    suspend fun getNotes(petId: String): List<HealthNote> = withContext(Dispatchers.IO) {
        SupabaseClient.client.from("health_notes")
            .select { filter { eq("pet_id", petId) } }
            .decodeList()
    }

    suspend fun addNote(note: HealthNote): HealthNote = withContext(Dispatchers.IO) {
        SupabaseClient.client.from("health_notes")
            .insert(note) { select() }
            .decodeSingle()
    }

    suspend fun updateNote(note: HealthNote) = withContext(Dispatchers.IO) {
        SupabaseClient.client.from("health_notes")
            .update(note) { filter { eq("id", note.id) } }
    }

    suspend fun deleteNote(noteId: String) = withContext(Dispatchers.IO) {
        SupabaseClient.client.from("health_notes")
            .delete { filter { eq("id", noteId) } }
    }
}
