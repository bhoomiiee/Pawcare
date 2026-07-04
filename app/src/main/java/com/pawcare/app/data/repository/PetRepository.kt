package com.pawcare.app.data.repository

import com.pawcare.app.data.SupabaseClient
import com.pawcare.app.data.models.Pet
import io.github.jan.supabase.postgrest.from
import io.github.jan.supabase.storage.storage
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.util.UUID

class PetRepository {

    suspend fun getPets(): List<Pet> = withContext(Dispatchers.IO) {
        SupabaseClient.client.from("pets")
            .select()
            .decodeList()
    }

    suspend fun getPetById(petId: String): Pet = withContext(Dispatchers.IO) {
        SupabaseClient.client.from("pets")
            .select { filter { eq("id", petId) } }
            .decodeSingle()
    }

    suspend fun addPet(pet: Pet): Pet = withContext(Dispatchers.IO) {
        SupabaseClient.client.from("pets")
            .insert(pet) { select() }   // select() makes Supabase return the inserted row
            .decodeSingle()
    }

    suspend fun updatePet(pet: Pet) = withContext(Dispatchers.IO) {
        SupabaseClient.client.from("pets")
            .update(pet) { filter { eq("id", pet.id) } }
    }

    suspend fun deletePet(petId: String) = withContext(Dispatchers.IO) {
        SupabaseClient.client.from("pets")
            .delete { filter { eq("id", petId) } }
    }

    suspend fun uploadPhoto(petId: String, imageBytes: ByteArray, mimeType: String): String =
        withContext(Dispatchers.IO) {
            val fileName = "pets/$petId/${UUID.randomUUID()}.jpg"
            SupabaseClient.client.storage.from("pet-photos")
                .upload(fileName, imageBytes) { upsert = true }
            SupabaseClient.client.storage.from("pet-photos")
                .publicUrl(fileName)
        }
}
