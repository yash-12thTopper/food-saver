package com.foodsaver.app.util

import android.content.Context

class SessionManager(context: Context) {
    private val prefs = context.getSharedPreferences("food_saver_prefs", Context.MODE_PRIVATE)

    fun saveSession(userId: Long, role: String) {
        prefs.edit()
            .putLong("userId", userId)
            .putString("role", role)
            .apply()
    }

    fun getUserId(): Long = prefs.getLong("userId", -1L)
    fun getRole(): String? = prefs.getString("role", null)
    fun isLoggedIn(): Boolean = getUserId() != -1L

    fun clearSession() {
        prefs.edit().clear().apply()
    }
}
