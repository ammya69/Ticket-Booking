package com.example.ticketbooking.Activities.SeatSelect

import android.content.Intent
import android.os.Bundle
import android.widget.Toast
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import com.example.ticketbooking.Activities.StatusTopBarColour
import com.example.ticketbooking.Activities.TicketDetail.TicketDetailActivity
import com.example.ticketbooking.Domain.FlightModel

class SeatSelectActivity : AppCompatActivity() {
    private lateinit var flight: FlightModel

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()

        flight = if (android.os.Build.VERSION.SDK_INT >= android.os.Build.VERSION_CODES.TIRAMISU) {
            intent.getSerializableExtra("flight", FlightModel::class.java) as FlightModel
        } else {
            @Suppress("DEPRECATION")
            intent.getSerializableExtra("flight") as FlightModel
        }

    setContent {
        StatusTopBarColour()
        SeatListScreen(
            flight = flight,
            onBackClick = {
                finish()
            }, onConfirm = {
                val intent = Intent(this, TicketDetailActivity::class.java).apply {
                    putExtra("flight",flight)
                }
                startActivity(intent,null)
            }
        )
    }

    }
}