package com.foodsaver.app.ui.login

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.fragment.app.Fragment
import androidx.fragment.app.viewModels
import androidx.navigation.NavOptions
import androidx.navigation.fragment.findNavController
import com.foodsaver.app.R
import com.foodsaver.app.databinding.FragmentLoginBinding
import com.foodsaver.app.util.SessionManager
import com.foodsaver.app.util.UiState
import com.google.android.material.snackbar.Snackbar

class LoginFragment : Fragment() {
    private var _binding: FragmentLoginBinding? = null
    private val binding get() = _binding!!
    private val viewModel: LoginViewModel by viewModels()

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = FragmentLoginBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        binding.buttonLogin.setOnClickListener {
            val phone = binding.editPhone.text.toString().trim()
            val password = binding.editPassword.text.toString().trim()
            if (phone.isEmpty() || password.isEmpty()) {
                Snackbar.make(binding.root, "Please enter phone number and password.", Snackbar.LENGTH_LONG).show()
                return@setOnClickListener
            }
            viewModel.login(phone, password)
        }

        binding.textCreateAccountLink.setOnClickListener {
            if (!findNavController().popBackStack(R.id.roleSelectionFragment, false)) {
                findNavController().navigate(R.id.roleSelectionFragment)
            }
        }

        observeLoginState()
    }

    private fun observeLoginState() {
        viewModel.loginState.observe(viewLifecycleOwner) { state ->
            when (state) {
                UiState.Idle -> setLoading(false)
                UiState.Loading -> setLoading(true)
                is UiState.Success -> {
                    setLoading(false)
                    val loginResponse = state.data
                    SessionManager(requireContext()).saveSession(loginResponse.userId, loginResponse.role)
                    viewModel.resetState()
                    navigateToDashboard(loginResponse.role)
                }
                is UiState.Error -> {
                    setLoading(false)
                    Snackbar.make(binding.root, state.message, Snackbar.LENGTH_LONG).show()
                    viewModel.resetState()
                }
            }
        }
    }

    private fun navigateToDashboard(role: String) {
        val action = if (role == "HOTEL") {
            R.id.action_loginFragment_to_hotelDashboardFragment
        } else {
            R.id.action_loginFragment_to_ngoDashboardFragment
        }
        val options = NavOptions.Builder()
            .setPopUpTo(R.id.roleSelectionFragment, true)
            .build()
        findNavController().navigate(action, null, options)
    }

    private fun setLoading(loading: Boolean) {
        binding.buttonLogin.isEnabled = !loading
        binding.progressLogin.visibility = if (loading) View.VISIBLE else View.GONE
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}
