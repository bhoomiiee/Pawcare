package com.pawcare.app

import android.os.Bundle
import androidx.appcompat.app.AppCompatActivity
import com.pawcare.app.databinding.ActivityMainBinding
import com.pawcare.app.pets.PetListFragment

class MainActivity : AppCompatActivity() {

    private lateinit var binding: ActivityMainBinding

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityMainBinding.inflate(layoutInflater)
        setContentView(binding.root)

        if (savedInstanceState == null) {
            supportFragmentManager.beginTransaction()
                .replace(R.id.fragment_container, PetListFragment())
                .commit()
        }
    }
}
