package com.foodsaver.app.network

import com.foodsaver.app.model.FoodPostRequest
import com.foodsaver.app.model.FoodPostResponse
import com.foodsaver.app.model.LoginRequest
import com.foodsaver.app.model.LoginResponse
import com.foodsaver.app.model.RegisterRequest
import com.foodsaver.app.model.UserResponse
import retrofit2.Response
import retrofit2.http.Body
import retrofit2.http.GET
import retrofit2.http.POST
import retrofit2.http.PUT
import retrofit2.http.Path

interface ApiService {
    @POST("users/register")
    suspend fun register(@Body user: RegisterRequest): Response<UserResponse>

    @POST("users/login")
    suspend fun login(@Body credentials: LoginRequest): Response<LoginResponse>

    @POST("food/add")
    suspend fun addFoodPost(@Body post: FoodPostRequest): Response<FoodPostResponse>

    @GET("food/available")
    suspend fun getAvailableFoodPosts(): Response<List<FoodPostResponse>>

    @PUT("food/accept/{id}")
    suspend fun acceptFoodPost(@Path("id") id: Long): Response<FoodPostResponse>
}
