package com.example.ticketbooking.Utils

import android.Manifest
import android.app.Activity
import android.content.Context
import android.content.pm.PackageManager
import android.telephony.SmsManager
import android.util.Log
import androidx.core.app.ActivityCompat
import androidx.core.content.ContextCompat

class SmsHelper(private val context: Context) {
    
    companion object {
        private const val TAG = "SmsHelper"
        private const val SMS_PERMISSION_REQUEST_CODE = 123
    }
    
    fun hasSmsPermission(): Boolean {
        return ContextCompat.checkSelfPermission(
            context,
            Manifest.permission.SEND_SMS
        ) == PackageManager.PERMISSION_GRANTED
    }
    
    fun requestSmsPermission(activity: Activity) {
        if (!hasSmsPermission()) {
            ActivityCompat.requestPermissions(
                activity,
                arrayOf(Manifest.permission.SEND_SMS),
                SMS_PERMISSION_REQUEST_CODE
            )
        }
    }
    
    fun sendTicketDownloadSms(
        phoneNumber: String,
        ticketDetails: String,
        onSuccess: () -> Unit,
        onError: (String) -> Unit
    ) {
        if (!hasSmsPermission()) {
            onError("SMS permission not granted")
            return
        }
        
        try {
            val message = createTicketDownloadMessage(ticketDetails)
            val smsManager = SmsManager.getDefault()
            
            // Split message if it's too long
            val parts = smsManager.divideMessage(message)
            if (parts.size > 1) {
                for (part in parts) {
                    smsManager.sendTextMessage(phoneNumber, null, part, null, null)
                }
            } else {
                smsManager.sendTextMessage(phoneNumber, null, message, null, null)
            }
            
            Log.d(TAG, "SMS sent successfully to $phoneNumber")
            onSuccess()
            
        } catch (e: Exception) {
            Log.e(TAG, "Failed to send SMS: ${e.message}")
            onError("Failed to send SMS: ${e.message}")
        }
    }
    
    private fun createTicketDownloadMessage(ticketDetails: String): String {
        return """
            🎫 Ticket Download Notification
            
            Your ticket has been successfully downloaded!
            
            $ticketDetails
            
            Thank you for using our Ticket Booking App!
            
            Safe travels! ✈️
        """.trimIndent()
    }
    
    fun sendBookingConfirmationSms(
        phoneNumber: String,
        bookingDetails: String,
        onSuccess: () -> Unit,
        onError: (String) -> Unit
    ) {
        if (!hasSmsPermission()) {
            onError("SMS permission not granted")
            return
        }
        
        try {
            val message = createBookingConfirmationMessage(bookingDetails)
            val smsManager = SmsManager.getDefault()
            
            val parts = smsManager.divideMessage(message)
            if (parts.size > 1) {
                for (part in parts) {
                    smsManager.sendTextMessage(phoneNumber, null, part, null, null)
                }
            } else {
                smsManager.sendTextMessage(phoneNumber, null, message, null, null)
            }
            
            Log.d(TAG, "Booking confirmation SMS sent successfully to $phoneNumber")
            onSuccess()
            
        } catch (e: Exception) {
            Log.e(TAG, "Failed to send booking confirmation SMS: ${e.message}")
            onError("Failed to send SMS: ${e.message}")
        }
    }
    
    private fun createBookingConfirmationMessage(bookingDetails: String): String {
        return """
            ✈️ Flight Booking Confirmation
            
            Your flight has been successfully booked!
            
            $bookingDetails
            
            You will receive your ticket shortly.
            
            Thank you for choosing our service!
            
            Happy journey! 🛫
        """.trimIndent()
    }
} 