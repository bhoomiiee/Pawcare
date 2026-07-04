package com.pawcare.app.vaccinations

import android.app.DatePickerDialog
import android.os.Bundle
import android.view.View
import android.widget.Toast
import androidx.activity.viewModels
import androidx.appcompat.app.AppCompatActivity
import androidx.lifecycle.lifecycleScope
import com.pawcare.app.data.models.Vaccination
import com.pawcare.app.databinding.ActivityAddEditVaccinationBinding
import com.pawcare.app.R
import com.pawcare.app.reminders.ReminderScheduler
import kotlinx.coroutines.launch
import java.util.Calendar
import java.util.UUID

class AddEditVaccinationActivity : AppCompatActivity() {

    private lateinit var binding: ActivityAddEditVaccinationBinding
    private val viewModel: VaccinationViewModel by viewModels()
    private var petId: String = ""
    private var vaxId: String? = null
    private var dateGiven: String = ""
    private var nextDue: String = ""

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityAddEditVaccinationBinding.inflate(layoutInflater)
        setContentView(binding.root)

        petId = intent.getStringExtra("PET_ID") ?: run { finish(); return }
        vaxId = intent.getStringExtra("VAX_ID")
        val toolbar = binding.root.findViewById<androidx.appcompat.widget.Toolbar>(R.id.toolbar)
        setSupportActionBar(toolbar)
        supportActionBar?.title = if (vaxId != null) "Edit Vaccination" else "Add Vaccination"
        supportActionBar?.setDisplayHomeAsUpEnabled(true)

        binding.btnDateGiven.setOnClickListener { pickDate { dateGiven = it; binding.tvDateGiven.text = it } }
        binding.btnNextDue.setOnClickListener { pickDate { nextDue = it; binding.tvNextDue.text = it } }
        binding.btnSave.setOnClickListener { save() }
    }

    private fun pickDate(onPicked: (String) -> Unit) {
        val c = Calendar.getInstance()
        DatePickerDialog(this, { _, y, m, d ->
            onPicked(String.format("%04d-%02d-%02d", y, m + 1, d))
        }, c.get(Calendar.YEAR), c.get(Calendar.MONTH), c.get(Calendar.DAY_OF_MONTH)).show()
    }

    private fun save() {
        val name = binding.etVaccineName.text.toString().trim()
        if (name.isEmpty() || dateGiven.isEmpty() || nextDue.isEmpty()) {
            Toast.makeText(this, "All fields are required", Toast.LENGTH_SHORT).show()
            return
        }

        val vax = Vaccination(
            id = vaxId ?: UUID.randomUUID().toString(),
            petId = petId,
            vaccineName = name,
            dateGiven = dateGiven,
            nextDue = nextDue
        )

        setLoading(true)
        lifecycleScope.launch {
            val result = if (vaxId != null) viewModel.updateVaccination(vax)
                         else viewModel.addVaccination(vax).map { Unit }
            setLoading(false)
            if (result.isSuccess) {
                ReminderScheduler.scheduleVaccineReminder(this@AddEditVaccinationActivity, vax)
                Toast.makeText(this@AddEditVaccinationActivity, "Saved!", Toast.LENGTH_SHORT).show()
                finish()
            } else {
                Toast.makeText(this@AddEditVaccinationActivity,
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
