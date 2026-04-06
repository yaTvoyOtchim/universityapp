package com.example.universityapp.ui.profile

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.fragment.app.Fragment
import androidx.recyclerview.widget.LinearLayoutManager
import com.example.universityapp.R
import com.example.universityapp.data.repository.GradesRepository
import com.example.universityapp.databinding.FragmentStudentProfileBinding
import com.example.universityapp.model.UserSession

class StudentProfileFragment : Fragment() {

    private var _binding: FragmentStudentProfileBinding? = null
    private val binding get() = _binding!!
    private val gradesRepo = GradesRepository()

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = FragmentStudentProfileBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        val user = UserSession.currentUser
        binding.tvName.text = user?.name ?: getString(R.string.guest_name)
        binding.tvGroup.text = getString(R.string.group_template, user?.group ?: "—")

        binding.recyclerViewGrades.layoutManager = LinearLayoutManager(requireContext())
        val adapter = GradesAdapter(mutableListOf())
        binding.recyclerViewGrades.adapter = adapter

        user?.let {
            adapter.setData(gradesRepo.getGradesForUser(it.id))
        }
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}
