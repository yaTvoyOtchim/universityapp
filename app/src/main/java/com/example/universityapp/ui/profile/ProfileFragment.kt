package com.example.universityapp.ui.profile

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.fragment.app.Fragment
import com.example.universityapp.databinding.FragmentProfileContainerBinding
import com.example.universityapp.model.UserSession

class ProfileFragment : Fragment() {

    private var _binding: FragmentProfileContainerBinding? = null
    private val binding get() = _binding!!

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = FragmentProfileContainerBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        val role = UserSession.currentUser?.role ?: "student"
        val child = when (role) {
            "teacher" -> TeacherProfileFragment()
            "news_editor" -> EditorProfileFragment()
            else -> StudentProfileFragment()
        }

        childFragmentManager.beginTransaction()
            .replace(binding.container.id, child)
            .commit()
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}
