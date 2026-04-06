package com.example.universityapp.ui.auth

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.view.inputmethod.EditorInfo
import android.widget.Toast
import androidx.fragment.app.Fragment
import androidx.navigation.fragment.findNavController
import androidx.navigation.fragment.navArgs
import com.example.universityapp.R
import com.example.universityapp.data.repository.AuthRepository
import com.example.universityapp.databinding.FragmentAuthBinding
import com.example.universityapp.model.UserSession

class AuthFragment : Fragment() {

    private var _binding: FragmentAuthBinding? = null
    private val binding get() = _binding!!
    private val args: AuthFragmentArgs by navArgs()

    private val repo = AuthRepository()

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
    }

    private fun tryLogin() {
        val email = binding.etEmail.text.toString().trim()
        val password = binding.etPassword.text.toString()
        val user = repo.login(email, password, args.role)

        if (user != null) {
            UserSession.currentUser = user
            findNavController().navigate(AuthFragmentDirections.actionAuthFragmentToProfileFragment())
        } else {
            Toast.makeText(requireContext(), R.string.auth_invalid_credentials, Toast.LENGTH_SHORT).show()
        }
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}
