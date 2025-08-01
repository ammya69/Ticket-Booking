package com.example.ticketbooking.Activities.TicketDetail

import android.os.Bundle
import android.widget.Toast
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import com.example.ticketbooking.Activities.StatusTopBarColour
import com.example.ticketbooking.Activities.DashBoard.DashboardActivity
import com.example.ticketbooking.Activities.SeatSelect.SeatSelectActivity
import java.io.Serializable
import com.example.ticketbooking.Domain.FlightModel
import com.example.ticketbooking.Utils.GoogleSignInHelper
import com.example.ticketbooking.Utils.SmsHelper
import com.example.ticketbooking.Utils.UserPreferences
import com.example.ticketbooking.Utils.FirebaseHelper
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import android.util.Log
import com.example.ticketbooking.Utils.TicketData
import java.util.Date
import android.content.Intent
import android.net.Uri
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Button
import androidx.compose.material3.Text
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp


class TicketDetailActivity : AppCompatActivity() {
    
    private lateinit var smsHelper: SmsHelper
    private lateinit var googleSignInHelper: GoogleSignInHelper
    private lateinit var userPreferences: UserPreferences
    private lateinit var firebaseHelper: FirebaseHelper
    
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        
        smsHelper = SmsHelper(this)
        googleSignInHelper = GoogleSignInHelper(this)
        userPreferences = UserPreferences(this)
        firebaseHelper = FirebaseHelper()
        
        val flight = if (android.os.Build.VERSION.SDK_INT >= android.os.Build.VERSION_CODES.TIRAMISU) {
            intent.getSerializableExtra("flight", FlightModel::class.java)
        } else {
            @Suppress("DEPRECATION")
            intent.getSerializableExtra("flight")
        }
        if (flight !is FlightModel) {
            Toast.makeText(this, "Flight data not found", Toast.LENGTH_LONG).show()
            finish()
            return
        }

        setContent {
            StatusTopBarColour()
            TicketDetailScreen(
                flight = flight,
                onBackClick = { finish() },
                onDownloadTicketClick = {
                    downloadTicketAndSendSms(flight)
                }
            )
            // Add a "Book" button or similar in your UI:
            Button(
                onClick = {
                    // After booking, go to DashboardActivity (main page)
                    val intent = Intent(this, DashboardActivity::class.java)
                    intent.flags = Intent.FLAG_ACTIVITY_CLEAR_TOP or Intent.FLAG_ACTIVITY_NEW_TASK
                    startActivity(intent)
                    finish()
                },
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(top = 16.dp)
            ) {
                Text("Book Ticket")
            }
            // Button to confirm and select seats (navigate to SeatSelectActivity)
            Button(
                onClick = {
                    val intent = Intent(this, SeatSelectActivity::class.java)
                    intent.putExtra("flight", flight as Serializable)
                    startActivity(intent)
                    finish()
                },
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(top = 16.dp)
            ) {
                Text("Confirm & Select Seats")
            }
        }
    }
    
    private fun sendWhatsAppMessage(phoneNumber: String, message: String) {
        try {
            val intent = Intent(Intent.ACTION_VIEW)
            val formattedNumber = phoneNumber.replace("+", "").replace(" ", "")
            intent.data = Uri.parse("https://wa.me/$formattedNumber?text=" + Uri.encode(message))
            intent.setPackage("com.whatsapp")
            startActivity(intent)
        } catch (e: Exception) {
            Toast.makeText(this, "WhatsApp not installed or error sending message", Toast.LENGTH_SHORT).show()
        }
    }
    
    private fun downloadTicketAndSendSms(flight: FlightModel) {
        // First, request SMS permission if not granted
        smsHelper.requestSmsPermission(this)
        
        // Get user's phone number from preferences
        val userPhoneNumber = getUserPhoneNumber()
        
        if (userPhoneNumber.isNotEmpty()) {
            val ticketDetails = createTicketDetails(flight)
            
            // Save ticket data to Firebase
            saveTicketToFirebase(flight, userPhoneNumber)
            
            smsHelper.sendTicketDownloadSms(
                phoneNumber = userPhoneNumber,
                ticketDetails = ticketDetails,
                onSuccess = {
                    Toast.makeText(this, "Ticket downloaded and SMS sent successfully!", Toast.LENGTH_LONG).show()
                    // Also send the message to WhatsApp
                    sendWhatsAppMessage(userPhoneNumber, ticketDetails)
                },
                onError = { error ->
                    Toast.makeText(this, "SMS failed: $error", Toast.LENGTH_LONG).show()
                }
            )
        } else {
            Toast.makeText(this, "Please sign in with a phone number to download ticket", Toast.LENGTH_LONG).show()
        }
    }
    
    private fun saveTicketToFirebase(flight: FlightModel, userPhoneNumber: String) {
        CoroutineScope(Dispatchers.IO).launch {
            try {
                // Get user data from Firebase
                val userData = firebaseHelper.getUserDataByEmail(userPreferences.getUserEmail())
                val userId = userData.getOrNull()?.userId ?: return@launch
                
                // Create flight details map
                val flightDetails = mapOf(
                    "airline" to flight.airlineName,
                    "from" to flight.from,
                    "to" to flight.to,
                    "date" to flight.date,
                    "time" to flight.time,
                    "seat" to flight.classSeat
                )
                
                // Create ticket data
                val ticketData = TicketData(
                    userId = userId,
                    flightDetails = flightDetails,
                    bookingDate = Date(),
                    downloadDate = Date().time,
                    status = "downloaded",
                    price = flight.price,
                    seatNumber = flight.classSeat,
                    passengerCount = 1
                )
                
                // Save to Firebase
                val result = firebaseHelper.saveTicketData(ticketData)
                result.fold(
                    onSuccess = { ticketId ->
                        withContext(Dispatchers.Main) {
                            Log.d("TicketDetailActivity", "Ticket saved to Firebase: $ticketId")
                        }
                    },
                    onFailure = { exception ->
                        withContext(Dispatchers.Main) {
                            Log.e("TicketDetailActivity", "Failed to save ticket: ${exception.message}")
                        }
                    }
                )
            } catch (e: Exception) {
                withContext(Dispatchers.Main) {
                    Log.e("TicketDetailActivity", "Error saving ticket: ${e.message}")
                }
            }
        }
    }
    
    private fun getUserPhoneNumber(): String {
        // Get phone number from UserPreferences
        return userPreferences.getUserPhone()
    }
    
    private fun createTicketDetails(flight: FlightModel): String {
        return """
Your ticket has been successfully downloaded!

            Flight: ${flight.airlineName}
            From: ${flight.from}
            To: ${flight.to}
            Date: ${flight.date}
            Time: ${flight.time}
            Price: $${flight.price}
            Seat: ${flight.classSeat}
            Ticket ID: ${System.currentTimeMillis()}

Thank you for using our Ticket Booking App!

Safe travels! ✈
        """.trimIndent()
    }
}