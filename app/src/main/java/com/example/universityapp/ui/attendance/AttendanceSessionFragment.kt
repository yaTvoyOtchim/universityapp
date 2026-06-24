package com.example.universityapp.ui.attendance

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.core.content.ContextCompat
import androidx.fragment.app.Fragment
import androidx.fragment.app.viewModels
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.lifecycleScope
import androidx.lifecycle.repeatOnLifecycle
import androidx.navigation.fragment.findNavController
import androidx.recyclerview.widget.LinearLayoutManager
import com.example.universityapp.R
import com.example.universityapp.databinding.FragmentAttendanceSessionBinding
import com.example.universityapp.model.AttendanceStatus
import com.google.android.material.dialog.MaterialAlertDialogBuilder
import com.google.android.material.snackbar.Snackbar
import kotlinx.coroutines.launch

class AttendanceSessionFragment : Fragment() {

    private var _binding: FragmentAttendanceSessionBinding? = null
    private val binding get() = _binding!!
    private val viewModel: AttendanceSessionViewModel by viewModels()
    private lateinit var studentsAdapter: AttendanceStudentAdapter

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = FragmentAttendanceSessionBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        studentsAdapter = AttendanceStudentAdapter(mutableListOf()) { student ->
            showStatusDialog(student)
        }
        binding.recyclerViewAttendanceStudents.layoutManager = LinearLayoutManager(requireContext())
        binding.recyclerViewAttendanceStudents.adapter = studentsAdapter
        binding.btnAttendanceBack.setOnClickListener { findNavController().navigateUp() }
        binding.btnMarkAllPresent.setOnClickListener { viewModel.markAllPresent() }
        binding.btnCloseAttendanceSession.setOnClickListener { showCloseSessionConfirmation() }

        observeViewModel()
    }

    private fun observeViewModel() {
        viewLifecycleOwner.lifecycleScope.launch {
            viewLifecycleOwner.repeatOnLifecycle(Lifecycle.State.STARTED) {
                launch {
                    viewModel.uiState.collect(::renderState)
                }

                launch {
                    viewModel.effects.collect { effect ->
                        when (effect) {
                            is AttendanceSessionUiEffect.ShowMessage -> {
                                Snackbar.make(binding.root, effect.messageRes, Snackbar.LENGTH_SHORT).show()
                            }

                            AttendanceSessionUiEffect.NavigateBack -> {
                                findNavController().navigateUp()
                            }
                        }
                    }
                }
            }
        }
    }

    private fun renderState(state: AttendanceSessionUiState) {
        binding.progressAttendance.visibility = if (state.isLoading) View.VISIBLE else View.GONE
        binding.contentAttendance.visibility = if (state.isLoading) View.INVISIBLE else View.VISIBLE

        binding.tvAttendanceSessionTitle.text = state.subject
        binding.tvAttendanceSessionMeta.text = getString(
            R.string.attendance_session_subject_group_template,
            state.group,
            state.lessonDate
        )
        binding.tvAttendanceSessionStatus.text = getString(
            if (state.isClosed) {
                R.string.attendance_session_closed_status
            } else {
                R.string.attendance_session_open_status
            }
        )
        binding.tvAttendanceSessionStatus.setTextColor(
            ContextCompat.getColor(
                requireContext(),
                if (state.isClosed) R.color.text_secondary else R.color.success
            )
        )
        binding.tvAttendanceSessionProgress.text = getString(
            R.string.attendance_session_progress_template,
            state.markedCount,
            state.totalCount
        )
        binding.tvAttendanceGroupAverage.text = getString(
            R.string.attendance_group_average_template,
            state.groupSummary?.averageAttendancePercent ?: 0
        )
        binding.tvAttendanceGroupRisk.text = getString(
            R.string.attendance_group_risk_template,
            state.groupSummary?.highRiskCount ?: 0,
            state.groupSummary?.mediumRiskCount ?: 0,
            state.groupSummary?.lowRiskCount ?: 0
        )
        binding.tvAttendanceGroupRisk.setTextColor(
            ContextCompat.getColor(
                requireContext(),
                if ((state.groupSummary?.highRiskCount ?: 0) > 0) R.color.danger else R.color.text_secondary
            )
        )
        binding.tvAttendanceRiskStudents.text = if (state.atRiskStudentsLabel.isBlank()) {
            getString(R.string.attendance_group_risk_students_empty)
        } else {
            getString(R.string.attendance_group_risk_students_template, state.atRiskStudentsLabel)
        }
        binding.btnMarkAllPresent.visibility = if (state.isClosed || state.students.isEmpty()) View.GONE else View.VISIBLE
        binding.btnMarkAllPresent.isEnabled = state.students.any { it.status == null }
        binding.btnMarkAllPresent.alpha = if (binding.btnMarkAllPresent.isEnabled) 1f else 0.5f
        binding.btnCloseAttendanceSession.visibility = if (state.isClosed) View.GONE else View.VISIBLE
        binding.tvAttendanceEmpty.visibility = if (state.students.isEmpty()) View.VISIBLE else View.GONE
        binding.recyclerViewAttendanceStudents.visibility = if (state.students.isEmpty()) View.GONE else View.VISIBLE

        studentsAdapter.setData(state.students, state.isClosed)
    }

    private fun showCloseSessionConfirmation() {
        val state = viewModel.uiState.value
        MaterialAlertDialogBuilder(requireContext())
            .setTitle(R.string.attendance_close_confirm_title)
            .setMessage(
                getString(
                    R.string.attendance_close_confirm_message,
                    state.markedCount,
                    state.totalCount
                )
            )
            .setNegativeButton(R.string.dialog_negative_cancel, null)
            .setPositiveButton(R.string.attendance_close_session_action) { _, _ ->
                viewModel.closeSession()
            }
            .show()
    }

    private fun showStatusDialog(student: AttendanceStudentUiModel) {
        val statuses = listOf(
            AttendanceStatus.PRESENT,
            AttendanceStatus.LATE,
            AttendanceStatus.ABSENT,
            AttendanceStatus.EXCUSED
        )
        val labels = arrayOf(
            getString(R.string.attendance_status_present),
            getString(R.string.attendance_status_late),
            getString(R.string.attendance_status_absent),
            getString(R.string.attendance_status_excused)
        )

        MaterialAlertDialogBuilder(requireContext())
            .setTitle(getString(R.string.attendance_mark_dialog_title, student.studentName))
            .setItems(labels) { _, which ->
                viewModel.markAttendance(student.studentId, statuses[which])
            }
            .setNegativeButton(R.string.dialog_negative_cancel, null)
            .show()
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}
