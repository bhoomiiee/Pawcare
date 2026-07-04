package com.pawcare.app.reminders

import android.content.Context
import androidx.work.CoroutineWorker
import androidx.work.WorkerParameters
import com.pawcare.app.data.repository.AuthRepository
import com.pawcare.app.data.repository.FeedingRepository
import com.pawcare.app.data.repository.PetRepository
import com.pawcare.app.data.repository.VaccinationRepository
import com.pawcare.app.data.repository.VetRepository

class RescheduleWorker(
    private val context: Context,
    workerParams: WorkerParameters
) : CoroutineWorker(context, workerParams) {

    override suspend fun doWork(): Result {
        return try {
            val authRepo = AuthRepository()
            if (!authRepo.isLoggedIn()) return Result.success()

            val petRepo = PetRepository()
            val feedingRepo = FeedingRepository()
            val vetRepo = VetRepository()
            val vaxRepo = VaccinationRepository()

            val pets = petRepo.getPets()
            pets.forEach { pet ->
                feedingRepo.getFeedings(pet.id).forEach { feeding ->
                    ReminderScheduler.scheduleFeedingReminder(context, feeding)
                }
                vetRepo.getAppointments(pet.id).forEach { appt ->
                    ReminderScheduler.scheduleVetReminder(context, appt)
                }
                vaxRepo.getVaccinations(pet.id).forEach { vax ->
                    ReminderScheduler.scheduleVaccineReminder(context, vax)
                }
            }
            Result.success()
        } catch (e: Exception) {
            Result.retry()
        }
    }
}
