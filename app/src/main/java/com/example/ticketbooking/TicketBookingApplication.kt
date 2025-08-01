package com.example.ticketbooking

import android.app.Application
import android.app.NotificationChannel
import android.app.NotificationManager
import android.content.Context
import android.os.Build
import androidx.hilt.work.HiltWorkerFactory
import androidx.work.Configuration
import com.example.ticketbooking.Utils.DataManager
import dagger.hilt.android.HiltAndroidApp
import javax.inject.Inject

@HiltAndroidApp
class TicketBookingApplication : Application(), Configuration.Provider {

    @Inject
    lateinit var workerFactory: HiltWorkerFactory

    @Inject
    lateinit var dataManager: DataManager

    override val workManagerConfiguration: Configuration
        get() = Configuration.Builder()
            .setWorkerFactory(workerFactory)
            .build()

    override fun onCreate() {
        super.onCreate()

        // Initialize database with production data
        dataManager.initializeDatabase()

        // Create notification channels
        createNotificationChannels()
    }

    private fun createNotificationChannels() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            val notificationManager = getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager

            // Booking notifications channel
            val bookingChannel = NotificationChannel(
                "booking_notifications",
                "Booking Notifications",
                NotificationManager.IMPORTANCE_HIGH
            ).apply {
                description = "Notifications for booking confirmations and updates"
                enableLights(true)
                enableVibration(true)
            }

            // Promotion notifications channel
            val promotionChannel = NotificationChannel(
                "promotion_notifications",
                "Promotions & Offers",
                NotificationManager.IMPORTANCE_DEFAULT
            ).apply {
                description = "Notifications for promotions and special offers"
                enableLights(false)
                enableVibration(false)
            }

            // System notifications channel
            val systemChannel = NotificationChannel(
                "system_notifications",
                "System Notifications",
                NotificationManager.IMPORTANCE_LOW
            ).apply {
                description = "System notifications and updates"
                enableLights(false)
                enableVibration(false)
            }

            notificationManager.createNotificationChannels(
                listOf(bookingChannel, promotionChannel, systemChannel)
            )
        }
    }
}