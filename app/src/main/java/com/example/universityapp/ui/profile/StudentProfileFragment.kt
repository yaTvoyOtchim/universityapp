package com.example.universityapp.ui.profile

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
import com.example.universityapp.databinding.FragmentStudentProfileBinding
import com.example.universityapp.model.AttendanceHistoryItem
import com.example.universityapp.model.AttendanceRiskLevel
import com.example.universityapp.ui.attendance.toAttendanceStatusLabelRes
import com.example.universityapp.ui.attendance.toRiskColorRes
import com.example.universityapp.ui.attendance.toRiskLabelRes
import kotlinx.coroutines.launch

class StudentProfileFragment : Fragment() {

    private var _binding: FragmentStudentProfileBinding? = null
    private val binding get() = _binding!!
    private val profileViewModel: ProfileViewModel by viewModels({ requireParentFragment() })
    private val studentViewModel: StudentProfileViewModel by viewModels()
    private lateinit var gradesAdapter: GradesAdapter

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = FragmentStudentProfileBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        binding.recyclerViewGrades.layoutManager = LinearLayoutManager(requireContext())
        binding.recyclerViewGrades.isNestedScrollingEnabled = false
        gradesAdapter = GradesAdapter(mutableListOf())
        binding.recyclerViewGrades.adapter = gradesAdapter

        binding.cardQrPass.setOnClickListener {
            profileViewModel.uiState.value.currentUser?.let(::showProfileQrDialog)
        }
        binding.btnLogout.setOnClickListener { profileViewModel.logout() }
        binding.btnOpenAttendanceHistory.setOnClickListener {
            val navController = findNavController()
            if (navController.currentDestination?.id == R.id.profileFragment) {
                navController.navigate(R.id.attendanceHistoryFragment)
            }
        }

        observeViewModels()
    }

    private fun observeViewModels() {
        viewLifecycleOwner.lifecycleScope.launch {
            viewLifecycleOwner.repeatOnLifecycle(Lifecycle.State.STARTED) {
                launch {
                    studentViewModel.uiState.collect { state ->
                        val summary = state.attendanceSummary
                        val riskLevel = summary?.riskLevel ?: AttendanceRiskLevel.LOW
                        binding.tvName.text = state.studentName.ifBlank { getString(R.string.guest_name) }
                        binding.tvGroup.text = getString(R.string.group_template, state.group ?: "-")
                        binding.tvAttendancePercent.text = if (summary?.hasAttendanceData == true) {
                            getString(R.string.attendance_percent_template, summary.attendancePercent)
                        } else {
                            getString(R.string.attendance_percent_empty)
                        }
                        binding.progressAttendancePercent.progress = summary?.attendancePercent ?: 0
                        binding.progressAttendancePercent.setIndicatorColor(
                            ContextCompat.getColor(requireContext(), riskLevel.toRiskColorRes())
                        )
                        binding.tvAttendanceRisk.text = if (summary?.hasAttendanceData == true) {
                            getString(riskLevel.toRiskLabelRes())
                        } else {
                            getString(R.string.attendance_risk_no_data)
                        }
                        binding.tvAttendanceRisk.setTextColor(
                            ContextCompat.getColor(
                                requireContext(),
                                if (summary?.hasAttendanceData == true) riskLevel.toRiskColorRes() else R.color.text_secondary
                            )
                        )
                        binding.tvAttendanceStats.text = getString(
                            R.string.attendance_summary_stats_template,
                            summary?.totalSessions ?: 0,
                            summary?.absentCount ?: 0,
                            summary?.lateCount ?: 0
                        )
                        binding.tvAttendanceLatest.text = state.recentAttendance.firstOrNull()?.toPreviewText()
                            ?: getString(R.string.attendance_latest_empty)
                        gradesAdapter.setData(state.grades)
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
            }
        }
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }

    private fun AttendanceHistoryItem.toPreviewText(): String {
        return getString(
            R.string.attendance_latest_template,
            subject,
            lessonDate,
            getString(status.toAttendanceStatusLabelRes())
        )
    }
}
