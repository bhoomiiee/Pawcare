package com.pawcare.app.pets

import android.Manifest
import android.content.pm.PackageManager
import android.net.Uri
import android.os.Build
import android.os.Bundle
import android.view.View
import android.widget.Toast
import androidx.activity.result.contract.ActivityResultContracts
import androidx.activity.viewModels
import androidx.appcompat.app.AppCompatActivity
import androidx.core.content.ContextCompat
import androidx.lifecycle.lifecycleScope
import com.bumptech.glide.Glide
import com.pawcare.app.R
import com.pawcare.app.data.models.Pet
import com.pawcare.app.data.repository.AuthRepository
import com.pawcare.app.databinding.ActivityAddEditPetBinding
import kotlinx.coroutines.launch
import java.util.UUID

class AddEditPetActivity : AppCompatActivity() {

    private lateinit var binding: ActivityAddEditPetBinding
    private val viewModel: PetViewModel by viewModels()
    private val authRepo = AuthRepository()
    private var selectedImageUri: Uri? = null
    private var editPetId: String? = null

    private val pickImage = registerForActivityResult(ActivityResultContracts.GetContent()) { uri ->
        uri?.let {
            selectedImageUri = it
            Glide.with(this).load(it).circleCrop().into(binding.ivPetPhoto)
        }
    }

    private val requestPermission = registerForActivityResult(ActivityResultContracts.RequestPermission()) { granted ->
        if (granted) pickImage.launch("image/*") else
            Toast.makeText(this, "Permission denied", Toast.LENGTH_SHORT).show()
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityAddEditPetBinding.inflate(layoutInflater)
        setContentView(binding.root)

        editPetId = intent.getStringExtra("PET_ID")
        val isEdit = editPetId != null
        val toolbar = binding.root.findViewById<androidx.appcompat.widget.Toolbar>(R.id.toolbar)
        setSupportActionBar(toolbar)
        supportActionBar?.title = if (isEdit) "Edit Pet" else "Add Pet"
        supportActionBar?.setDisplayHomeAsUpEnabled(true)

        if (isEdit) {
            viewModel.loadPet(editPetId!!)
            viewModel.selectedPet.observe(this) { pet ->
                pet?.let { populateFields(it) }
            }
        }

        binding.ivPetPhoto.setOnClickListener { checkAndPickImage() }
        binding.btnSave.setOnClickListener { savePet() }
    }

    private fun populateFields(pet: Pet) {
        binding.etName.setText(pet.name)
        binding.etSpecies.setText(pet.species)
        binding.etBreed.setText(pet.breed)
        binding.etAge.setText(pet.age.toString())
        binding.etWeight.setText(pet.weight.toString())
        if (!pet.photoUrl.isNullOrEmpty()) {
            Glide.with(this).load(pet.photoUrl).circleCrop().into(binding.ivPetPhoto)
        }
    }

    private fun checkAndPickImage() {
        val permission = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU)
            Manifest.permission.READ_MEDIA_IMAGES
        else Manifest.permission.READ_EXTERNAL_STORAGE

        if (ContextCompat.checkSelfPermission(this, permission) == PackageManager.PERMISSION_GRANTED) {
            pickImage.launch("image/*")
        } else {
            requestPermission.launch(permission)
        }
    }

    private fun savePet() {
        val name = binding.etName.text.toString().trim()
        val species = binding.etSpecies.text.toString().trim()
        val breed = binding.etBreed.text.toString().trim()
        val age = binding.etAge.text.toString().toIntOrNull() ?: 0
        val weight = binding.etWeight.text.toString().toDoubleOrNull() ?: 0.0

        if (name.isEmpty() || species.isEmpty()) {
            Toast.makeText(this, "Name and species are required", Toast.LENGTH_SHORT).show()
            return
        }

        setLoading(true)
        lifecycleScope.launch {
            var photoUrl: String? = null

            // Upload photo if selected (non-blocking — skip on failure)
            if (selectedImageUri != null) {
                try {
                    val bytes = contentResolver.openInputStream(selectedImageUri!!)?.readBytes()
                    if (bytes != null) {
                        val petId = editPetId ?: UUID.randomUUID().toString()
                        viewModel.uploadPhoto(petId, bytes, "image/jpeg")
                            .onSuccess { url -> photoUrl = url }
                    }
                } catch (e: Exception) {
                    // Photo upload failed — continue saving pet without photo
                }
            }

            val userId = authRepo.currentUserId()
            if (userId == null) {
                setLoading(false)
                Toast.makeText(this@AddEditPetActivity,
                    "Session expired. Please log in again.", Toast.LENGTH_LONG).show()
                return@launch
            }
            val pet = Pet(
                id = editPetId ?: UUID.randomUUID().toString(),
                userId = userId,
                name = name,
                species = species,
                breed = breed,
                age = age,
                weight = weight,
                photoUrl = photoUrl ?: viewModel.selectedPet.value?.photoUrl
            )

            val result = if (editPetId != null) viewModel.updatePet(pet)
                         else viewModel.addPet(pet).map { Unit }

            setLoading(false)
            if (result.isSuccess) {
                Toast.makeText(this@AddEditPetActivity, "Saved!", Toast.LENGTH_SHORT).show()
                finish()
            } else {
                Toast.makeText(this@AddEditPetActivity,
                    result.exceptionOrNull()?.message ?: "Failed to save",
                    Toast.LENGTH_LONG).show()
            }
        }
    }

    private fun setLoading(loading: Boolean) {
        binding.progressBar.visibility = if (loading) View.VISIBLE else View.GONE
        binding.btnSave.isEnabled = !loading
    }

    override fun onSupportNavigateUp(): Boolean {
        finish(); return true
    }
}
