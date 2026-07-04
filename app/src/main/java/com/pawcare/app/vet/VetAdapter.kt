package com.pawcare.app.vet

import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.appcompat.app.AlertDialog
import androidx.recyclerview.widget.DiffUtil
import androidx.recyclerview.widget.ListAdapter
import androidx.recyclerview.widget.RecyclerView
import com.pawcare.app.data.models.VetAppointment
import com.pawcare.app.databinding.ItemVetBinding

class VetAdapter(
    private val onEdit: (VetAppointment) -> Unit,
    private val onDelete: (VetAppointment) -> Unit
) : ListAdapter<VetAppointment, VetAdapter.VH>(Diff) {

    inner class VH(private val b: ItemVetBinding) : RecyclerView.ViewHolder(b.root) {
        fun bind(item: VetAppointment) {
            b.tvDate.text = item.appointmentDate.take(10)
            b.tvReason.text = item.reason
            b.tvNotes.text = item.notes ?: ""
            b.btnEdit.setOnClickListener { onEdit(item) }
            b.btnDelete.setOnClickListener {
                AlertDialog.Builder(b.root.context)
                    .setMessage("Delete this appointment?")
                    .setPositiveButton("Delete") { _, _ -> onDelete(item) }
                    .setNegativeButton("Cancel", null).show()
            }
        }
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int) =
        VH(ItemVetBinding.inflate(LayoutInflater.from(parent.context), parent, false))

    override fun onBindViewHolder(holder: VH, position: Int) = holder.bind(getItem(position))

    companion object Diff : DiffUtil.ItemCallback<VetAppointment>() {
        override fun areItemsTheSame(a: VetAppointment, b: VetAppointment) = a.id == b.id
        override fun areContentsTheSame(a: VetAppointment, b: VetAppointment) = a == b
    }
}
