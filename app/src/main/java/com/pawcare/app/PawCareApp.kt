package com.pawcare.app

import android.app.Application
import android.app.NotificationChannel
import android.app.NotificationManager
import android.os.Build
import com.pawcare.app.data.SupabaseClient

class PawCareApp : Application() {

    override fun onCreate() {
        super.onCreate()
        SupabaseClient.init()
        createNotificationChannels()
    }

    private fun createNotificationChannels() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            val manager = getSystemService(NotificationManager::class.java)

            manager.createNotificationChannel(
                NotificationChannel(
                    CHANNEL_FEEDING, "Feeding Reminders",
                    NotificationManager.IMPORTANCE_HIGH
                ).apply { description = "Reminders for pet feeding times" }
            )
            manager.createNotificationChannel(
                NotificationChannel(
                    CHANNEL_VET, "Vet Appointments",
                    NotificationManager.IMPORTANCE_HIGH
                ).apply { description = "Upcoming vet appointment alerts" }
            )
            manager.createNotificationChannel(
                NotificationChannel(
                    CHANNEL_VACCINE, "Vaccination Due",
                    NotificationManager.IMPORTANCE_HIGH
                ).apply { description = "Vaccine due date reminders" }
            )
        }
    }

    companion object {
        const val CHANNEL_FEEDING = "channel_feeding"
        const val CHANNEL_VET = "channel_vet"
        const val CHANNEL_VACCINE = "channel_vaccine"
    }
}
