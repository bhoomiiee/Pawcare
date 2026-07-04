package com.pawcare.app.pets

import androidx.appcompat.app.AppCompatActivity
import androidx.fragment.app.Fragment
import androidx.viewpager2.adapter.FragmentStateAdapter
import com.pawcare.app.feeding.FeedingFragment
import com.pawcare.app.notes.NotesFragment
import com.pawcare.app.vaccinations.VaccinationsFragment
import com.pawcare.app.vet.VetFragment

class PetDetailPagerAdapter(activity: AppCompatActivity, private val petId: String)
    : FragmentStateAdapter(activity) {

    override fun getItemCount() = 4

    override fun createFragment(position: Int): Fragment {
        return when (position) {
            0 -> FeedingFragment.newInstance(petId)
            1 -> VetFragment.newInstance(petId)
            2 -> VaccinationsFragment.newInstance(petId)
            3 -> NotesFragment.newInstance(petId)
            else -> FeedingFragment.newInstance(petId)
        }
    }
}
