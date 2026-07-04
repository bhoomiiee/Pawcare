package com.pawcare.app.vet

import android.app.DatePickerDialog
import android.app.TimePickerDialog
import android.os.Bundle
import android.view.View
import android.widget.Toast
import androidx.activity.viewModels
import androidx.appcompat.app.AppCompatActivity
import androidx.lifecycle.lifecycleScope
import com.pawcare.app.data.models.VetAppointment
import com.pawcare.app.databinding.ActivityAddEditVetBinding
import com.pawcare.app.R
import com.pawcare.app.reminders.ReminderScheduler
import kotlinx.coroutines.launch
import java.util.Calendar
import java.util.UUID

class AddEditVetActivity : AppCompatActivity() {

    private lateinit var binding: ActivityAddEditVetBinding
    private val viewModel: VetViewModel by viewModels()
    private var petId: String = ""
    private var apptId: String? = null
    private var selectedDateTime: String = ""

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityAddEditVetBinding.inflate(layoutInflater)
        setContentView(binding.root)

        petId = intent.getStringExtra("PET_ID") ?: run { finish(); return }
        apptId = intent.getStringExtra("APPT_ID")
        val toolbar = binding.root.findViewById<androidx.appcompat.widget.Toolbar>(R.id.toolbar)
        setSupportActionBar(toolbar)
        supportActionBar?.title = if (apptId != null) "Edit Appointment" else "Add Appointment"
        supportActionBar?.setDisplayHomeAsUpEnabled(true)

        binding.btnPickDateTime.setOnClickListener { pickDateTime() }
        binding.btnSave.setOnClickListener { save() }
    }

    private fun pickDateTime() {
        val c = Calendar.getInstance()
        DatePickerDialog(this, { _, y, m, d ->
            TimePickerDialog(this, { _, h, min ->
                selectedDateTime = String.format("%04d-%02d-%02dT%02d:%02d:00", y, m + 1, d, h, min)
                binding.tvSelectedDateTime.text = String.format("%04d-%02d-%02d %02d:%02d", y, m + 1, d, h, min)
            }, c.get(Calendar.HOUR_OF_DAY), c.get(Calendar.MINUTE), true).show()
        }, c.get(Calendar.YEAR), c.get(Calendar.MONTH), c.get(Calendar.DAY_OF_MONTH)).show()
    }

    private fun save() {
        val reason = binding.etReason.text.toString().trim()
        val notes = binding.etNotes.text.toString().trim()

        if (selectedDateTime.isEmpty() || reason.isEmpty()) {
            Toast.makeText(this, "Date/time and reason are required", Toast.LENGTH_SHORT).show()
            return
        }

        val appt = VetAppointment(
            id = apptId ?: UUID.randomUUID().toString(),
            petId = petId,
            appointmentDate = selectedDateTime,
            reason = reason,
            notes = notes.ifEmpty { null }
        )

        setLoading(true)
        lifecycleScope.launch {
            val result = if (apptId != null) viewModel.updateAppointment(appt)
                         else viewModel.addAppointment(appt).map { Unit }
            setLoading(false)
            if (result.isSuccess) {
                ReminderScheduler.scheduleVetReminder(this@AddEditVetActivity, appt)
                Toast.makeText(this@AddEditVetActivity, "Saved!", Toast.LENGTH_SHORT).show()
                finish()
            } else {
                Toast.makeText(this@AddEditVetActivity,
                    result.exceptionOrNull()?.message ?: "Failed", Toast.LENGTH_LONG).show()
            }
        }
    }

    private fun setLoading(loading: Boolean) {
        binding.progressBar.visibility = if (loading) View.VISIBLE else View.GONE
        binding.btnSave.isEnabled = !loading
    }

    override fun onSupportNavigateUp(): Boolean { finish(); return true }
}
