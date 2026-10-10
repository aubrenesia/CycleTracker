package com.codepath.cycletracker

import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.core.view.isVisible
import androidx.recyclerview.widget.DiffUtil
import androidx.recyclerview.widget.ListAdapter
import androidx.recyclerview.widget.RecyclerView
import com.codepath.cycletracker.databinding.ItemEntryBinding


class CycleEntryAdapter(
    private val onEntryLongClick: (CycleEntry) -> Unit
) : ListAdapter<CycleEntry, CycleEntryAdapter.ViewHolder>(DIFF) {

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ViewHolder {
        val binding = ItemEntryBinding.inflate(LayoutInflater.from(parent.context), parent, false)
        return ViewHolder(binding)
    }

    override fun onBindViewHolder(holder: ViewHolder, position: Int) {
        holder.bind(getItem(position))
    }

    inner class ViewHolder(private val binding: ItemEntryBinding) :
        RecyclerView.ViewHolder(binding.root) {

        fun bind(entry: CycleEntry) {
            val context = binding.root.context
            binding.entryDate.text = Dates.format(entry.dateMillis)
            binding.entryPeriodStart.isVisible = entry.isPeriodStart
            binding.entryFlow.text = context.getString(R.string.flow_format, entry.flowLevel.label)
            binding.entryPain.text = context.getString(R.string.pain_format, entry.painLevel)
            binding.entryNotes.isVisible = entry.notes.isNotBlank()
            binding.entryNotes.text = entry.notes

            binding.root.setOnLongClickListener {
                onEntryLongClick(entry)
                true
            }
        }
    }

    companion object {
        private val DIFF = object : DiffUtil.ItemCallback<CycleEntry>() {
            override fun areItemsTheSame(old: CycleEntry, new: CycleEntry) = old.id == new.id
            override fun areContentsTheSame(old: CycleEntry, new: CycleEntry) = old == new
        }
    }
}
