package com.foodsaver.app.ui.register

import android.Manifest
import android.annotation.SuppressLint
import android.content.pm.PackageManager
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.activity.result.contract.ActivityResultContracts
import androidx.core.content.ContextCompat
import androidx.fragment.app.Fragment
import androidx.fragment.app.viewModels
import androidx.navigation.fragment.findNavController
import com.foodsaver.app.R
import com.foodsaver.app.databinding.FragmentRegisterBinding
import com.foodsaver.app.model.RegisterRequest
import com.foodsaver.app.util.UiState
import com.google.android.gms.location.LocationServices
import com.google.android.material.snackbar.Snackbar
import java.util.Locale

class RegisterFragment : Fragment() {
    private var _binding: FragmentRegisterBinding? = null
    private val binding get() = _binding!!
    private val viewModel: RegisterViewModel by viewModels()
    private var selectedLatitude: Double? = null
    private var selectedLongitude: Double? = null
    private val fusedLocationClient by lazy {
        LocationServices.getFusedLocationProviderClient(requireActivity())
    }
    private val locationPermissionLauncher = registerForActivityResult(
        ActivityResultContracts.RequestPermission()
    ) { granted ->
        if (granted) {
            fillLocationFromDevice()
        } else {
            showManualLocationInputs()
        }
    }

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = FragmentRegisterBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        val role = requireArguments().getString("role", "NGO")
        binding.textRoleBadge.text = if (role == "HOTEL") "Hotel" else "NGO"

        binding.buttonBack.setOnClickListener {
            findNavController().popBackStack(R.id.roleSelectionFragment, false)
        }

        binding.buttonUseLocation.setOnClickListener {
            requestLocation()
        }

        binding.buttonCreateAccount.setOnClickListener {
            submitRegistration(role)
        }

        binding.textLoginLink.setOnClickListener {
            findNavController().navigate(R.id.action_registerFragment_to_loginFragment)
        }

        observeRegisterState()
    }

    private fun requestLocation() {
        val permission = Manifest.permission.ACCESS_FINE_LOCATION
        if (ContextCompat.checkSelfPermission(requireContext(), permission) == PackageManager.PERMISSION_GRANTED) {
            fillLocationFromDevice()
        } else {
            locationPermissionLauncher.launch(permission)
        }
    }

    @SuppressLint("MissingPermission")
    private fun fillLocationFromDevice() {
        fusedLocationClient.lastLocation
            .addOnSuccessListener { location ->
                if (location == null) {
                    showManualLocationInputs()
                    Snackbar.make(binding.root, "Could not find location. Please enter it manually.", Snackbar.LENGTH_LONG).show()
                    return@addOnSuccessListener
                }
                selectedLatitude = location.latitude
                selectedLongitude = location.longitude
                binding.manualLocationContainer.visibility = View.GONE
                binding.textLocationStatus.text = String.format(
                    Locale.US,
                    "Location added: %.5f, %.5f",
                    location.latitude,
                    location.longitude
                )
            }
            .addOnFailureListener {
                showManualLocationInputs()
                Snackbar.make(binding.root, "Could not find location. Please enter it manually.", Snackbar.LENGTH_LONG).show()
            }
    }

    private fun showManualLocationInputs() {
        selectedLatitude = null
        selectedLongitude = null
        binding.manualLocationContainer.visibility = View.VISIBLE
        binding.textLocationStatus.text = "Enter latitude and longitude manually."
    }

    private fun submitRegistration(role: String) {
        val name = binding.editFullName.text.toString().trim()
        val phone = binding.editPhone.text.toString().trim()
        val password = binding.editPassword.text.toString().trim()
        val address = binding.editAddress.text.toString().trim()
        val coordinates = getCoordinatesOrNull()

        if (name.isEmpty() || phone.isEmpty() || password.isEmpty() || address.isEmpty() || coordinates == null) {
            Snackbar.make(binding.root, "Please fill in all fields.", Snackbar.LENGTH_LONG).show()
            return
        }

        val request = RegisterRequest(
            name = name,
            phone = phone,
            password = password,
            role = role,
            address = address,
            latitude = coordinates.first,
            longitude = coordinates.second
        )
        viewModel.register(request)
    }

    private fun getCoordinatesOrNull(): Pair<Double, Double>? {
        val latitude = selectedLatitude
        val longitude = selectedLongitude
        if (latitude != null && longitude != null) {
            return latitude to longitude
        }

        if (binding.manualLocationContainer.visibility != View.VISIBLE) {
            return null
        }

        val manualLatitude = binding.editLatitude.text.toString().trim().toDoubleOrNull()
        val manualLongitude = binding.editLongitude.text.toString().trim().toDoubleOrNull()
        return if (manualLatitude != null && manualLongitude != null) {
            manualLatitude to manualLongitude
        } else {
            null
        }
    }

    private fun observeRegisterState() {
        viewModel.registerState.observe(viewLifecycleOwner) { state ->
            when (state) {
                UiState.Idle -> setLoading(false)
                UiState.Loading -> setLoading(true)
                is UiState.Success -> {
                    setLoading(false)
                    Snackbar.make(binding.root, "Account created. Please log in.", Snackbar.LENGTH_LONG).show()
                    viewModel.resetState()
                    findNavController().navigate(R.id.action_registerFragment_to_loginFragment)
                }
                is UiState.Error -> {
                    setLoading(false)
                    Snackbar.make(binding.root, state.message, Snackbar.LENGTH_LONG).show()
                    viewModel.resetState()
                }
            }
        }
    }

    private fun setLoading(loading: Boolean) {
        binding.buttonCreateAccount.isEnabled = !loading
        binding.progressRegister.visibility = if (loading) View.VISIBLE else View.GONE
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}
