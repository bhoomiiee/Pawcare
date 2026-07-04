package com.pawcare.app.feeding

import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.pawcare.app.data.models.FeedingSchedule
import com.pawcare.app.data.repository.FeedingRepository
import kotlinx.coroutines.launch

class FeedingViewModel : ViewModel() {

    private val repo = FeedingRepository()

    private val _feedings = MutableLiveData<List<FeedingSchedule>>()
    val feedings: LiveData<List<FeedingSchedule>> = _feedings

    private val _error = MutableLiveData<String?>()
    val error: LiveData<String?> = _error

    fun loadFeedings(petId: String) {
        viewModelScope.launch {
            runCatching { repo.getFeedings(petId) }
                .onSuccess { _feedings.value = it }
                .onFailure { _error.value = it.message }
        }
    }

    fun deleteFeeding(feedingId: String) {
        viewModelScope.launch {
            runCatching { repo.deleteFeeding(feedingId) }
                .onFailure { _error.value = it.message }
        }
    }

    suspend fun addFeeding(feeding: FeedingSchedule): Result<FeedingSchedule> =
        runCatching { repo.addFeeding(feeding) }

    suspend fun updateFeeding(feeding: FeedingSchedule): Result<Unit> =
        runCatching { repo.updateFeeding(feeding) }
}
