package com.pawcare.app.data.repository

import com.pawcare.app.data.SupabaseClient
import com.pawcare.app.data.models.VetAppointment
import io.github.jan.supabase.postgrest.from
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

class VetRepository {

    suspend fun getAppointments(petId: String): List<VetAppointment> = withContext(Dispatchers.IO) {
        SupabaseClient.client.from("vet_appointments")
            .select { filter { eq("pet_id", petId) } }
            .decodeList()
    }

    suspend fun addAppointment(appt: VetAppointment): VetAppointment = withContext(Dispatchers.IO) {
        SupabaseClient.client.from("vet_appointments")
            .insert(appt) { select() }
            .decodeSingle()
    }

    suspend fun updateAppointment(appt: VetAppointment) = withContext(Dispatchers.IO) {
        SupabaseClient.client.from("vet_appointments")
            .update(appt) { filter { eq("id", appt.id) } }
    }

    suspend fun deleteAppointment(apptId: String) = withContext(Dispatchers.IO) {
        SupabaseClient.client.from("vet_appointments")
            .delete { filter { eq("id", apptId) } }
    }
}
