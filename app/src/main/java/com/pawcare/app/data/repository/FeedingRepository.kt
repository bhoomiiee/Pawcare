package com.pawcare.app.data.repository

import com.pawcare.app.data.SupabaseClient
import com.pawcare.app.data.models.FeedingSchedule
import io.github.jan.supabase.postgrest.from
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

class FeedingRepository {

    suspend fun getFeedings(petId: String): List<FeedingSchedule> = withContext(Dispatchers.IO) {
        SupabaseClient.client.from("feeding_schedule")
            .select { filter { eq("pet_id", petId) } }
            .decodeList()
    }

    suspend fun addFeeding(feeding: FeedingSchedule): FeedingSchedule = withContext(Dispatchers.IO) {
        SupabaseClient.client.from("feeding_schedule")
            .insert(feeding) { select() }
            .decodeSingle()
    }

    suspend fun updateFeeding(feeding: FeedingSchedule) = withContext(Dispatchers.IO) {
        SupabaseClient.client.from("feeding_schedule")
            .update(feeding) { filter { eq("id", feeding.id) } }
    }

    suspend fun deleteFeeding(feedingId: String) = withContext(Dispatchers.IO) {
        SupabaseClient.client.from("feeding_schedule")
            .delete { filter { eq("id", feedingId) } }
    }
}
