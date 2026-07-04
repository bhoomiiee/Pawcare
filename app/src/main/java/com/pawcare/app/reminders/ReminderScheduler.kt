package com.pawcare.app.reminders

import android.app.AlarmManager
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import android.os.Build
import com.pawcare.app.data.models.FeedingSchedule
import com.pawcare.app.data.models.VetAppointment
import com.pawcare.app.data.models.Vaccination
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Locale

object ReminderScheduler {

    fun scheduleFeedingReminder(context: Context, feeding: FeedingSchedule) {
        val parts = feeding.time.split(":")
        if (parts.size < 2) return

        val cal = Calendar.getInstance().apply {
            set(Calendar.HOUR_OF_DAY, parts[0].toInt())
            set(Calendar.MINUTE, parts[1].toInt())
            set(Calendar.SECOND, 0)
            if (before(Calendar.getInstance())) add(Calendar.DAY_OF_YEAR, 1)
        }

        schedule(
            context = context,
            triggerAt = cal.timeInMillis,
            requestCode = feeding.id.hashCode(),
            title = "Feeding Time!",
            message = "Time to feed your pet — ${feeding.portion}",
            channel = com.pawcare.app.PawCareApp.CHANNEL_FEEDING
        )
    }

    fun scheduleVetReminder(context: Context, appt: VetAppointment) {
        runCatching {
            val sdf = SimpleDateFormat("yyyy-MM-dd'T'HH:mm:ss", Locale.getDefault())
            val date = sdf.parse(appt.appointmentDate) ?: return
            val cal = Calendar.getInstance().apply {
                time = date
                add(Calendar.HOUR_OF_DAY, -1) // Remind 1 hour before
            }
            if (cal.before(Calendar.getInstance())) return

            schedule(
                context = context,
                triggerAt = cal.timeInMillis,
                requestCode = appt.id.hashCode(),
                title = "Vet Appointment",
                message = "Your pet has a vet appointment in 1 hour: ${appt.reason}",
                channel = com.pawcare.app.PawCareApp.CHANNEL_VET
            )
        }
    }

    fun scheduleVaccineReminder(context: Context, vax: Vaccination) {
        runCatching {
            val sdf = SimpleDateFormat("yyyy-MM-dd", Locale.getDefault())
            val date = sdf.parse(vax.nextDue) ?: return
            val cal = Calendar.getInstance().apply {
                time = date
                set(Calendar.HOUR_OF_DAY, 9)
                set(Calendar.MINUTE, 0)
                add(Calendar.DAY_OF_YEAR, -1) // Remind 1 day before
            }
            if (cal.before(Calendar.getInstance())) return

            schedule(
                context = context,
                triggerAt = cal.timeInMillis,
                requestCode = vax.id.hashCode(),
                title = "Vaccine Due Tomorrow",
                message = "${vax.vaccineName} is due tomorrow",
                channel = com.pawcare.app.PawCareApp.CHANNEL_VACCINE
            )
        }
    }

    private fun schedule(
        context: Context,
        triggerAt: Long,
        requestCode: Int,
        title: String,
        message: String,
        channel: String
    ) {
        val intent = Intent(context, ReminderReceiver::class.java).apply {
            putExtra("title", title)
            putExtra("message", message)
            putExtra("channel", channel)
        }
        val flags = PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        val pi = PendingIntent.getBroadcast(context, requestCode, intent, flags)
        val alarmManager = context.getSystemService(Context.ALARM_SERVICE) as AlarmManager

        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
            if (alarmManager.canScheduleExactAlarms()) {
                alarmManager.setExactAndAllowWhileIdle(AlarmManager.RTC_WAKEUP, triggerAt, pi)
            } else {
                alarmManager.set(AlarmManager.RTC_WAKEUP, triggerAt, pi)
            }
        } else {
            alarmManager.setExactAndAllowWhileIdle(AlarmManager.RTC_WAKEUP, triggerAt, pi)
        }
    }
}
