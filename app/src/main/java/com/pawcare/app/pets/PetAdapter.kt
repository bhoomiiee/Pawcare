package com.pawcare.app.pets

import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.recyclerview.widget.DiffUtil
import androidx.recyclerview.widget.ListAdapter
import androidx.recyclerview.widget.RecyclerView
import com.bumptech.glide.Glide
import com.pawcare.app.R
import com.pawcare.app.data.models.Pet
import com.pawcare.app.databinding.ItemPetBinding

class PetAdapter(
    private val onClick: (Pet) -> Unit
) : ListAdapter<Pet, PetAdapter.PetViewHolder>(DiffCallback) {

    inner class PetViewHolder(private val binding: ItemPetBinding) :
        RecyclerView.ViewHolder(binding.root) {

        fun bind(pet: Pet) {
            binding.tvPetName.text = pet.name
            binding.tvPetSpecies.text = "${pet.species}  •  ${pet.breed.ifEmpty { "Unknown breed" }}"
            binding.tvPetAge.text = "  ${pet.age} yrs  •  ${pet.weight} kg  "

            Glide.with(binding.root)
                .load(pet.photoUrl)
                .placeholder(R.drawable.ic_pet_placeholder)
                .circleCrop()
                .into(binding.ivPetPhoto)

            binding.root.setOnClickListener { onClick(pet) }
        }
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): PetViewHolder {
        val binding = ItemPetBinding.inflate(LayoutInflater.from(parent.context), parent, false)
        return PetViewHolder(binding)
    }

    override fun onBindViewHolder(holder: PetViewHolder, position: Int) {
        holder.bind(getItem(position))
    }

    companion object DiffCallback : DiffUtil.ItemCallback<Pet>() {
        override fun areItemsTheSame(oldItem: Pet, newItem: Pet) = oldItem.id == newItem.id
        override fun areContentsTheSame(oldItem: Pet, newItem: Pet) = oldItem == newItem
    }
}
