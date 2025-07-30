package com.example.ticketbooking.Utils

import java.util.Date

data class UserData(
    val userId: String = "",
    val name: String = "",
    val email: String = "",
    val phoneNumber: String = "",
    val password: String ="",
    val registrationDate: Date = Date(),
    val isGoogleUser: Boolean = false,
    val googleAccountId: String = "",
    val lastLoginDate: Date = Date(),
    val isActive: Boolean = true,
    val profileImageUrl: String = "",
    val preferences: Map<String, Any> = mapOf()
) 