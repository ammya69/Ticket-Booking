package com.example.ticketbooking.Activities.SeatSelect

import android.app.Activity
import android.content.Context
import android.content.Intent
import android.os.Bundle
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import com.example.ticketbooking.Activities.StatusTopBarColour
import com.example.ticketbooking.Activities.TicketDetail.TicketDetailActivity
import com.example.ticketbooking.Domain.Models.Flight
import java.io.Serializable
import com.example.ticketbooking.Activities.DashBoard.DashboardActivity

class SeatSelectActivity : AppCompatActivity() {
    private lateinit var flight: Flight

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()

        @Suppress("DEPRECATION")
        flight = if (android.os.Build.VERSION.SDK_INT >= android.os.Build.VERSION_CODES.TIRAMISU) {
            intent.getSerializableExtra("flight", Serializable::class.java) as? Flight ?: error("Flight missing")
        } else {
            intent.getSerializableExtra("flight") as? Flight ?: error("Flight missing")
        }

        setContent {
            StatusTopBarColour()
            SeatListScreen(
                flight = flight,
                onBackClick = {
                    finish()
                },
                onConfirm = { selectedFlight ->
                    // Step 3: After seat selection, go to main screen (DashboardActivity)
                    val intent = Intent(this, DashboardActivity::class.java)
                    intent.flags = Intent.FLAG_ACTIVITY_CLEAR_TOP or Intent.FLAG_ACTIVITY_NEW_TASK
                    startActivity(intent)
                    finish()
                }
            )
        }
    }

    // After seat selection and booking is confirmed:
    fun onBookingConfirmed(context: Context, flight: Flight) {
        // Save booking to history (implement as needed)
        // ...

        // Return to DashboardActivity (first page)
        val intent = Intent(context, com.example.ticketbooking.Activities.DashBoard.DashboardActivity::class.java)
        intent.flags = Intent.FLAG_ACTIVITY_CLEAR_TOP or Intent.FLAG_ACTIVITY_NEW_TASK
        context.startActivity(intent)
        // Optionally, finish current activity if needed
        if (context is Activity) context.finish()
    }
}