package com.example.universityapp.ui.auth

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.view.inputmethod.EditorInfo
import android.widget.Toast
import androidx.fragment.app.Fragment
import androidx.fragment.app.viewModels
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.lifecycleScope
import androidx.lifecycle.repeatOnLifecycle
import androidx.navigation.fragment.findNavController
import androidx.navigation.fragment.navArgs
import androidx.navigation.navOptions
import com.example.universityapp.R
import com.example.universityapp.data.session.SessionManager
import com.example.universityapp.databinding.FragmentAuthBinding
import kotlinx.coroutines.launch

class AuthFragment : Fragment() {

    private var _binding: FragmentAuthBinding? = null
    private val binding get() = _binding!!
    private val args: AuthFragmentArgs by navArgs()
    private val viewModel: AuthViewModel by viewModels()

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = FragmentAuthBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        binding.btnLogin.setOnClickListener { tryLogin() }
        binding.etPassword.setOnEditorActionListener { _, actionId, _ ->
            if (actionId == EditorInfo.IME_ACTION_DONE) {
                tryLogin()
                true
            } else {
                false
            }
        }

        observeViewModel()
    }

    private fun tryLogin() {
        viewModel.login(
            email = binding.etEmail.text.toString().trim(),
            password = binding.etPassword.text.toString(),
            roleFromSelection = args.role
        )
    }

    private fun observeViewModel() {
        viewLifecycleOwner.lifecycleScope.launch {
            viewLifecycleOwner.repeatOnLifecycle(Lifecycle.State.STARTED) {
                launch {
                    viewModel.uiState.collect { state ->
                        binding.btnLogin.isEnabled = !state.isLoading
                        binding.etEmail.isEnabled = !state.isLoading
                        binding.etPassword.isEnabled = !state.isLoading
                    }
                }

                launch {
                    viewModel.effects.collect { effect ->
                        when (effect) {
                            is AuthUiEffect.StartSession -> {
                                SessionManager.startSession(requireContext(), effect.session)
                                findNavController().navigate(
                                    R.id.profileFragment,
                                    null,
                                    navOptions {
                                        popUpTo(R.id.roleSelectionFragment) { inclusive = true }
                                        launchSingleTop = true
                                    }
                                )
                            }

                            AuthUiEffect.ShowInvalidCredentials -> {
                                Toast.makeText(
                                    requireContext(),
                                    R.string.auth_invalid_credentials,
                                    Toast.LENGTH_SHORT
                                ).show()
                            }

                            is AuthUiEffect.ShowMessage -> {
                                Toast.makeText(
                                    requireContext(),
                                    effect.messageRes,
                                    Toast.LENGTH_SHORT
                                ).show()
                            }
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
}
