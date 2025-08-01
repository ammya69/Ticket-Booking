package com.example.ticketbooking.Utils

object AppConstants {
    // App Configuration
    const val APP_NAME = "TicketBooking"
    const val APP_VERSION = "1.0.0"
    const val MIN_SDK_VERSION = 24
    const val TARGET_SDK_VERSION = 36
    
    // Firebase Collections
    const val USERS_COLLECTION = "users"
    const val TICKETS_COLLECTION = "tickets"
    const val BOOKINGS_COLLECTION = "bookings"
    const val PAYMENTS_COLLECTION = "payments"
    const val NOTIFICATIONS_COLLECTION = "notifications"
    
    // Shared Preferences
    const val PREF_NAME = "TicketBookingPrefs"
    const val PREF_USER_ID = "user_id"
    const val PREF_USER_TOKEN = "user_token"
    const val PREF_IS_LOGGED_IN = "is_logged_in"
    const val PREF_USER_PROFILE = "user_profile"
    const val PREF_APP_THEME = "app_theme"
    const val PREF_NOTIFICATIONS_ENABLED = "notifications_enabled"
    
    // API Configuration
    const val API_BASE_URL = "https://api.ticketbooking.com"
    const val API_TIMEOUT = 30000L
    
    // Payment Configuration
    const val CURRENCY = "USD"
    const val PAYMENT_GATEWAY = "stripe"
    
    // Notification Channels
    const val BOOKING_CHANNEL_ID = "booking_notifications"
    const val PROMOTION_CHANNEL_ID = "promotion_notifications"
    const val SYSTEM_CHANNEL_ID = "system_notifications"
    
    // Animation Durations
    const val SPLASH_DURATION = 2000L
    const val TRANSITION_DURATION = 300L
    
    // Validation Rules
    const val MIN_PASSWORD_LENGTH = 8
    const val MAX_PHONE_LENGTH = 15
    const val MAX_NAME_LENGTH = 50
    
    // Error Messages
    const val ERROR_NETWORK = "Network error. Please check your connection."
    const val ERROR_INVALID_CREDENTIALS = "Invalid credentials. Please try again."
    const val ERROR_SOMETHING_WENT_WRONG = "Something went wrong. Please try again."
    const val ERROR_PAYMENT_FAILED = "Payment failed. Please try again."
    
    // Success Messages
    const val SUCCESS_BOOKING = "Booking successful! Your ticket has been sent to your email."
    const val SUCCESS_PAYMENT = "Payment successful! Your booking is confirmed."
    const val SUCCESS_PROFILE_UPDATE = "Profile updated successfully!"
} 