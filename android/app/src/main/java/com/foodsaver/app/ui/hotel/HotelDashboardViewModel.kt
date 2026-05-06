package com.foodsaver.app.ui.hotel

import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.foodsaver.app.model.FoodPostRequest
import com.foodsaver.app.model.FoodPostResponse
import com.foodsaver.app.network.RetrofitClient
import com.foodsaver.app.util.UiState
import kotlinx.coroutines.launch
import java.io.IOException

class HotelDashboardViewModel : ViewModel() {
    private val _postState = MutableLiveData<UiState<FoodPostResponse>>(UiState.Idle)
    val postState: LiveData<UiState<FoodPostResponse>> = _postState

    fun postFood(request: FoodPostRequest) {
        _postState.value = UiState.Loading
        viewModelScope.launch {
            try {
                val response = RetrofitClient.instance.addFoodPost(request)
                val body = response.body()
                _postState.value = if (response.isSuccessful && body != null) {
                    UiState.Success(body)
                } else {
                    UiState.Error("Food could not be posted. Please try again.")
                }
            } catch (exception: IOException) {
                _postState.value = UiState.Error("Could not reach the server. Make sure the backend is running.")
            } catch (exception: Exception) {
                _postState.value = UiState.Error("Food could not be posted. Please try again.")
            }
        }
    }

    fun resetState() {
        _postState.value = UiState.Idle
    }
}
