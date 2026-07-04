package com.pawcare.app.notes

import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.appcompat.app.AlertDialog
import androidx.recyclerview.widget.DiffUtil
import androidx.recyclerview.widget.ListAdapter
import androidx.recyclerview.widget.RecyclerView
import com.pawcare.app.data.models.HealthNote
import com.pawcare.app.databinding.ItemNoteBinding

class NotesAdapter(
    private val onEdit: (HealthNote) -> Unit,
    private val onDelete: (HealthNote) -> Unit
) : ListAdapter<HealthNote, NotesAdapter.VH>(Diff) {

    inner class VH(private val b: ItemNoteBinding) : RecyclerView.ViewHolder(b.root) {
        fun bind(item: HealthNote) {
            b.tvNote.text = item.note
            b.tvDate.text = item.createdAt.take(10)
            b.btnEdit.setOnClickListener { onEdit(item) }
            b.btnDelete.setOnClickListener {
                AlertDialog.Builder(b.root.context)
                    .setMessage("Delete this note?")
                    .setPositiveButton("Delete") { _, _ -> onDelete(item) }
                    .setNegativeButton("Cancel", null).show()
            }
        }
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int) =
        VH(ItemNoteBinding.inflate(LayoutInflater.from(parent.context), parent, false))

    override fun onBindViewHolder(holder: VH, position: Int) = holder.bind(getItem(position))

    companion object Diff : DiffUtil.ItemCallback<HealthNote>() {
        override fun areItemsTheSame(a: HealthNote, b: HealthNote) = a.id == b.id
        override fun areContentsTheSame(a: HealthNote, b: HealthNote) = a == b
    }
}
