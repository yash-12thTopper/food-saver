package com.foodsaver.app.ui.login

import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.foodsaver.app.model.LoginRequest
import com.foodsaver.app.model.LoginResponse
import com.foodsaver.app.network.RetrofitClient
import com.foodsaver.app.util.UiState
import kotlinx.coroutines.launch
import java.io.IOException

class LoginViewModel : ViewModel() {
    private val _loginState = MutableLiveData<UiState<LoginResponse>>(UiState.Idle)
    val loginState: LiveData<UiState<LoginResponse>> = _loginState

    fun login(phone: String, password: String) {
        _loginState.value = UiState.Loading
        viewModelScope.launch {
            try {
                val response = RetrofitClient.instance.login(LoginRequest(phone, password))
                val body = response.body()
                _loginState.value = when {
                    response.code() == 401 -> UiState.Error("Incorrect phone number or password.")
                    response.isSuccessful && body?.status == "success" -> UiState.Success(body)
                    else -> UiState.Error("Incorrect phone number or password.")
                }
            } catch (exception: IOException) {
                _loginState.value = UiState.Error("Could not reach the server.")
            } catch (exception: Exception) {
                _loginState.value = UiState.Error("Incorrect phone number or password.")
            }
        }
    }

    fun resetState() {
        _loginState.value = UiState.Idle
    }
}
