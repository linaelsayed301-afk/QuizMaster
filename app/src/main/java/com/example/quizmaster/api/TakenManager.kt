package com.example.quizmaster.api

import android.content.Context

class TokenManager(context: Context) {

    private val preferences = context.getSharedPreferences(
        "QuizMasterPrefs",
        Context.MODE_PRIVATE
    )

    fun saveToken(token: String) {
        preferences.edit()
            .putString("auth_token", token)
            .apply()
    }

    fun getToken(): String? {
        return preferences.getString("auth_token", null)
    }

    fun clearToken() {
        preferences.edit()
            .remove("auth_token")
            .apply()
    }
}