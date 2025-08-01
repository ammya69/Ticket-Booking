package com.example.ticketbooking.Activities

import android.content.Intent
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.example.ticketbooking.Activities.DashBoard.DashboardActivity
import com.example.ticketbooking.Activities.TicketDetail.TicketDetailActivity
import dagger.hilt.android.AndroidEntryPoint

@AndroidEntryPoint
class DeepLinkActivity : ComponentActivity() {
    
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        
        // Handle the deep link
        handleDeepLink(intent)
        
        // Show loading screen while processing
        setContent {
            MaterialTheme {
                Surface(
                    modifier = Modifier.fillMaxSize(),
                    color = MaterialTheme.colorScheme.background
                ) {
                    Box(
                        modifier = Modifier.fillMaxSize(),
                        contentAlignment = Alignment.Center
                    ) {
                        CircularProgressIndicator()
                    }
                }
            }
        }
    }
    
    private fun handleDeepLink(intent: Intent) {
        val data = intent.data
        if (data != null) {
            when {
                data.host?.contains("booking") == true -> {
                    // Handle booking deep link
                    val bookingId = data.getQueryParameter("bookingId")
                    if (bookingId != null) {
                        val intent = Intent(this, TicketDetailActivity::class.java).apply {
                            putExtra("booking_id", bookingId)
                        }
                        startActivity(intent)
                    } else {
                        startActivity(Intent(this, DashboardActivity::class.java))
                    }
                }
                data.host?.contains("flight") == true -> {
                    // Handle flight deep link
                    val flightId = data.getQueryParameter("flightId")
                    if (flightId != null) {
                        val intent = Intent(this, TicketDetailActivity::class.java).apply {
                            putExtra("flight_id", flightId)
                        }
                        startActivity(intent)
                    } else {
                        startActivity(Intent(this, DashboardActivity::class.java))
                    }
                }
                data.host?.contains("promo") == true -> {
                    // Handle promotion deep link
                    val promoCode = data.getQueryParameter("code")
                    val intent = Intent(this, DashboardActivity::class.java).apply {
                        putExtra("promo_code", promoCode)
                    }
                    startActivity(intent)
                }
                else -> {
                    // Default to dashboard
                    startActivity(Intent(this, DashboardActivity::class.java))
                }
            }
        } else {
            // No deep link data, go to dashboard
            startActivity(Intent(this, DashboardActivity::class.java))
        }
        
        // Finish this activity
        finish()
    }
} 