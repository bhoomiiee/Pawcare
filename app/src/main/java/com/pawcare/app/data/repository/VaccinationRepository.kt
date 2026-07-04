package com.pawcare.app.data.repository

import com.pawcare.app.data.SupabaseClient
import com.pawcare.app.data.models.Vaccination
import io.github.jan.supabase.postgrest.from
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

class VaccinationRepository {

    suspend fun getVaccinations(petId: String): List<Vaccination> = withContext(Dispatchers.IO) {
        SupabaseClient.client.from("vaccinations")
            .select { filter { eq("pet_id", petId) } }
            .decodeList()
    }

    suspend fun addVaccination(vax: Vaccination): Vaccination = withContext(Dispatchers.IO) {
        SupabaseClient.client.from("vaccinations")
            .insert(vax) { select() }
            .decodeSingle()
    }

    suspend fun updateVaccination(vax: Vaccination) = withContext(Dispatchers.IO) {
        SupabaseClient.client.from("vaccinations")
            .update(vax) { filter { eq("id", vax.id) } }
    }

    suspend fun deleteVaccination(vaxId: String) = withContext(Dispatchers.IO) {
        SupabaseClient.client.from("vaccinations")
            .delete { filter { eq("id", vaxId) } }
    }
}
