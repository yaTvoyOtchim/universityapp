package com.example.universityapp.ui.profile

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.ImageButton
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView
import com.example.universityapp.R
import com.example.universityapp.model.Grade

class GradesAdapter(
    private val items: MutableList<Grade>,
    private val canManage: Boolean = false,
    private val onEdit: ((Grade) -> Unit)? = null,
    private val onDelete: ((Grade) -> Unit)? = null
) : RecyclerView.Adapter<GradesAdapter.VH>() {

    inner class VH(view: View) : RecyclerView.ViewHolder(view) {
        val tvSubject: TextView = view.findViewById(R.id.tvSubject)
        val tvScore: TextView = view.findViewById(R.id.tvScore)
        val btnEdit: ImageButton = view.findViewById(R.id.btnEditGrade)
        val btnDelete: ImageButton = view.findViewById(R.id.btnDeleteGrade)
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): VH {
        val view = LayoutInflater.from(parent.context).inflate(R.layout.item_grade, parent, false)
        return VH(view)
    }

    override fun onBindViewHolder(holder: VH, position: Int) {
        val grade = items[position]
        holder.tvSubject.text = grade.subject
        holder.tvScore.text = grade.score

        val controlsVisibility = if (canManage) View.VISIBLE else View.GONE
        holder.btnEdit.visibility = controlsVisibility
        holder.btnDelete.visibility = controlsVisibility
        holder.btnEdit.setOnClickListener { onEdit?.invoke(grade) }
        holder.btnDelete.setOnClickListener { onDelete?.invoke(grade) }
    }

    override fun getItemCount(): Int = items.size

    fun setData(newList: List<Grade>) {
        items.clear()
        items.addAll(newList)
        notifyDataSetChanged()
    }

    fun addGrade(grade: Grade) {
        items.add(0, grade)
        notifyItemInserted(0)
    }

    fun updateGrade(grade: Grade) {
        val index = items.indexOfFirst { it.id == grade.id }
        if (index >= 0) {
            items[index] = grade
            notifyItemChanged(index)
        }
    }

    fun removeGrade(grade: Grade) {
        val index = items.indexOfFirst { it.id == grade.id }
        if (index >= 0) {
            items.removeAt(index)
            notifyItemRemoved(index)
        }
    }
}
