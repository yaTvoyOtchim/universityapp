package com.example.universityapp.ui.schedule

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.AdapterView
import android.widget.ArrayAdapter
import android.widget.EditText
import android.widget.Toast
import androidx.appcompat.app.AlertDialog
import androidx.core.os.bundleOf
import androidx.fragment.app.Fragment
import androidx.fragment.app.viewModels
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.lifecycleScope
import androidx.lifecycle.repeatOnLifecycle
import androidx.navigation.fragment.findNavController
import androidx.recyclerview.widget.LinearLayoutManager
import com.example.universityapp.R
import com.example.universityapp.databinding.FragmentScheduleBinding
import com.example.universityapp.model.Schedule
import com.google.android.material.dialog.MaterialAlertDialogBuilder
import com.google.android.material.textfield.TextInputLayout
import kotlinx.coroutines.launch

class ScheduleFragment : Fragment() {

    private var _binding: FragmentScheduleBinding? = null
    private val binding get() = _binding!!
    private val viewModel: ScheduleViewModel by viewModels()
    private lateinit var scheduleAdapter: ScheduleAdapter
    private lateinit var subjectsAdapter: SubjectsAdapter
    private lateinit var groupAdapter: ArrayAdapter<String>

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = FragmentScheduleBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        binding.recyclerViewSchedule.layoutManager = LinearLayoutManager(requireContext())
        scheduleAdapter = ScheduleAdapter(
            items = mutableListOf(),
            canManage = viewModel.uiState.value.canManageSchedule,
            showGroup = viewModel.uiState.value.isTeacher,
            onDelete = { item -> showDeleteScheduleConfirmation(item) },
            onEdit = { item ->
                showScheduleDialog(existingItem = item) { updatedItem ->
                    viewModel.updateSchedule(updatedItem)
                }
            },
            onOpenAttendance = { item ->
                val navController = findNavController()
                if (navController.currentDestination?.id == R.id.scheduleFragment) {
                    navController.navigate(
                        R.id.action_scheduleFragment_to_attendanceSessionFragment,
                        bundleOf("scheduleId" to item.id)
                    )
                }
            }
        )
        subjectsAdapter = SubjectsAdapter(mutableListOf())
        groupAdapter = ArrayAdapter(
            requireContext(),
            android.R.layout.simple_spinner_item,
            mutableListOf<String>()
        ).also {
            it.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item)
        }

        binding.recyclerViewSchedule.adapter = scheduleAdapter
        binding.spinnerScheduleGroup.adapter = groupAdapter
        binding.spinnerScheduleGroup.onItemSelectedListener = object : AdapterView.OnItemSelectedListener {
            override fun onItemSelected(parent: AdapterView<*>?, view: View?, position: Int, id: Long) {
                viewModel.selectGroup(groupAdapter.getItem(position))
            }

            override fun onNothingSelected(parent: AdapterView<*>?) = Unit
        }
        binding.toggleStudentScheduleMode.addOnButtonCheckedListener { _, checkedId, isChecked ->
            if (!isChecked) return@addOnButtonCheckedListener

            val mode = when (checkedId) {
                R.id.btnAllSubjects -> StudentScheduleMode.SUBJECTS
                else -> StudentScheduleMode.TODAY
            }
            viewModel.selectStudentMode(mode)
        }

        binding.fabAddPair.setOnClickListener {
            showScheduleDialog(existingItem = null) { newItem ->
                viewModel.addSchedule(newItem)
            }
        }

        observeViewModel()
    }

    private fun observeViewModel() {
        viewLifecycleOwner.lifecycleScope.launch {
            viewLifecycleOwner.repeatOnLifecycle(Lifecycle.State.STARTED) {
                launch {
                    viewModel.uiState.collect { state ->
                        renderState(state)
                    }
                }

                launch {
                    viewModel.effects.collect { effect ->
                        when (effect) {
                            is ScheduleUiEffect.ShowMessage -> {
                                Toast.makeText(requireContext(), effect.messageRes, Toast.LENGTH_SHORT).show()
                            }
                        }
                    }
                }
            }
        }
    }

    private fun renderState(state: ScheduleUiState) {
        scheduleAdapter.updateConfig(
            canManage = state.canManageSchedule,
            showGroup = state.isTeacher
        )
        scheduleAdapter.setData(state.scheduleItems)
        subjectsAdapter.setData(state.subjects)

        binding.cardGroupSelector.visibility = if (state.isTeacher) View.VISIBLE else View.GONE
        binding.cardStudentSelector.visibility = if (state.isTeacher) View.GONE else View.VISIBLE
        binding.fabAddPair.visibility = if (state.canManageSchedule) View.VISIBLE else View.GONE

        updateGroupSelector(state)
        updateStudentMode(state)
        binding.recyclerViewSchedule.adapter = if (
            state.isTeacher || state.studentMode == StudentScheduleMode.TODAY
        ) {
            scheduleAdapter
        } else {
            subjectsAdapter
        }
        val isEmpty = if (state.isTeacher || state.studentMode == StudentScheduleMode.TODAY) {
            state.scheduleItems.isEmpty()
        } else {
            state.subjects.isEmpty()
        }
        binding.tvScheduleEmpty.visibility = if (isEmpty) View.VISIBLE else View.GONE
        binding.recyclerViewSchedule.visibility = if (isEmpty) View.GONE else View.VISIBLE
    }

    private fun updateGroupSelector(state: ScheduleUiState) {
        if (currentGroupItems() != state.groups) {
            groupAdapter.clear()
            groupAdapter.addAll(state.groups)
            groupAdapter.notifyDataSetChanged()
        }

        val selectedIndex = state.groups.indexOf(state.selectedGroup)
        if (selectedIndex >= 0 && binding.spinnerScheduleGroup.selectedItemPosition != selectedIndex) {
            binding.spinnerScheduleGroup.setSelection(selectedIndex, false)
        }
    }

    private fun currentGroupItems(): List<String> {
        return buildList {
            repeat(groupAdapter.count) { index ->
                groupAdapter.getItem(index)?.let(::add)
            }
        }
    }

    private fun updateStudentMode(state: ScheduleUiState) {
        if (state.isTeacher) return

        val checkedButtonId = when (state.studentMode) {
            StudentScheduleMode.TODAY -> R.id.btnTodaySchedule
            StudentScheduleMode.SUBJECTS -> R.id.btnAllSubjects
        }

        if (binding.toggleStudentScheduleMode.checkedButtonId != checkedButtonId) {
            binding.toggleStudentScheduleMode.check(checkedButtonId)
        }
    }

    private fun showScheduleDialog(existingItem: Schedule?, onSave: (Schedule) -> Unit) {
        val dialogView = layoutInflater.inflate(R.layout.dialog_schedule_entry, null)
        val subjectLayout = dialogView.findViewById<TextInputLayout>(R.id.tilScheduleSubject)
        val timeLayout = dialogView.findViewById<TextInputLayout>(R.id.tilScheduleTime)
        val teacherLayout = dialogView.findViewById<TextInputLayout>(R.id.tilScheduleTeacher)
        val roomLayout = dialogView.findViewById<TextInputLayout>(R.id.tilScheduleRoom)
        val subjectInput = dialogView.findViewById<EditText>(R.id.etSubject)
        val timeInput = dialogView.findViewById<EditText>(R.id.etTime)
        val teacherInput = dialogView.findViewById<EditText>(R.id.etTeacher)
        val roomInput = dialogView.findViewById<EditText>(R.id.etRoom)

        subjectInput.setText(existingItem?.subject.orEmpty())
        timeInput.setText(existingItem?.time.orEmpty())
        teacherInput.setText(existingItem?.teacher ?: viewModel.uiState.value.teacherName)
        roomInput.setText(existingItem?.room.orEmpty())

        val dialog = MaterialAlertDialogBuilder(requireContext())
            .setTitle(
                if (existingItem == null) {
                    R.string.dialog_add_schedule_title
                } else {
                    R.string.dialog_edit_schedule_title
                }
            )
            .setView(dialogView)
            .setNegativeButton(R.string.dialog_negative_cancel, null)
            .setPositiveButton(R.string.dialog_positive_add, null)
            .create()

        dialog.setOnShowListener {
            dialog.getButton(AlertDialog.BUTTON_POSITIVE).setOnClickListener {
                val subject = subjectInput.text.toString().trim()
                val time = timeInput.text.toString().trim()
                val teacher = teacherInput.text.toString().trim()
                val room = roomInput.text.toString().trim()
                val group = existingItem?.group ?: viewModel.uiState.value.selectedGroup
                val validation = viewModel.validateSchedule(subject, time, teacher, room, group)
                applyScheduleValidation(
                    validation = validation,
                    subjectLayout = subjectLayout,
                    timeLayout = timeLayout,
                    teacherLayout = teacherLayout,
                    roomLayout = roomLayout
                )

                if (!validation.isValid) return@setOnClickListener

                onSave(
                    Schedule(
                        id = existingItem?.id ?: (System.currentTimeMillis() % Int.MAX_VALUE).toInt(),
                        subject = subject,
                        time = time,
                        teacher = teacher,
                        room = room,
                        group = group ?: "CS-101"
                    )
                )
                dialog.dismiss()
            }
        }

        dialog.show()
    }

    private fun showDeleteScheduleConfirmation(item: Schedule) {
        MaterialAlertDialogBuilder(requireContext())
            .setTitle(R.string.delete_schedule_confirm_title)
            .setMessage(R.string.delete_schedule_confirm_message)
            .setNegativeButton(R.string.dialog_negative_cancel, null)
            .setPositiveButton(R.string.dialog_delete_confirm) { _, _ ->
                viewModel.deleteSchedule(item.id)
            }
            .show()
    }

    private fun applyScheduleValidation(
        validation: ScheduleValidationResult,
        subjectLayout: TextInputLayout,
        timeLayout: TextInputLayout,
        teacherLayout: TextInputLayout,
        roomLayout: TextInputLayout
    ) {
        subjectLayout.error = validation.subjectErrorRes?.let(::getString)
        timeLayout.error = validation.timeErrorRes?.let(::getString)
        teacherLayout.error = validation.teacherErrorRes?.let(::getString)
        roomLayout.error = validation.roomErrorRes?.let(::getString)

        validation.groupErrorRes?.let { messageRes ->
            Toast.makeText(requireContext(), messageRes, Toast.LENGTH_SHORT).show()
        }
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}
