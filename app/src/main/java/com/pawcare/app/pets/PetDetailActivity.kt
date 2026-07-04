package com.pawcare.app.pets

import android.content.Intent
import android.os.Bundle
import android.view.Menu
import android.view.MenuItem
import android.widget.Toast
import androidx.activity.viewModels
import androidx.appcompat.app.AlertDialog
import androidx.appcompat.app.AppCompatActivity
import androidx.lifecycle.lifecycleScope
import com.bumptech.glide.Glide
import com.google.android.material.tabs.TabLayoutMediator
import com.pawcare.app.R
import com.pawcare.app.databinding.ActivityPetDetailBinding
import kotlinx.coroutines.launch

class PetDetailActivity : AppCompatActivity() {

    private lateinit var binding: ActivityPetDetailBinding
    private val viewModel: PetViewModel by viewModels()
    private var petId: String = ""

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityPetDetailBinding.inflate(layoutInflater)
        setContentView(binding.root)

        petId = intent.getStringExtra("PET_ID") ?: run { finish(); return }
        setSupportActionBar(binding.toolbar)
        supportActionBar?.setDisplayHomeAsUpEnabled(true)

        viewModel.loadPet(petId)
        viewModel.selectedPet.observe(this) { pet ->
            pet ?: return@observe
            supportActionBar?.title = pet.name
            binding.tvSpeciesBreed.text = "${pet.species} • ${pet.breed}"
            binding.tvAgeWeight.text = "Age: ${pet.age} yrs  |  Weight: ${pet.weight} kg"
            Glide.with(this).load(pet.photoUrl)
                .placeholder(R.drawable.ic_pet_placeholder)
                .circleCrop()
                .into(binding.ivPetPhoto)
        }

        // Setup ViewPager with tabs
        val pagerAdapter = PetDetailPagerAdapter(this, petId)
        binding.viewPager.adapter = pagerAdapter
        TabLayoutMediator(binding.tabLayout, binding.viewPager) { tab, pos ->
            tab.text = when (pos) {
                0 -> "Feeding"
                1 -> "Vet"
                2 -> "Vaccines"
                3 -> "Notes"
                else -> ""
            }
        }.attach()
    }

    override fun onCreateOptionsMenu(menu: Menu): Boolean {
        menuInflater.inflate(R.menu.menu_pet_detail, menu)
        return true
    }

    override fun onOptionsItemSelected(item: MenuItem): Boolean {
        return when (item.itemId) {
            R.id.action_edit -> {
                val intent = Intent(this, AddEditPetActivity::class.java)
                intent.putExtra("PET_ID", petId)
                startActivity(intent)
                true
            }
            R.id.action_delete -> {
                AlertDialog.Builder(this)
                    .setTitle("Delete Pet")
                    .setMessage("Are you sure you want to delete this pet?")
                    .setPositiveButton("Delete") { _, _ ->
                        lifecycleScope.launch {
                            val result = viewModel.deletePet(petId)
                            if (result.isSuccess) {
                                Toast.makeText(this@PetDetailActivity, "Deleted", Toast.LENGTH_SHORT).show()
                                finish()
                            } else {
                                Toast.makeText(this@PetDetailActivity,
                                    result.exceptionOrNull()?.message ?: "Failed",
                                    Toast.LENGTH_LONG).show()
                            }
                        }
                    }
                    .setNegativeButton("Cancel", null)
                    .show()
                true
            }
            android.R.id.home -> { finish(); true }
            else -> super.onOptionsItemSelected(item)
        }
    }
}
