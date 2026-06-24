package com.example.universityapp.ui.attendance

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.TextView
import androidx.core.content.ContextCompat
import androidx.recyclerview.widget.RecyclerView
import com.example.universityapp.R
import com.google.android.material.button.MaterialButton

class AttendanceStudentAdapter(
    private val items: MutableList<AttendanceStudentUiModel>,
    private val onSelectStatus: (AttendanceStudentUiModel) -> Unit
) : RecyclerView.Adapter<AttendanceStudentAdapter.VH>() {

    private var isSessionClosed: Boolean = false

    inner class VH(view: View) : RecyclerView.ViewHolder(view) {
        val tvStudentName: TextView = view.findViewById(R.id.tvAttendanceStudentName)
        val tvStudentGroup: TextView = view.findViewById(R.id.tvAttendanceStudentGroup)
        val tvStatus: TextView = view.findViewById(R.id.tvAttendanceStatus)
        val tvAttendanceInsight: TextView = view.findViewById(R.id.tvAttendanceInsight)
        val tvRiskBadge: TextView = view.findViewById(R.id.tvAttendanceRiskBadge)
        val btnMarkStatus: MaterialButton = view.findViewById(R.id.btnMarkAttendanceStatus)
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): VH {
        val view = LayoutInflater.from(parent.context)
            .inflate(R.layout.item_attendance_student, parent, false)
        return VH(view)
    }

    override fun onBindViewHolder(holder: VH, position: Int) {
        val item = items[position]
        val context = holder.itemView.context

        holder.tvStudentName.text = item.studentName
        holder.tvStudentGroup.text = context.getString(R.string.attendance_student_group_template, item.group)
        holder.tvStatus.text = context.getString(item.status.toAttendanceStatusLabelRes())
        holder.tvStatus.setTextColor(ContextCompat.getColor(context, item.status.toAttendanceStatusColorRes()))
        holder.tvAttendanceInsight.text = if (item.totalAttendanceSessions == 0) {
            context.getString(R.string.attendance_student_no_data)
        } else {
            context.getString(
                R.string.attendance_student_percent_template,
                item.attendancePercent
            )
        }
        holder.tvRiskBadge.text = if (item.totalAttendanceSessions == 0) {
            context.getString(R.string.attendance_risk_no_data)
        } else {
            context.getString(item.riskLevel.toRiskLabelRes())
        }
        holder.tvRiskBadge.setTextColor(
            ContextCompat.getColor(
                context,
                if (item.totalAttendanceSessions == 0) R.color.text_secondary else item.riskLevel.toRiskColorRes()
            )
        )
        holder.btnMarkStatus.text = context.getString(
            if (item.status == null) {
                R.string.attendance_mark_action
            } else {
                R.string.attendance_change_status_action
            }
        )
        holder.btnMarkStatus.isEnabled = !isSessionClosed
        holder.btnMarkStatus.alpha = if (isSessionClosed) 0.5f else 1f
        holder.btnMarkStatus.setOnClickListener { onSelectStatus(item) }
    }

    override fun getItemCount(): Int = items.size

    fun setData(newItems: List<AttendanceStudentUiModel>, isSessionClosed: Boolean) {
        items.clear()
        items.addAll(newItems)
        this.isSessionClosed = isSessionClosed
        notifyDataSetChanged()
    }
}
