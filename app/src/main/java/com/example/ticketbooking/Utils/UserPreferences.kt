package com.example.ticketbooking.Utils

import android.content.Context
import android.content.SharedPreferences

class UserPreferences(context: Context) {
    
    private val sharedPreferences: SharedPreferences = context.getSharedPreferences(
        "user_prefs",
        Context.MODE_PRIVATE
    )
    
    companion object {
        private const val KEY_USER_PHONE = "user_phone"
        private const val KEY_USER_EMAIL = "user_email"
        private const val KEY_USER_NAME = "user_name"
        private const val KEY_IS_SIGNED_IN = "is_signed_in"
        private const val KEY_GOOGLE_SIGNED_IN = "google_signed_in"
    }
    
    fun saveUserPhone(phoneNumber: String) {
        sharedPreferences.edit().putString(KEY_USER_PHONE, phoneNumber).apply()
    }
    
    fun getUserPhone(): String {
        return sharedPreferences.getString(KEY_USER_PHONE, "") ?: ""
    }
    
    fun saveUserEmail(email: String) {
        sharedPreferences.edit().putString(KEY_USER_EMAIL, email).apply()
    }
    
    fun getUserEmail(): String {
        return sharedPreferences.getString(KEY_USER_EMAIL, "") ?: ""
    }
    
    fun saveUserName(name: String) {
        sharedPreferences.edit().putString(KEY_USER_NAME, name).apply()
    }
    
    fun getUserName(): String {
        return sharedPreferences.getString(KEY_USER_NAME, "") ?: ""
    }
    
    fun setSignedIn(isSignedIn: Boolean) {
        sharedPreferences.edit().putBoolean(KEY_IS_SIGNED_IN, isSignedIn).apply()
    }
    
    fun isSignedIn(): Boolean {
        return sharedPreferences.getBoolean(KEY_IS_SIGNED_IN, false)
    }
    
    fun setGoogleSignedIn(isGoogleSignedIn: Boolean) {
        sharedPreferences.edit().putBoolean(KEY_GOOGLE_SIGNED_IN, isGoogleSignedIn).apply()
    }
    
    fun isGoogleSignedIn(): Boolean {
        return sharedPreferences.getBoolean(KEY_GOOGLE_SIGNED_IN, false)
    }
    
    fun clearUserData() {
        sharedPreferences.edit().clear().apply()
    }
    
    fun saveUserInfo(name: String, email: String, phone: String) {
        sharedPreferences.edit()
            .putString(KEY_USER_NAME, name)
            .putString(KEY_USER_EMAIL, email)
            .putString(KEY_USER_PHONE, phone)
            .putBoolean(KEY_IS_SIGNED_IN, true)
            .apply()
    }
} 