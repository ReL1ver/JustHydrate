package com.example.justhydrate.ui

import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.recyclerview.widget.DiffUtil
import androidx.recyclerview.widget.ListAdapter
import androidx.recyclerview.widget.RecyclerView
import com.example.justhydrate.data.entity.WaterRecord
import com.example.justhydrate.databinding.ItemWaterRecordBinding
import java.text.SimpleDateFormat
import java.util.*

class WaterRecordAdapter(
    private val onToggle: (WaterRecord) -> Unit,
    private val onDelete: (WaterRecord) -> Unit
) : ListAdapter<WaterRecord, WaterRecordAdapter.ViewHolder>(DiffCallback()) {

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ViewHolder {
        val binding = ItemWaterRecordBinding.inflate(
            LayoutInflater.from(parent.context),
            parent,
            false
        )
        return ViewHolder(binding)
    }

    override fun onBindViewHolder(holder: ViewHolder, position: Int) {
        holder.bind(getItem(position))
    }

    inner class ViewHolder(
        private val binding: ItemWaterRecordBinding
    ) : RecyclerView.ViewHolder(binding.root) {

        fun bind(record: WaterRecord) {
            binding.apply {
                textViewAmount.text = "${record.amountMl} мл"

                val timeFormat = SimpleDateFormat("HH:mm", Locale.getDefault())
                textViewTime.text = timeFormat.format(Date(record.timestamp))

                checkBoxCompleted.setOnCheckedChangeListener(null)
                checkBoxCompleted.isChecked = record.isCompleted
                checkBoxCompleted.setOnCheckedChangeListener { _, isChecked ->
                    if (isChecked != record.isCompleted) {
                        onToggle(record)
                    }
                }

                root.alpha = if (record.isCompleted) 1.0f else 0.5f

                root.setOnLongClickListener {
                    onDelete(record)
                    true
                }
            }
        }
    }

    class DiffCallback : DiffUtil.ItemCallback<WaterRecord>() {
        override fun areItemsTheSame(oldItem: WaterRecord, newItem: WaterRecord): Boolean {
            return oldItem.id == newItem.id
        }

        override fun areContentsTheSame(oldItem: WaterRecord, newItem: WaterRecord): Boolean {
            return oldItem == newItem
        }
    }
}