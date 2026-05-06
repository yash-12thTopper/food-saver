package com.foodsaver.app.ui.role

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.core.os.bundleOf
import androidx.fragment.app.Fragment
import androidx.fragment.app.viewModels
import androidx.navigation.NavOptions
import androidx.navigation.fragment.findNavController
import com.foodsaver.app.R
import com.foodsaver.app.databinding.FragmentRoleSelectionBinding
import com.foodsaver.app.util.SessionManager

class RoleSelectionFragment : Fragment() {
    private var _binding: FragmentRoleSelectionBinding? = null
    private val binding get() = _binding!!
    private val viewModel: RoleSelectionViewModel by viewModels()

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = FragmentRoleSelectionBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        val sessionManager = SessionManager(requireContext())
        if (sessionManager.isLoggedIn()) {
            navigateToDashboard(sessionManager.getRole())
            return
        }

        binding.buttonHotel.setOnClickListener {
            findNavController().navigate(
                R.id.action_roleSelectionFragment_to_registerFragment,
                bundleOf("role" to "HOTEL")
            )
        }

        binding.buttonNgo.setOnClickListener {
            findNavController().navigate(
                R.id.action_roleSelectionFragment_to_registerFragment,
                bundleOf("role" to "NGO")
            )
        }

        binding.textLoginLink.setOnClickListener {
            findNavController().navigate(R.id.action_roleSelectionFragment_to_loginFragment)
        }
    }

    private fun navigateToDashboard(role: String?) {
        val destination = if (role == "HOTEL") {
            R.id.hotelDashboardFragment
        } else {
            R.id.ngoDashboardFragment
        }
        val options = NavOptions.Builder()
            .setPopUpTo(R.id.roleSelectionFragment, true)
            .build()
        findNavController().navigate(destination, null, options)
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}
