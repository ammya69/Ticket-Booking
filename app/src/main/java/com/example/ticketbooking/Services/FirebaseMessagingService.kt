package com.example.ticketbooking.Services

import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import android.media.RingtoneManager
import android.os.Build
import androidx.core.app.NotificationCompat
import com.example.ticketbooking.Activities.DashBoard.DashboardActivity
import com.example.ticketbooking.R
import com.example.ticketbooking.Utils.AppConstants
import com.google.firebase.messaging.FirebaseMessagingService
import com.google.firebase.messaging.RemoteMessage
import dagger.hilt.android.AndroidEntryPoint

@AndroidEntryPoint
class TicketBookingFirebaseMessagingService : FirebaseMessagingService() {

    override fun onMessageReceived(remoteMessage: RemoteMessage) {
        super.onMessageReceived(remoteMessage)

        // Handle data payload
        if (remoteMessage.data.isNotEmpty()) {
            val title = remoteMessage.data["title"] ?: "TicketBooking"
            val message = remoteMessage.data["message"] ?: "New notification"
            val type = remoteMessage.data["type"] ?: "general"
            sendNotification(title, message, type)
        }

        // Handle notification payload
        remoteMessage.notification?.let { notification ->
            sendNotification(
                notification.title ?: "TicketBooking",
                notification.body ?: "New notification",
                "general"
            )
        }
    }

    override fun onNewToken(token: String) {
        super.onNewToken(token)
        sendRegistrationToServer(token)
    }

    private fun sendRegistrationToServer(token: String) {
        // TODO: Implement token registration with your server
    }

    private fun sendNotification(title: String, messageBody: String, type: String) {
        val intent = Intent(this, DashboardActivity::class.java).apply {
            flags = Intent.FLAG_ACTIVITY_CLEAR_TOP or Intent.FLAG_ACTIVITY_SINGLE_TOP
            putExtra("notification_type", type)
        }

        val pendingIntent = PendingIntent.getActivity(
            this, 0, intent,
            PendingIntent.FLAG_ONE_SHOT or PendingIntent.FLAG_IMMUTABLE
        )

        val channelId = when (type) {
            "booking" -> AppConstants.BOOKING_CHANNEL_ID
            "promotion" -> AppConstants.PROMOTION_CHANNEL_ID
            else -> AppConstants.SYSTEM_CHANNEL_ID
        }

        val defaultSoundUri = RingtoneManager.getDefaultUri(RingtoneManager.TYPE_NOTIFICATION)
        val notificationBuilder = NotificationCompat.Builder(this, channelId)
            .setSmallIcon(R.drawable.ic_notification)
            .setContentTitle(title)
            .setContentText(messageBody)
            .setAutoCancel(true)
            .setSound(defaultSoundUri)
            .setContentIntent(pendingIntent)
            .setPriority(NotificationCompat.PRIORITY_HIGH)

        val notificationManager = getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager

        // Create notification channel for Android O and above
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            val channel = NotificationChannel(
                channelId,
                when (type) {
                    "booking" -> "Booking Notifications"
                    "promotion" -> "Promotions & Offers"
                    else -> "System Notifications"
                },
                when (type) {
                    "booking" -> NotificationManager.IMPORTANCE_HIGH
                    else -> NotificationManager.IMPORTANCE_DEFAULT
                }
            ).apply {
                description = when (type) {
                    "booking" -> "Notifications for booking confirmations and updates"
                    "promotion" -> "Notifications for promotions and special offers"
                    else -> "System notifications and updates"
                }
            }
            notificationManager.createNotificationChannel(channel)
        }

        notificationManager.notify(0, notificationBuilder.build())
    }
}