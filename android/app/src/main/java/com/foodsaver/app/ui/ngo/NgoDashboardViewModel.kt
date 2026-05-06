package com.foodsaver.app.ui.ngo

import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.foodsaver.app.model.FoodPostResponse
import com.foodsaver.app.network.RetrofitClient
import com.foodsaver.app.util.UiState
import kotlinx.coroutines.launch
import java.io.IOException

class NgoDashboardViewModel : ViewModel() {
    private val currentPosts = mutableListOf<FoodPostResponse>()
    private val _postsState = MutableLiveData<UiState<List<FoodPostResponse>>>(UiState.Idle)
    val postsState: LiveData<UiState<List<FoodPostResponse>>> = _postsState

    private val _acceptState = MutableLiveData<UiState<Long>>(UiState.Idle)
    val acceptState: LiveData<UiState<Long>> = _acceptState

    fun loadFoodPosts() {
        _postsState.value = UiState.Loading
        viewModelScope.launch {
            try {
                val response = RetrofitClient.instance.getAvailableFoodPosts()
                val body = response.body().orEmpty()
                if (response.isSuccessful) {
                    currentPosts.clear()
                    currentPosts.addAll(body)
                    _postsState.value = UiState.Success(currentPosts.toList())
                } else {
                    _postsState.value = UiState.Error("Could not load available food. Please try again.")
                }
            } catch (exception: IOException) {
                _postsState.value = UiState.Error("Could not reach the server.")
            } catch (exception: Exception) {
                _postsState.value = UiState.Error("Could not load available food. Please try again.")
            }
        }
    }

    fun acceptFoodPost(id: Long) {
        _acceptState.value = UiState.Loading
        viewModelScope.launch {
            try {
                val response = RetrofitClient.instance.acceptFoodPost(id)
                if (response.isSuccessful) {
                    currentPosts.removeAll { it.id == id }
                    _postsState.value = UiState.Success(currentPosts.toList())
                    _acceptState.value = UiState.Success(id)
                } else {
                    _acceptState.value = UiState.Error("Could not accept this food post. Please try again.")
                }
            } catch (exception: IOException) {
                _acceptState.value = UiState.Error("Could not reach the server.")
            } catch (exception: Exception) {
                _acceptState.value = UiState.Error("Could not accept this food post. Please try again.")
            }
        }
    }

    fun resetAcceptState() {
        _acceptState.value = UiState.Idle
    }
}
