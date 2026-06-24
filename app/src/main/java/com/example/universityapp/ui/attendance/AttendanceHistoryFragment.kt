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
import com.example.universityapp.databinding.FragmentAttendanceHistoryBinding
import com.example.universityapp.model.AttendanceRiskLevel
import kotlinx.coroutines.launch

class AttendanceHistoryFragment : Fragment() {

    private var _binding: FragmentAttendanceHistoryBinding? = null
    private val binding get() = _binding!!
    private val viewModel: AttendanceHistoryViewModel by viewModels()
    private lateinit var historyAdapter: AttendanceHistoryAdapter

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = FragmentAttendanceHistoryBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        historyAdapter = AttendanceHistoryAdapter(mutableListOf())
        binding.recyclerViewAttendanceHistory.layoutManager = LinearLayoutManager(requireContext())
        binding.recyclerViewAttendanceHistory.adapter = historyAdapter
        binding.btnAttendanceHistoryBack.setOnClickListener { findNavController().navigateUp() }

        observeViewModel()
    }

    private fun observeViewModel() {
        viewLifecycleOwner.lifecycleScope.launch {
            viewLifecycleOwner.repeatOnLifecycle(Lifecycle.State.STARTED) {
                viewModel.uiState.collect(::renderState)
            }
        }
    }

    private fun renderState(state: AttendanceHistoryUiState) {
        binding.progressAttendanceHistory.visibility = if (state.isLoading) View.VISIBLE else View.GONE
        binding.contentAttendanceHistory.visibility = if (state.isLoading) View.INVISIBLE else View.VISIBLE

        val summary = state.attendanceSummary
        val riskLevel = summary?.riskLevel ?: AttendanceRiskLevel.LOW
        binding.tvAttendanceHistoryPercent.text = if (summary?.hasAttendanceData == true) {
            getString(R.string.attendance_percent_template, summary.attendancePercent)
        } else {
            getString(R.string.attendance_percent_empty)
        }
        binding.tvAttendanceHistoryRisk.text = if (summary?.hasAttendanceData == true) {
            getString(riskLevel.toRiskLabelRes())
        } else {
            getString(R.string.attendance_risk_no_data)
        }
        binding.tvAttendanceHistoryRisk.setTextColor(
            ContextCompat.getColor(
                requireContext(),
                if (summary?.hasAttendanceData == true) riskLevel.toRiskColorRes() else R.color.text_secondary
            )
        )
        binding.tvAttendanceHistoryStats.text = getString(
            R.string.attendance_summary_stats_template,
            summary?.totalSessions ?: 0,
            summary?.absentCount ?: 0,
            summary?.lateCount ?: 0
        )

        binding.tvAttendanceHistoryEmpty.visibility = if (state.historyItems.isEmpty()) View.VISIBLE else View.GONE
        binding.recyclerViewAttendanceHistory.visibility = if (state.historyItems.isEmpty()) View.GONE else View.VISIBLE
        historyAdapter.setData(state.historyItems)
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}
