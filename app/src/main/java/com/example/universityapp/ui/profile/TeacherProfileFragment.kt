package com.example.universityapp.ui.profile

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.AdapterView
import android.widget.ArrayAdapter
import android.widget.EditText
import android.widget.TextView
import androidx.fragment.app.Fragment
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.example.universityapp.R
import com.example.universityapp.data.repository.AuthRepository
import com.example.universityapp.data.repository.GradesRepository
import com.example.universityapp.databinding.FragmentTeacherProfileBinding
import com.example.universityapp.model.Grade
import com.example.universityapp.model.User
import com.example.universityapp.model.UserSession
import com.google.android.material.button.MaterialButton
import com.google.android.material.dialog.MaterialAlertDialogBuilder

class TeacherProfileFragment : Fragment() {

    private var _binding: FragmentTeacherProfileBinding? = null
    private val binding get() = _binding!!

    private val authRepository = AuthRepository()
    private val gradesRepository = GradesRepository()

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = FragmentTeacherProfileBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        val teacher = UserSession.currentUser
        val managedGroups = teacher?.managedGroups.orEmpty()

        binding.tvName.text = teacher?.name.orEmpty()
        binding.tvManagedGroups.text = getString(
            R.string.teacher_profile_groups_template,
            managedGroups.joinToString(", ")
        )

        binding.recyclerViewStudents.layoutManager = LinearLayoutManager(requireContext())
        val studentsAdapter = StudentsAdapter(mutableListOf()) { student ->
            showGradesDialog(student)
        }
        binding.recyclerViewStudents.adapter = studentsAdapter

        val spinnerAdapter = ArrayAdapter(
            requireContext(),
            android.R.layout.simple_spinner_item,
            managedGroups
        ).also {
            it.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item)
        }
        binding.spinnerGroup.adapter = spinnerAdapter
        binding.spinnerGroup.onItemSelectedListener = object : AdapterView.OnItemSelectedListener {
            override fun onItemSelected(parent: AdapterView<*>?, view: View?, position: Int, id: Long) {
                val selectedGroup = managedGroups.getOrNull(position) ?: return
                studentsAdapter.setData(authRepository.getStudentsByGroup(selectedGroup))
            }

            override fun onNothingSelected(parent: AdapterView<*>?) = Unit
        }

        managedGroups.firstOrNull()?.let { firstGroup ->
            studentsAdapter.setData(authRepository.getStudentsByGroup(firstGroup))
        }
    }

    private fun showGradesDialog(student: User) {
        val dialogView = layoutInflater.inflate(R.layout.dialog_student_grades, null)
        val subtitleView = dialogView.findViewById<TextView>(R.id.tvStudentDialogSubtitle)
        val emptyView = dialogView.findViewById<TextView>(R.id.tvEmptyGrades)
        val recyclerView = dialogView.findViewById<RecyclerView>(R.id.recyclerViewStudentGrades)
        val addButton = dialogView.findViewById<MaterialButton>(R.id.btnAddGrade)

        lateinit var gradesAdapter: GradesAdapter
        gradesAdapter = GradesAdapter(
            items = gradesRepository.getGradesForUser(student.id).toMutableList(),
            canManage = true,
            onEdit = { grade ->
                showGradeDialog(existingGrade = grade) { updatedGrade ->
                    gradesRepository.updateGrade(student.id, updatedGrade)
                    gradesAdapter.updateGrade(updatedGrade)
                    updateGradesEmptyState(gradesAdapter, recyclerView, emptyView)
                }
            },
            onDelete = { grade ->
                gradesRepository.deleteGrade(student.id, grade.id)
                gradesAdapter.removeGrade(grade)
                updateGradesEmptyState(gradesAdapter, recyclerView, emptyView)
            }
        )

        subtitleView.text = getString(R.string.student_grades_dialog_subtitle, student.group ?: "-")
        recyclerView.layoutManager = LinearLayoutManager(requireContext())
        recyclerView.adapter = gradesAdapter
        updateGradesEmptyState(gradesAdapter, recyclerView, emptyView)

        addButton.setOnClickListener {
            showGradeDialog(existingGrade = null) { newGrade ->
                gradesRepository.addGrade(student.id, newGrade)
                gradesAdapter.addGrade(newGrade)
                updateGradesEmptyState(gradesAdapter, recyclerView, emptyView)
            }
        }

        MaterialAlertDialogBuilder(requireContext())
            .setTitle(student.name)
            .setView(dialogView)
            .setPositiveButton(R.string.close_action, null)
            .show()
    }

    private fun showGradeDialog(existingGrade: Grade?, onSave: (Grade) -> Unit) {
        val dialogView = layoutInflater.inflate(R.layout.dialog_grade_entry, null)
        val subjectInput = dialogView.findViewById<EditText>(R.id.etSubject)
        val scoreInput = dialogView.findViewById<EditText>(R.id.etScore)

        subjectInput.setText(existingGrade?.subject.orEmpty())
        scoreInput.setText(existingGrade?.score.orEmpty())

        MaterialAlertDialogBuilder(requireContext())
            .setTitle(
                if (existingGrade == null) {
                    R.string.dialog_add_grade_title
                } else {
                    R.string.dialog_edit_grade_title
                }
            )
            .setView(dialogView)
            .setPositiveButton(R.string.dialog_positive_add) { _, _ ->
                val grade = Grade(
                    id = existingGrade?.id ?: (System.currentTimeMillis() % Int.MAX_VALUE).toInt(),
                    subject = subjectInput.text.toString().trim(),
                    score = scoreInput.text.toString().trim()
                )
                onSave(grade)
            }
            .setNegativeButton(R.string.dialog_negative_cancel, null)
            .show()
    }

    private fun updateGradesEmptyState(
        adapter: GradesAdapter,
        recyclerView: RecyclerView,
        emptyView: TextView
    ) {
        val hasItems = adapter.itemCount > 0
        recyclerView.visibility = if (hasItems) View.VISIBLE else View.GONE
        emptyView.visibility = if (hasItems) View.GONE else View.VISIBLE
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}
