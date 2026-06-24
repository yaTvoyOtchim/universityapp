package com.example.universityapp.ui.schedule

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.ImageButton
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView
import com.example.universityapp.R
import com.example.universityapp.model.Schedule
import com.google.android.material.button.MaterialButton

class ScheduleAdapter(
    private val items: MutableList<Schedule>,
    private var canManage: Boolean = false,
    private var showGroup: Boolean = false,
    private val onDelete: ((Schedule) -> Unit)? = null,
    private val onEdit: ((Schedule) -> Unit)? = null,
    private val onOpenAttendance: ((Schedule) -> Unit)? = null
) : RecyclerView.Adapter<ScheduleAdapter.VH>() {

    inner class VH(view: View) : RecyclerView.ViewHolder(view) {
        val tvSubject: TextView = view.findViewById(R.id.tvSubject)
        val tvTime: TextView = view.findViewById(R.id.tvTime)
        val tvTeacher: TextView = view.findViewById(R.id.tvTeacher)
        val tvRoom: TextView = view.findViewById(R.id.tvRoom)
        val tvGroup: TextView = view.findViewById(R.id.tvGroup)
        val btnDelete: ImageButton = view.findViewById(R.id.btnDelete)
        val btnEdit: ImageButton = view.findViewById(R.id.btnEdit)
        val btnAttendance: MaterialButton = view.findViewById(R.id.btnAttendance)
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): VH {
        val view = LayoutInflater.from(parent.context).inflate(R.layout.item_schedule, parent, false)
        return VH(view)
    }

    override fun onBindViewHolder(holder: VH, position: Int) {
        val item = items[position]
        val context = holder.itemView.context

        holder.tvSubject.text = item.subject
        holder.tvTime.text = item.time
        holder.tvTeacher.text = context.getString(R.string.schedule_teacher_template, item.teacher)
        holder.tvRoom.text = context.getString(R.string.schedule_room_template, item.room)
        holder.tvGroup.text = context.getString(R.string.schedule_group_template, item.group)
        holder.tvGroup.visibility = if (showGroup) View.VISIBLE else View.GONE

        val controlsVisibility = if (canManage) View.VISIBLE else View.GONE
        holder.btnDelete.visibility = controlsVisibility
        holder.btnEdit.visibility = controlsVisibility
        holder.btnAttendance.visibility = controlsVisibility
        holder.btnDelete.setOnClickListener { onDelete?.invoke(item) }
        holder.btnEdit.setOnClickListener { onEdit?.invoke(item) }
        holder.btnAttendance.setOnClickListener { onOpenAttendance?.invoke(item) }
    }

    override fun getItemCount(): Int = items.size

    fun add(item: Schedule) {
        items.add(0, item)
        notifyItemInserted(0)
    }

    fun remove(item: Schedule) {
        val index = items.indexOfFirst { it.id == item.id }
        if (index >= 0) {
            items.removeAt(index)
            notifyItemRemoved(index)
        }
    }

    fun update(item: Schedule) {
        val index = items.indexOfFirst { it.id == item.id }
        if (index >= 0) {
            items[index] = item
            notifyItemChanged(index)
        }
    }

    fun setData(new: List<Schedule>) {
        items.clear()
        items.addAll(new)
        notifyDataSetChanged()
    }

    fun updateConfig(canManage: Boolean, showGroup: Boolean) {
        if (this.canManage == canManage && this.showGroup == showGroup) return

        this.canManage = canManage
        this.showGroup = showGroup
        notifyDataSetChanged()
    }
}
