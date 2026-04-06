package com.example.universityapp.ui.schedule

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.AdapterView
import android.widget.ArrayAdapter
import android.widget.EditText
import androidx.fragment.app.Fragment
import androidx.recyclerview.widget.LinearLayoutManager
import com.example.universityapp.R
import com.example.universityapp.data.repository.ScheduleRepository
import com.example.universityapp.databinding.FragmentScheduleBinding
import com.example.universityapp.model.Schedule
import com.example.universityapp.model.UserSession
import com.google.android.material.dialog.MaterialAlertDialogBuilder

class ScheduleFragment : Fragment() {

    private var _binding: FragmentScheduleBinding? = null
    private val binding get() = _binding!!

    private val repo = ScheduleRepository()
    private var selectedGroup: String? = null

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = FragmentScheduleBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        val currentUser = UserSession.currentUser
        val currentRole = currentUser?.role ?: "student"

        binding.recyclerViewSchedule.layoutManager = LinearLayoutManager(requireContext())

        lateinit var scheduleAdapter: ScheduleAdapter
        scheduleAdapter = ScheduleAdapter(
            items = mutableListOf(),
            canManage = currentRole == "teacher",
            showGroup = currentRole == "teacher",
            onDelete = { item ->
                repo.delete(item.id)
                scheduleAdapter.remove(item)
            },
            onEdit = { item ->
                showScheduleDialog(existingItem = item) { updatedItem ->
                    repo.update(updatedItem)
                    scheduleAdapter.update(updatedItem)
                }
            }
        )
        val subjectsAdapter = SubjectsAdapter(mutableListOf())

        when (currentRole) {
            "teacher" -> {
                val groups = currentUser?.managedGroups.orEmpty()
                binding.cardGroupSelector.visibility = View.VISIBLE
                binding.cardStudentSelector.visibility = View.GONE
                binding.fabAddPair.visibility = View.VISIBLE
                binding.recyclerViewSchedule.adapter = scheduleAdapter
                selectedGroup = groups.firstOrNull()

                val spinnerAdapter = ArrayAdapter(
                    requireContext(),
                    android.R.layout.simple_spinner_item,
                    groups
                ).also {
                    it.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item)
                }
                binding.spinnerScheduleGroup.adapter = spinnerAdapter
                binding.spinnerScheduleGroup.onItemSelectedListener = object : AdapterView.OnItemSelectedListener {
                    override fun onItemSelected(parent: AdapterView<*>?, view: View?, position: Int, id: Long) {
                        selectedGroup = groups.getOrNull(position)
                        scheduleAdapter.setData(selectedGroup?.let(repo::getForGroup).orEmpty())
                    }

                    override fun onNothingSelected(parent: AdapterView<*>?) = Unit
                }

                scheduleAdapter.setData(selectedGroup?.let(repo::getForGroup).orEmpty())
            }

            "student" -> {
                binding.cardGroupSelector.visibility = View.GONE
                binding.cardStudentSelector.visibility = View.VISIBLE
                binding.fabAddPair.visibility = View.GONE
                selectedGroup = currentUser?.group

                val scheduleItems = selectedGroup?.let(repo::getForGroup).orEmpty()
                val uniqueSubjects = scheduleItems.map { it.subject }.distinct()
                binding.recyclerViewSchedule.adapter = scheduleAdapter
                scheduleAdapter.setData(scheduleItems)
                subjectsAdapter.setData(uniqueSubjects)

                binding.toggleStudentScheduleMode.check(R.id.btnTodaySchedule)
                binding.toggleStudentScheduleMode.addOnButtonCheckedListener { _, checkedId, isChecked ->
                    if (!isChecked) return@addOnButtonCheckedListener
                    when (checkedId) {
                        R.id.btnTodaySchedule -> {
                            binding.recyclerViewSchedule.adapter = scheduleAdapter
                            scheduleAdapter.setData(scheduleItems)
                        }

                        R.id.btnAllSubjects -> {
                            binding.recyclerViewSchedule.adapter = subjectsAdapter
                            subjectsAdapter.setData(uniqueSubjects)
                        }
                    }
                }
            }

            else -> {
                binding.cardGroupSelector.visibility = View.GONE
                binding.cardStudentSelector.visibility = View.GONE
                binding.fabAddPair.visibility = View.GONE
                binding.recyclerViewSchedule.adapter = scheduleAdapter
                scheduleAdapter.setData(emptyList())
            }
        }

        binding.fabAddPair.setOnClickListener {
            showScheduleDialog(existingItem = null) { newItem ->
                repo.add(newItem)
                scheduleAdapter.add(newItem)
            }
        }
    }

    private fun showScheduleDialog(existingItem: Schedule?, onSave: (Schedule) -> Unit) {
        val dialogView = layoutInflater.inflate(R.layout.dialog_schedule_entry, null)
        val subjectInput = dialogView.findViewById<EditText>(R.id.etSubject)
        val timeInput = dialogView.findViewById<EditText>(R.id.etTime)
        val teacherInput = dialogView.findViewById<EditText>(R.id.etTeacher)
        val roomInput = dialogView.findViewById<EditText>(R.id.etRoom)

        subjectInput.setText(existingItem?.subject.orEmpty())
        timeInput.setText(existingItem?.time.orEmpty())
        teacherInput.setText(existingItem?.teacher ?: UserSession.currentUser?.name.orEmpty())
        roomInput.setText(existingItem?.room.orEmpty())

        MaterialAlertDialogBuilder(requireContext())
            .setTitle(
                if (existingItem == null) {
                    R.string.dialog_add_schedule_title
                } else {
                    R.string.dialog_edit_schedule_title
                }
            )
            .setView(dialogView)
            .setPositiveButton(R.string.dialog_positive_add) { _, _ ->
                val group = existingItem?.group ?: selectedGroup ?: "CS-101"
                val item = Schedule(
                    id = existingItem?.id ?: (System.currentTimeMillis() % Int.MAX_VALUE).toInt(),
                    subject = subjectInput.text.toString().trim(),
                    time = timeInput.text.toString().trim(),
                    teacher = teacherInput.text.toString().trim(),
                    room = roomInput.text.toString().trim(),
                    group = group
                )
                onSave(item)
            }
            .setNegativeButton(R.string.dialog_negative_cancel, null)
            .show()
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}
