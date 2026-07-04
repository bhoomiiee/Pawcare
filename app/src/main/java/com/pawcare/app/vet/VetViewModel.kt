package com.pawcare.app.vet

import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.pawcare.app.data.models.VetAppointment
import com.pawcare.app.data.repository.VetRepository
import kotlinx.coroutines.launch

class VetViewModel : ViewModel() {

    private val repo = VetRepository()

    private val _appointments = MutableLiveData<List<VetAppointment>>()
    val appointments: LiveData<List<VetAppointment>> = _appointments

    private val _error = MutableLiveData<String?>()
    val error: LiveData<String?> = _error

    fun loadAppointments(petId: String) {
        viewModelScope.launch {
            runCatching { repo.getAppointments(petId) }
                .onSuccess { _appointments.value = it }
                .onFailure { _error.value = it.message }
        }
    }

    fun deleteAppointment(apptId: String) {
        viewModelScope.launch {
            runCatching { repo.deleteAppointment(apptId) }
                .onFailure { _error.value = it.message }
        }
    }

    suspend fun addAppointment(appt: VetAppointment): Result<VetAppointment> =
        runCatching { repo.addAppointment(appt) }

    suspend fun updateAppointment(appt: VetAppointment): Result<Unit> =
        runCatching { repo.updateAppointment(appt) }
}
