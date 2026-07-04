package com.pawcare.app.feeding

import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.appcompat.app.AlertDialog
import androidx.recyclerview.widget.DiffUtil
import androidx.recyclerview.widget.ListAdapter
import androidx.recyclerview.widget.RecyclerView
import com.pawcare.app.data.models.FeedingSchedule
import com.pawcare.app.databinding.ItemFeedingBinding

class FeedingAdapter(
    private val onEdit: (FeedingSchedule) -> Unit,
    private val onDelete: (FeedingSchedule) -> Unit
) : ListAdapter<FeedingSchedule, FeedingAdapter.VH>(Diff) {

    inner class VH(private val b: ItemFeedingBinding) : RecyclerView.ViewHolder(b.root) {
        fun bind(item: FeedingSchedule) {
            b.tvTime.text = item.time
            b.tvPortion.text = item.portion
            b.tvNotes.text = item.notes ?: ""
            b.btnEdit.setOnClickListener { onEdit(item) }
            b.btnDelete.setOnClickListener {
                AlertDialog.Builder(b.root.context)
                    .setMessage("Delete this feeding schedule?")
                    .setPositiveButton("Delete") { _, _ -> onDelete(item) }
                    .setNegativeButton("Cancel", null).show()
            }
        }
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int) =
        VH(ItemFeedingBinding.inflate(LayoutInflater.from(parent.context), parent, false))

    override fun onBindViewHolder(holder: VH, position: Int) = holder.bind(getItem(position))

    companion object Diff : DiffUtil.ItemCallback<FeedingSchedule>() {
        override fun areItemsTheSame(a: FeedingSchedule, b: FeedingSchedule) = a.id == b.id
        override fun areContentsTheSame(a: FeedingSchedule, b: FeedingSchedule) = a == b
    }
}
