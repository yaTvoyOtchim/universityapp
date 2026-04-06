package com.example.universityapp.ui.profile

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView
import com.example.universityapp.R
import com.example.universityapp.model.User

class StudentsAdapter(
    private val students: MutableList<User>,
    private val onClick: ((User) -> Unit)? = null
) : RecyclerView.Adapter<StudentsAdapter.VH>() {

    inner class VH(view: View) : RecyclerView.ViewHolder(view) {
        val tvName: TextView = view.findViewById(R.id.tvStudentName)
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): VH {
        val view = LayoutInflater.from(parent.context).inflate(R.layout.item_student, parent, false)
        return VH(view)
    }

    override fun onBindViewHolder(holder: VH, position: Int) {
        val student = students[position]
        holder.tvName.text = student.name
        holder.itemView.setOnClickListener { onClick?.invoke(student) }
    }

    override fun getItemCount(): Int = students.size

    fun setData(newStudents: List<User>) {
        students.clear()
        students.addAll(newStudents)
        notifyDataSetChanged()
    }
}
