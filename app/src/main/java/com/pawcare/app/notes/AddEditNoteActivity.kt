package com.pawcare.app.notes

import android.os.Bundle
import android.view.View
import android.widget.Toast
import androidx.activity.viewModels
import androidx.appcompat.app.AppCompatActivity
import androidx.lifecycle.lifecycleScope
import com.pawcare.app.data.models.HealthNote
import com.pawcare.app.databinding.ActivityAddEditNoteBinding
import com.pawcare.app.R
import kotlinx.coroutines.launch
import java.util.UUID

class AddEditNoteActivity : AppCompatActivity() {

    private lateinit var binding: ActivityAddEditNoteBinding
    private val viewModel: NotesViewModel by viewModels()
    private var petId: String = ""
    private var noteId: String? = null

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityAddEditNoteBinding.inflate(layoutInflater)
        setContentView(binding.root)

        petId = intent.getStringExtra("PET_ID") ?: run { finish(); return }
        noteId = intent.getStringExtra("NOTE_ID")
        val toolbar = binding.root.findViewById<androidx.appcompat.widget.Toolbar>(R.id.toolbar)
        setSupportActionBar(toolbar)
        supportActionBar?.title = if (noteId != null) "Edit Note" else "Add Note"
        supportActionBar?.setDisplayHomeAsUpEnabled(true)

        binding.btnSave.setOnClickListener { save() }
    }

    private fun save() {
        val noteText = binding.etNote.text.toString().trim()
        if (noteText.isEmpty()) {
            Toast.makeText(this, "Note cannot be empty", Toast.LENGTH_SHORT).show()
            return
        }

        val note = HealthNote(
            id = noteId ?: UUID.randomUUID().toString(),
            petId = petId,
            note = noteText
        )

        setLoading(true)
        lifecycleScope.launch {
            val result = if (noteId != null) viewModel.updateNote(note)
                         else viewModel.addNote(note).map { Unit }
            setLoading(false)
            if (result.isSuccess) {
                Toast.makeText(this@AddEditNoteActivity, "Saved!", Toast.LENGTH_SHORT).show()
                finish()
            } else {
                Toast.makeText(this@AddEditNoteActivity,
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
