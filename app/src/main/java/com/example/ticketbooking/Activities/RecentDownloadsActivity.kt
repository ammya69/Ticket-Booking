package com.example.ticketbooking.Activities

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import com.example.ticketbooking.Utils.TicketData
import com.example.ticketbooking.Utils.UserPreferences
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.Query


class RecentDownloadsActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            Surface(color = MaterialTheme.colorScheme.background) {
                RecentDownloadsScreen()
            }
        }
    }
}

@Composable
fun RecentDownloadsScreen() {
    var tickets by remember { mutableStateOf<List<TicketData>>(emptyList()) }
    var loading by remember { mutableStateOf(true) }

    // Get current userId from preferences
    val context = LocalContext.current
    val userPreferences = remember { UserPreferences(context) }
    val userEmail = userPreferences.getUserEmail()
    var userId by remember { mutableStateOf<String?>(null) }

    // Fetch userId from Firestore if needed
    LaunchedEffect(userEmail) {
        if (userEmail.isNotEmpty()) {
            FirebaseFirestore.getInstance()
                .collection("users")
                .whereEqualTo("email", userEmail)
                .limit(1)
                .get()
                .addOnSuccessListener { result ->
                    // Try both "userId" and "id" fields for compatibility
                    userId = result.documents.firstOrNull()?.getString("userId")
                        ?: result.documents.firstOrNull()?.getString("id")
                }
        }
    }

    // Fetch tickets for this user only
    LaunchedEffect(userId) {
        if (!userId.isNullOrEmpty()) {
            loading = true
            FirebaseFirestore.getInstance()
                .collection("tickets")
                .whereEqualTo("userId", userId)
                .orderBy("downloadDate", Query.Direction.DESCENDING)
                .limit(10)
                .get()
                .addOnSuccessListener { result ->
                    tickets = result.documents.mapNotNull { doc -> doc.toObject(TicketData::class.java) }
                    loading = false
                }
                .addOnFailureListener { _ ->
                    loading = false
                }
        }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Text("Recent Downloads", style = MaterialTheme.typography.headlineMedium, modifier = Modifier.padding(bottom = 16.dp))
        if (loading) {
            CircularProgressIndicator()
        } else if (tickets.isEmpty()) {
            Text("No recent downloads.")
        } else {
            LazyColumn(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                items(tickets) { ticket ->
                    Card(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 4.dp),
                        shape = MaterialTheme.shapes.medium,
                        elevation = CardDefaults.cardElevation(defaultElevation = 6.dp)
                    ) {
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(20.dp)
                        ) {
                            Text("Flight: ${ticket.flightDetails["airline"] ?: ""}", style = MaterialTheme.typography.titleMedium)
                            Text("From: ${ticket.flightDetails["from"] ?: ""}  To: ${ticket.flightDetails["to"] ?: ""}")
                            Text("Date: ${ticket.flightDetails["date"] ?: ""}")
                            Text("Seat: ${ticket.seatNumber}")
                            Text("Ticket ID: ${ticket.ticketId}")
                        }
                    }
                }
            }
        }
    }
}