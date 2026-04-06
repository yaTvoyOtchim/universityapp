package com.example.universityapp.ui.schedule

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView
import com.example.universityapp.R

class SubjectsAdapter(
    private val subjects: MutableList<String>
) : RecyclerView.Adapter<SubjectsAdapter.VH>() {

    inner class VH(view: View) : RecyclerView.ViewHolder(view) {
        val tvSubjectName: TextView = view.findViewById(R.id.tvSubjectName)
        val tvSubjectSubtitle: TextView = view.findViewById(R.id.tvSubjectSubtitle)
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): VH {
        val view = LayoutInflater.from(parent.context).inflate(R.layout.item_subject, parent, false)
        return VH(view)
    }

    override fun onBindViewHolder(holder: VH, position: Int) {
        holder.tvSubjectName.text = subjects[position]
        holder.tvSubjectSubtitle.text = holder.itemView.context.getString(R.string.all_subjects_title)
    }

    override fun getItemCount(): Int = subjects.size

    fun setData(newSubjects: List<String>) {
        subjects.clear()
        subjects.addAll(newSubjects)
        notifyDataSetChanged()
    }
}
