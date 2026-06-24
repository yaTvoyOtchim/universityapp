package com.example.universityapp.ui.attendance

import android.content.Context
import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.core.content.ContextCompat
import androidx.recyclerview.widget.RecyclerView
import com.example.universityapp.R
import com.example.universityapp.databinding.ItemAttendanceHistoryBinding
import com.example.universityapp.model.AttendanceHistoryItem
import com.example.universityapp.model.AttendanceStatus

class AttendanceHistoryAdapter(
    private val items: MutableList<AttendanceHistoryItem>
) : RecyclerView.Adapter<AttendanceHistoryAdapter.VH>() {

    inner class VH(private val binding: ItemAttendanceHistoryBinding) :
        RecyclerView.ViewHolder(binding.root) {

        fun bind(item: AttendanceHistoryItem) {
            val context = binding.root.context
            binding.tvAttendanceHistorySubject.text = item.subject
            binding.tvAttendanceHistoryDate.text = context.getString(
                R.string.attendance_history_date_template,
                item.lessonDate
            )
            binding.tvAttendanceHistoryGroup.text = context.getString(
                R.string.attendance_history_group_template,
                item.group
            )
            binding.tvAttendanceHistoryStatus.text = item.status.toStatusLabel(context)
            binding.tvAttendanceHistoryStatus.setTextColor(
                ContextCompat.getColor(context, item.status.toStatusColorRes())
            )
        }
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): VH {
        val binding = ItemAttendanceHistoryBinding.inflate(
            LayoutInflater.from(parent.context),
            parent,
            false
        )
        return VH(binding)
    }

    override fun onBindViewHolder(holder: VH, position: Int) {
        holder.bind(items[position])
    }

    override fun getItemCount(): Int = items.size

    fun setData(newItems: List<AttendanceHistoryItem>) {
        items.clear()
        items.addAll(newItems)
        notifyDataSetChanged()
    }

    private fun AttendanceStatus.toStatusLabel(context: Context): String {
        val labelRes = when (this) {
            AttendanceStatus.PRESENT -> R.string.attendance_status_present
            AttendanceStatus.LATE -> R.string.attendance_status_late
            AttendanceStatus.ABSENT -> R.string.attendance_status_absent
            AttendanceStatus.EXCUSED -> R.string.attendance_status_excused
        }
        return context.getString(labelRes)
    }

    private fun AttendanceStatus.toStatusColorRes(): Int {
        return when (this) {
            AttendanceStatus.PRESENT -> R.color.success
            AttendanceStatus.LATE -> R.color.brand_primary
            AttendanceStatus.ABSENT -> R.color.danger
            AttendanceStatus.EXCUSED -> R.color.text_secondary
        }
    }
}
