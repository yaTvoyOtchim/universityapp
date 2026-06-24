package com.example.universityapp.ui.profile

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Toast
import androidx.fragment.app.Fragment
import androidx.fragment.app.viewModels
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.lifecycleScope
import androidx.lifecycle.repeatOnLifecycle
import androidx.navigation.fragment.findNavController
import androidx.navigation.navOptions
import com.example.universityapp.R
import com.example.universityapp.data.session.SessionManager
import com.example.universityapp.databinding.FragmentProfileContainerBinding
import kotlinx.coroutines.launch

class ProfileFragment : Fragment() {

    private var _binding: FragmentProfileContainerBinding? = null
    private val binding get() = _binding!!
    private val viewModel: ProfileViewModel by viewModels()

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = FragmentProfileContainerBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        viewModel.refreshProfile()
        observeViewModel()
    }

    private fun observeViewModel() {
        viewLifecycleOwner.lifecycleScope.launch {
            viewLifecycleOwner.repeatOnLifecycle(Lifecycle.State.STARTED) {
                launch {
                    viewModel.uiState.collect { state ->
                        renderChild(state)
                    }
                }

                launch {
                    viewModel.effects.collect { effect ->
                        when (effect) {
                            ProfileUiEffect.Logout -> {
                                SessionManager.clearSession(requireContext())
                                viewModel.onLogoutHandled()
                                Toast.makeText(
                                    requireContext(),
                                    R.string.logout_success_message,
                                    Toast.LENGTH_SHORT
                                ).show()
                                findNavController().navigate(
                                    R.id.roleSelectionFragment,
                                    null,
                                    navOptions {
                                        popUpTo(R.id.profileFragment) { inclusive = true }
                                        launchSingleTop = true
                                    }
                                )
                            }
                        }
                    }
                }
            }
        }
    }

    private fun renderChild(state: ProfileUiState) {
        if (state.currentUser == null) return

        val existingChild = childFragmentManager.findFragmentById(binding.container.id)
        val expectedChildClass = if (state.isTeacher) {
            TeacherProfileFragment::class.java
        } else {
            StudentProfileFragment::class.java
        }

        if (existingChild?.javaClass == expectedChildClass) return

        val child = if (state.isTeacher) {
            TeacherProfileFragment()
        } else {
            StudentProfileFragment()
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
