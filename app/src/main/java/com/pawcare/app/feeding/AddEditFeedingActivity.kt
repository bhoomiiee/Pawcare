package com.pawcare.app.feeding

import android.app.TimePickerDialog
import android.os.Bundle
import android.view.View
import android.widget.Toast
import androidx.activity.viewModels
import androidx.appcompat.app.AppCompatActivity
import androidx.lifecycle.lifecycleScope
import com.pawcare.app.data.models.FeedingSchedule
import com.pawcare.app.databinding.ActivityAddEditFeedingBinding
import com.pawcare.app.R
import com.pawcare.app.reminders.ReminderScheduler
import kotlinx.coroutines.launch
import java.util.Calendar
import java.util.UUID

class AddEditFeedingActivity : AppCompatActivity() {

    private lateinit var binding: ActivityAddEditFeedingBinding
    private val viewModel: FeedingViewModel by viewModels()
    private var petId: String = ""
    private var feedingId: String? = null
    private var selectedTime: String = ""

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityAddEditFeedingBinding.inflate(layoutInflater)
        setContentView(binding.root)

        petId = intent.getStringExtra("PET_ID") ?: run { finish(); return }
        feedingId = intent.getStringExtra("FEEDING_ID")
        val toolbar = binding.root.findViewById<androidx.appcompat.widget.Toolbar>(R.id.toolbar)
        setSupportActionBar(toolbar)
        supportActionBar?.title = if (feedingId != null) "Edit Feeding" else "Add Feeding"
        supportActionBar?.setDisplayHomeAsUpEnabled(true)

        binding.btnPickTime.setOnClickListener {
            val c = Calendar.getInstance()
            TimePickerDialog(this, { _, h, m ->
                selectedTime = String.format("%02d:%02d", h, m)
                binding.tvSelectedTime.text = selectedTime
            }, c.get(Calendar.HOUR_OF_DAY), c.get(Calendar.MINUTE), true).show()
        }

        binding.btnSave.setOnClickListener { save() }
    }

    private fun save() {
        val portion = binding.etPortion.text.toString().trim()
        val notes = binding.etNotes.text.toString().trim()

        if (selectedTime.isEmpty()) {
            Toast.makeText(this, "Please pick a time", Toast.LENGTH_SHORT).show()
            return
        }
        if (portion.isEmpty()) {
            Toast.makeText(this, "Please enter a portion", Toast.LENGTH_SHORT).show()
            return
        }

        val feeding = FeedingSchedule(
            id = feedingId ?: UUID.randomUUID().toString(),
            petId = petId,
            time = selectedTime,
            portion = portion,
            notes = notes.ifEmpty { null }
        )

        setLoading(true)
        lifecycleScope.launch {
            val result = if (feedingId != null) viewModel.updateFeeding(feeding)
                         else viewModel.addFeeding(feeding).map { Unit }
            setLoading(false)
            if (result.isSuccess) {
                ReminderScheduler.scheduleFeedingReminder(this@AddEditFeedingActivity, feeding)
                Toast.makeText(this@AddEditFeedingActivity, "Saved!", Toast.LENGTH_SHORT).show()
                finish()
            } else {
                Toast.makeText(this@AddEditFeedingActivity,
                    result.exceptionOrNull()?.message ?: "Failed",
                    Toast.LENGTH_LONG).show()
            }
        }
    }

    private fun setLoading(loading: Boolean) {
        binding.progressBar.visibility = if (loading) View.VISIBLE else View.GONE
        binding.btnSave.isEnabled = !loading
    }

    override fun onSupportNavigateUp(): Boolean { finish(); return true }
}
