package com.pawcare.app.vaccinations

import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.appcompat.app.AlertDialog
import androidx.recyclerview.widget.DiffUtil
import androidx.recyclerview.widget.ListAdapter
import androidx.recyclerview.widget.RecyclerView
import com.pawcare.app.data.models.Vaccination
import com.pawcare.app.databinding.ItemVaccinationBinding

class VaccinationAdapter(
    private val onEdit: (Vaccination) -> Unit,
    private val onDelete: (Vaccination) -> Unit
) : ListAdapter<Vaccination, VaccinationAdapter.VH>(Diff) {

    inner class VH(private val b: ItemVaccinationBinding) : RecyclerView.ViewHolder(b.root) {
        fun bind(item: Vaccination) {
            b.tvVaccineName.text = item.vaccineName
            b.tvDateGiven.text = "Given: ${item.dateGiven}"
            b.tvNextDue.text = "Next Due: ${item.nextDue}"
            b.btnEdit.setOnClickListener { onEdit(item) }
            b.btnDelete.setOnClickListener {
                AlertDialog.Builder(b.root.context)
                    .setMessage("Delete this vaccination record?")
                    .setPositiveButton("Delete") { _, _ -> onDelete(item) }
                    .setNegativeButton("Cancel", null).show()
            }
        }
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int) =
        VH(ItemVaccinationBinding.inflate(LayoutInflater.from(parent.context), parent, false))

    override fun onBindViewHolder(holder: VH, position: Int) = holder.bind(getItem(position))

    companion object Diff : DiffUtil.ItemCallback<Vaccination>() {
        override fun areItemsTheSame(a: Vaccination, b: Vaccination) = a.id == b.id
        override fun areContentsTheSame(a: Vaccination, b: Vaccination) = a == b
    }
}
