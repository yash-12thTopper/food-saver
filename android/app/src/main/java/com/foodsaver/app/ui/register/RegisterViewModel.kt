package com.foodsaver.app.ui.register

import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.foodsaver.app.model.RegisterRequest
import com.foodsaver.app.model.UserResponse
import com.foodsaver.app.network.RetrofitClient
import com.foodsaver.app.util.UiState
import kotlinx.coroutines.launch
import java.io.IOException

class RegisterViewModel : ViewModel() {
    private val _registerState = MutableLiveData<UiState<UserResponse>>(UiState.Idle)
    val registerState: LiveData<UiState<UserResponse>> = _registerState

    fun register(request: RegisterRequest) {
        _registerState.value = UiState.Loading
        viewModelScope.launch {
            try {
                val response = RetrofitClient.instance.register(request)
                val body = response.body()
                _registerState.value = when {
                    response.isSuccessful && body != null -> UiState.Success(body)
                    response.code() == 409 -> UiState.Error("A account with this phone number already exists.")
                    else -> UiState.Error("Registration failed. Please try again.")
                }
            } catch (exception: IOException) {
                _registerState.value = UiState.Error("Could not reach the server. Make sure the backend is running.")
            } catch (exception: Exception) {
                _registerState.value = UiState.Error("Registration failed. Please try again.")
            }
        }
    }

    fun resetState() {
        _registerState.value = UiState.Idle
    }
}
