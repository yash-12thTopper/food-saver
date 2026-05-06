package com.foodsaver.app.model

data class RegisterRequest(
    val name: String,
    val phone: String,
    val password: String,
    val role: String,
    val address: String,
    val latitude: Double,
    val longitude: Double
)

data class LoginRequest(val phone: String, val password: String)

data class LoginResponse(val status: String, val userId: Long, val role: String)

data class UserResponse(
    val id: Long,
    val name: String,
    val phone: String,
    val role: String,
    val address: String,
    val latitude: Double,
    val longitude: Double
)

data class FoodPostRequest(
    val foodType: String,
    val foodDescription: String,
    val quantity: String,
    val pickupDeadline: String,
    val donorId: Long
)

data class FoodPostResponse(
    val id: Long,
    val foodType: String,
    val foodDescription: String,
    val quantity: String,
    val pickupDeadline: String,
    val status: String,
    val donorId: Long
)
