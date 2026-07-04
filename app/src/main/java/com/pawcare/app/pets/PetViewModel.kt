package com.pawcare.app.pets

import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.pawcare.app.data.models.Pet
import com.pawcare.app.data.repository.PetRepository
import kotlinx.coroutines.launch

class PetViewModel : ViewModel() {

    private val repo = PetRepository()

    private val _pets = MutableLiveData<List<Pet>>()
    val pets: LiveData<List<Pet>> = _pets

    private val _loading = MutableLiveData<Boolean>()
    val loading: LiveData<Boolean> = _loading

    private val _error = MutableLiveData<String?>()
    val error: LiveData<String?> = _error

    private val _selectedPet = MutableLiveData<Pet?>()
    val selectedPet: LiveData<Pet?> = _selectedPet

    fun loadPets() {
        viewModelScope.launch {
            _loading.value = true
            runCatching { repo.getPets() }
                .onSuccess { _pets.value = it }
                .onFailure { _error.value = it.message }
            _loading.value = false
        }
    }

    fun loadPet(petId: String) {
        viewModelScope.launch {
            _loading.value = true
            runCatching { repo.getPetById(petId) }
                .onSuccess { _selectedPet.value = it }
                .onFailure { _error.value = it.message }
            _loading.value = false
        }
    }

    suspend fun addPet(pet: Pet): Result<Pet> = runCatching { repo.addPet(pet) }

    suspend fun updatePet(pet: Pet): Result<Unit> = runCatching { repo.updatePet(pet) }

    suspend fun deletePet(petId: String): Result<Unit> = runCatching { repo.deletePet(petId) }

    suspend fun uploadPhoto(petId: String, bytes: ByteArray, mime: String): Result<String> =
        runCatching { repo.uploadPhoto(petId, bytes, mime) }
}
