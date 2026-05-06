package com.foodsaver.app.ui.hotel

import android.app.DatePickerDialog
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.fragment.app.Fragment
import androidx.fragment.app.viewModels
import androidx.navigation.fragment.findNavController
import com.foodsaver.app.R
import com.foodsaver.app.databinding.FragmentHotelDashboardBinding
import com.foodsaver.app.model.FoodPostRequest
import com.foodsaver.app.util.SessionManager
import com.foodsaver.app.util.UiState
import com.google.android.material.snackbar.Snackbar
import java.util.Calendar
import java.util.Locale

class HotelDashboardFragment : Fragment() {
    private var _binding: FragmentHotelDashboardBinding? = null
    private val binding get() = _binding!!
    private val viewModel: HotelDashboardViewModel by viewModels()
    private lateinit var sessionManager: SessionManager

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = FragmentHotelDashboardBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        sessionManager = SessionManager(requireContext())

        binding.toolbar.inflateMenu(R.menu.menu_dashboard)
        binding.toolbar.setOnMenuItemClickListener { menuItem ->
            if (menuItem.itemId == R.id.action_logout) {
                logout()
                true
            } else {
                false
            }
        }

        binding.buttonPickDeadline.setOnClickListener {
            showDatePicker()
        }

        binding.buttonPostFood.setOnClickListener {
            submitFoodPost()
        }

        observePostState()
    }

    private fun showDatePicker() {
        val calendar = Calendar.getInstance()
        DatePickerDialog(
            requireContext(),
            { _, year, month, dayOfMonth ->
                binding.editPickupDeadline.setText(
                    String.format(Locale.US, "%04d-%02d-%02d", year, month + 1, dayOfMonth)
                )
            },
            calendar.get(Calendar.YEAR),
            calendar.get(Calendar.MONTH),
            calendar.get(Calendar.DAY_OF_MONTH)
        ).show()
    }

    private fun submitFoodPost() {
        val foodType = binding.editFoodType.text.toString().trim()
        val foodDescription = binding.editFoodDescription.text.toString().trim()
        val quantity = binding.editQuantity.text.toString().trim()
        val pickupDeadline = binding.editPickupDeadline.text.toString().trim()
        val donorId = sessionManager.getUserId()

        if (foodType.isEmpty() || foodDescription.isEmpty() || quantity.isEmpty() || pickupDeadline.isEmpty()) {
            Snackbar.make(binding.root, "Please fill in all fields.", Snackbar.LENGTH_LONG).show()
            return
        }

        if (donorId == -1L) {
            Snackbar.make(binding.root, "Please log in again.", Snackbar.LENGTH_LONG).show()
            logout()
            return
        }

        val request = FoodPostRequest(
            foodType = foodType,
            foodDescription = foodDescription,
            quantity = quantity,
            pickupDeadline = pickupDeadline,
            donorId = donorId
        )
        viewModel.postFood(request)
    }

    private fun observePostState() {
        viewModel.postState.observe(viewLifecycleOwner) { state ->
            when (state) {
                UiState.Idle -> setLoading(false)
                UiState.Loading -> setLoading(true)
                is UiState.Success -> {
                    setLoading(false)
                    clearFields()
                    Snackbar.make(binding.root, "Food posted! An NGO will be notified.", Snackbar.LENGTH_LONG).show()
                    viewModel.resetState()
                }
                is UiState.Error -> {
                    setLoading(false)
                    Snackbar.make(binding.root, state.message, Snackbar.LENGTH_LONG).show()
                    viewModel.resetState()
                }
            }
        }
    }

    private fun clearFields() {
        binding.editFoodType.text?.clear()
        binding.editFoodDescription.text?.clear()
        binding.editQuantity.text?.clear()
        binding.editPickupDeadline.text?.clear()
    }

    private fun setLoading(loading: Boolean) {
        binding.buttonPostFood.isEnabled = !loading
        binding.progressPostFood.visibility = if (loading) View.VISIBLE else View.GONE
    }

    private fun logout() {
        sessionManager.clearSession()
        findNavController().navigate(R.id.action_hotelDashboardFragment_to_roleSelectionFragment)
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}
