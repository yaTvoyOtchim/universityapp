package com.example.universityapp.ui.profile

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.AdapterView
import android.widget.ArrayAdapter
import android.widget.EditText
import android.widget.TextView
import android.widget.Toast
import androidx.appcompat.app.AlertDialog
import androidx.fragment.app.Fragment
import androidx.fragment.app.viewModels
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.lifecycleScope
import androidx.lifecycle.repeatOnLifecycle
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.example.universityapp.R
import com.example.universityapp.databinding.FragmentTeacherProfileBinding
import com.example.universityapp.model.Grade
import com.example.universityapp.model.User
import com.google.android.material.button.MaterialButton
import com.google.android.material.dialog.MaterialAlertDialogBuilder
import com.google.android.material.textfield.TextInputLayout
import kotlinx.coroutines.launch

class TeacherProfileFragment : Fragment() {

    private var _binding: FragmentTeacherProfileBinding? = null
    private val binding get() = _binding!!

    private val profileViewModel: ProfileViewModel by viewModels({ requireParentFragment() })
    private val teacherViewModel: TeacherProfileViewModel by viewModels()
    private lateinit var studentsAdapter: StudentsAdapter
    private lateinit var groupAdapter: ArrayAdapter<String>

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = FragmentTeacherProfileBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        binding.recyclerViewStudents.layoutManager = LinearLayoutManager(requireContext())
        binding.recyclerViewStudents.isNestedScrollingEnabled = false
        studentsAdapter = StudentsAdapter(mutableListOf()) { student ->
            showGradesDialog(student.student)
        }
        binding.recyclerViewStudents.adapter = studentsAdapter

        groupAdapter = ArrayAdapter(
            requireContext(),
            android.R.layout.simple_spinner_item,
            mutableListOf<String>()
        ).also {
            it.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item)
        }
        binding.spinnerGroup.adapter = groupAdapter
        binding.spinnerGroup.onItemSelectedListener = object : AdapterView.OnItemSelectedListener {
            override fun onItemSelected(parent: AdapterView<*>?, view: View?, position: Int, id: Long) {
                teacherViewModel.selectGroup(groupAdapter.getItem(position))
            }

            override fun onNothingSelected(parent: AdapterView<*>?) = Unit
        }

        binding.cardQrPass.setOnClickListener {
            profileViewModel.uiState.value.currentUser?.let(::showProfileQrDialog)
        }

        binding.btnLogout.setOnClickListener {
            profileViewModel.logout()
        }

        observeViewModels()
    }

    private fun observeViewModels() {
        viewLifecycleOwner.lifecycleScope.launch {
            viewLifecycleOwner.repeatOnLifecycle(Lifecycle.State.STARTED) {
                launch {
                    teacherViewModel.uiState.collect { state ->
                        binding.tvName.text = state.teacherName
                        binding.tvManagedGroups.text = getString(
                            R.string.teacher_profile_groups_template,
                            state.managedGroups.joinToString(", ")
                        )
                        studentsAdapter.setData(state.students)
                        renderAttendanceAnalytics(state)
                        updateGroupSelector(state)
                    }
                }

                launch {
                    profileViewModel.uiState.collect { state ->
                        binding.btnLogout.isEnabled = !state.isLoggingOut
                        binding.btnLogout.alpha = if (state.isLoggingOut) 0.6f else 1f
                        state.currentUser?.let { currentUser ->
                            bindProfileQr(
                                user = currentUser,
                                imageView = binding.ivProfileQrCode,
                                metaView = binding.tvQrMeta
                            )
                        }
                    }
                }

                launch {
                    teacherViewModel.effects.collect { effect ->
                        when (effect) {
                            is TeacherProfileUiEffect.ShowMessage -> {
                                Toast.makeText(requireContext(), effect.messageRes, Toast.LENGTH_SHORT).show()
                            }
                        }
                    }
                }
            }
        }
    }

    private fun renderAttendanceAnalytics(state: TeacherProfileUiState) {
        val summary = state.groupAttendanceSummary
        binding.tvTeacherAttendanceSummary.text = if (summary == null) {
            getString(R.string.teacher_attendance_summary_empty)
        } else {
            getString(
                R.string.teacher_attendance_summary_template,
                summary.group,
                summary.averageAttendancePercent,
                summary.highRiskCount + summary.mediumRiskCount,
                summary.totalStudents
            )
        }

        binding.tvTeacherAttendanceRiskList.text = if (state.atRiskStudents.isEmpty()) {
            getString(R.string.teacher_attendance_risk_empty)
        } else {
            state.atRiskStudents.joinToString(separator = "\n") { student ->
                getString(
                    R.string.teacher_attendance_risk_item_template,
                    student.student.name,
                    student.attendancePercent
                )
            }
        }
    }

    private fun updateGroupSelector(state: TeacherProfileUiState) {
        if (currentGroupItems() != state.managedGroups) {
            groupAdapter.clear()
            groupAdapter.addAll(state.managedGroups)
            groupAdapter.notifyDataSetChanged()
        }

        val selectedIndex = state.managedGroups.indexOf(state.selectedGroup)
        if (selectedIndex >= 0 && binding.spinnerGroup.selectedItemPosition != selectedIndex) {
            binding.spinnerGroup.setSelection(selectedIndex, false)
        }
    }

    private fun currentGroupItems(): List<String> {
        return buildList {
            repeat(groupAdapter.count) { index ->
                groupAdapter.getItem(index)?.let(::add)
            }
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
            items = mutableListOf(),
            canManage = true,
            onEdit = { grade ->
                showGradeDialog(existingGrade = grade) { updatedGrade ->
                    viewLifecycleOwner.lifecycleScope.launch {
                        val updatedGrades = teacherViewModel.updateGrade(student.id, updatedGrade)
                        gradesAdapter.setData(updatedGrades)
                        updateGradesEmptyState(gradesAdapter, recyclerView, emptyView)
                    }
                }
            },
            onDelete = { grade ->
                showDeleteGradeConfirmation(student.id, grade, gradesAdapter, recyclerView, emptyView)
            }
        )

        subtitleView.text = getString(R.string.student_grades_dialog_subtitle, student.group ?: "-")
        recyclerView.layoutManager = LinearLayoutManager(requireContext())
        recyclerView.adapter = gradesAdapter
        updateGradesEmptyState(gradesAdapter, recyclerView, emptyView)
        viewLifecycleOwner.lifecycleScope.launch {
            val grades = teacherViewModel.getGradesForStudent(student.id)
            gradesAdapter.setData(grades)
            updateGradesEmptyState(gradesAdapter, recyclerView, emptyView)
        }

        addButton.setOnClickListener {
            showGradeDialog(existingGrade = null) { newGrade ->
                viewLifecycleOwner.lifecycleScope.launch {
                    val updatedGrades = teacherViewModel.addGrade(student.id, newGrade)
                    gradesAdapter.setData(updatedGrades)
                    updateGradesEmptyState(gradesAdapter, recyclerView, emptyView)
                }
            }
        }

        MaterialAlertDialogBuilder(requireContext())
            .setTitle(student.name)
            .setView(dialogView)
            .setPositiveButton(R.string.close_action, null)
            .show()
    }

    private fun showDeleteGradeConfirmation(
        studentId: Int,
        grade: Grade,
        gradesAdapter: GradesAdapter,
        recyclerView: RecyclerView,
        emptyView: TextView
    ) {
        MaterialAlertDialogBuilder(requireContext())
            .setTitle(R.string.delete_grade_confirm_title)
            .setMessage(R.string.delete_grade_confirm_message)
            .setNegativeButton(R.string.dialog_negative_cancel, null)
            .setPositiveButton(R.string.dialog_delete_confirm) { _, _ ->
                viewLifecycleOwner.lifecycleScope.launch {
                    val updatedGrades = teacherViewModel.deleteGrade(studentId, grade.id)
                    gradesAdapter.setData(updatedGrades)
                    updateGradesEmptyState(gradesAdapter, recyclerView, emptyView)
                }
            }
            .show()
    }

    private fun showGradeDialog(existingGrade: Grade?, onSave: (Grade) -> Unit) {
        val dialogView = layoutInflater.inflate(R.layout.dialog_grade_entry, null)
        val subjectLayout = dialogView.findViewById<TextInputLayout>(R.id.tilGradeSubject)
        val scoreLayout = dialogView.findViewById<TextInputLayout>(R.id.tilGradeScore)
        val subjectInput = dialogView.findViewById<EditText>(R.id.etSubject)
        val scoreInput = dialogView.findViewById<EditText>(R.id.etScore)

        subjectInput.setText(existingGrade?.subject.orEmpty())
        scoreInput.setText(existingGrade?.score.orEmpty())

        val dialog = MaterialAlertDialogBuilder(requireContext())
            .setTitle(
                if (existingGrade == null) {
                    R.string.dialog_add_grade_title
                } else {
                    R.string.dialog_edit_grade_title
                }
            )
            .setView(dialogView)
            .setNegativeButton(R.string.dialog_negative_cancel, null)
            .setPositiveButton(R.string.dialog_positive_add, null)
            .create()

        dialog.setOnShowListener {
            dialog.getButton(AlertDialog.BUTTON_POSITIVE).setOnClickListener {
                val subject = subjectInput.text.toString().trim()
                val score = scoreInput.text.toString().trim()
                val validation = teacherViewModel.validateGrade(subject, score)
                applyGradeValidation(validation, subjectLayout, scoreLayout)

                if (!validation.isValid) return@setOnClickListener

                onSave(
                    Grade(
                        id = existingGrade?.id ?: (System.currentTimeMillis() % Int.MAX_VALUE).toInt(),
                        subject = subject,
                        score = score
                    )
                )
                dialog.dismiss()
            }
        }

        dialog.show()
    }

    private fun applyGradeValidation(
        validation: GradeValidationResult,
        subjectLayout: TextInputLayout,
        scoreLayout: TextInputLayout
    ) {
        subjectLayout.error = validation.subjectErrorRes?.let(::getString)
        scoreLayout.error = validation.scoreErrorRes?.let(::getString)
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
