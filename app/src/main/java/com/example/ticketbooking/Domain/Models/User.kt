package com.example.ticketbooking.Domain.Models

import androidx.room.Entity
import androidx.room.PrimaryKey
import com.google.gson.annotations.SerializedName

@Entity(tableName = "users")
data class User(
    @PrimaryKey
    @SerializedName("id")
    val id: String,
    
    @SerializedName("name")
    val name: String,
    
    @SerializedName("email")
    val email: String,
    
    @SerializedName("phone")
    val phone: String,
    
    @SerializedName("profileImage")
    val profileImage: String? = null,
    
    @SerializedName("dateOfBirth")
    val dateOfBirth: String? = null,
    
    @SerializedName("gender")
    val gender: String? = null,
    
    @SerializedName("address")
    val address: Address? = null,
    
    @SerializedName("preferences")
    val preferences: UserPreferences? = null,
    
    @SerializedName("createdAt")
    val createdAt: Long = System.currentTimeMillis(),
    
    @SerializedName("updatedAt")
    val updatedAt: Long = System.currentTimeMillis(),
    
    @SerializedName("isActive")
    val isActive: Boolean = true,
    
    @SerializedName("lastLoginAt")
    val lastLoginAt: Long? = null
)

data class Address(
    @SerializedName("street")
    val street: String,
    
    @SerializedName("city")
    val city: String,
    
    @SerializedName("state")
    val state: String,
    
    @SerializedName("country")
    val country: String,
    
    @SerializedName("postalCode")
    val postalCode: String
)

data class UserPreferences(
    @SerializedName("language")
    val language: String = "en",
    
    @SerializedName("currency")
    val currency: String = "USD",
    
    @SerializedName("notificationsEnabled")
    val notificationsEnabled: Boolean = true,
    
    @SerializedName("emailNotifications")
    val emailNotifications: Boolean = true,
    
    @SerializedName("smsNotifications")
    val smsNotifications: Boolean = true,
    
    @SerializedName("pushNotifications")
    val pushNotifications: Boolean = true,
    
    @SerializedName("theme")
    val theme: String = "system",
    
    @SerializedName("seatPreference")
    val seatPreference: String? = null,
    
    @SerializedName("mealPreference")
    val mealPreference: String? = null
) 