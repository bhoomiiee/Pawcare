package com.pawcare.app.vaccinations

import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.pawcare.app.data.models.Vaccination
import com.pawcare.app.data.repository.VaccinationRepository
import kotlinx.coroutines.launch

class VaccinationViewModel : ViewModel() {

    private val repo = VaccinationRepository()

    private val _vaccinations = MutableLiveData<List<Vaccination>>()
    val vaccinations: LiveData<List<Vaccination>> = _vaccinations

    private val _error = MutableLiveData<String?>()
    val error: LiveData<String?> = _error

    fun loadVaccinations(petId: String) {
        viewModelScope.launch {
            runCatching { repo.getVaccinations(petId) }
                .onSuccess { _vaccinations.value = it }
                .onFailure { _error.value = it.message }
        }
    }

    fun deleteVaccination(vaxId: String) {
        viewModelScope.launch {
            runCatching { repo.deleteVaccination(vaxId) }
                .onFailure { _error.value = it.message }
        }
    }

    suspend fun addVaccination(vax: Vaccination): Result<Vaccination> =
        runCatching { repo.addVaccination(vax) }

    suspend fun updateVaccination(vax: Vaccination): Result<Unit> =
        runCatching { repo.updateVaccination(vax) }
}
