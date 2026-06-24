package com.example.universityapp.ui.profile

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.TextView
import androidx.core.content.ContextCompat
import androidx.recyclerview.widget.RecyclerView
import com.example.universityapp.R
import com.example.universityapp.ui.attendance.toRiskColorRes
import com.example.universityapp.ui.attendance.toRiskLabelRes

class StudentsAdapter(
    private val students: MutableList<TeacherStudentUiModel>,
    private val onClick: ((TeacherStudentUiModel) -> Unit)? = null
) : RecyclerView.Adapter<StudentsAdapter.VH>() {

    inner class VH(view: View) : RecyclerView.ViewHolder(view) {
        val tvName: TextView = view.findViewById(R.id.tvStudentName)
        val tvGroup: TextView = view.findViewById(R.id.tvStudentGroup)
        val tvAttendancePercent: TextView = view.findViewById(R.id.tvStudentAttendancePercent)
        val tvRiskBadge: TextView = view.findViewById(R.id.tvStudentRiskBadge)
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): VH {
        val view = LayoutInflater.from(parent.context).inflate(R.layout.item_student, parent, false)
        return VH(view)
    }

    override fun onBindViewHolder(holder: VH, position: Int) {
        val item = students[position]
        val context = holder.itemView.context

        holder.tvName.text = item.student.name
        holder.tvGroup.text = context.getString(R.string.group_template, item.student.group ?: "-")
        holder.tvAttendancePercent.text = if (item.totalAttendanceSessions == 0) {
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
        holder.itemView.setOnClickListener { onClick?.invoke(item) }
    }

    override fun getItemCount(): Int = students.size

    fun setData(newStudents: List<TeacherStudentUiModel>) {
        students.clear()
        students.addAll(newStudents)
        notifyDataSetChanged()
    }
}
