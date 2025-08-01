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
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.ticketbooking.Data.Database.AppDatabase
import com.example.ticketbooking.Domain.Models.Booking
import com.example.ticketbooking.Domain.Models.Flight
import com.example.ticketbooking.Domain.Models.User
import dagger.hilt.android.AndroidEntryPoint
import kotlinx.coroutines.flow.first

@AndroidEntryPoint
class DataViewerActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            MaterialTheme {
                Surface(
                    modifier = Modifier.fillMaxSize(),
                    color = MaterialTheme.colorScheme.background
                ) {
                    DataViewerScreen()
                }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun DataViewerScreen() {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val database = remember { AppDatabase.getDatabase(context) }

    var users by remember { mutableStateOf<List<User>>(emptyList()) }
    var flights by remember { mutableStateOf<List<Flight>>(emptyList()) }
    var bookings by remember { mutableStateOf<List<Booking>>(emptyList()) }
    var selectedTab by remember { mutableStateOf(0) }
    var isLoading by remember { mutableStateOf(true) }

    LaunchedEffect(Unit) {
        isLoading = true
        try {
            users = database.userDao().getAllUsers().first()
            flights = database.flightDao().getAllFlights().first()
            bookings = database.bookingDao().getAllBookings().first()
        } catch (e: Exception) {
            e.printStackTrace()
        }
        isLoading = false
    }

    Column(
        modifier = Modifier.fillMaxSize()
    ) {
        // App Bar
        TopAppBar(
            title = { Text("Database Data Viewer") },
            colors = TopAppBarDefaults.topAppBarColors(
                containerColor = MaterialTheme.colorScheme.primaryContainer
            )
        )

        // Tab Row
        TabRow(selectedTabIndex = selectedTab) {
            Tab(
                selected = selectedTab == 0,
                onClick = { selectedTab = 0 },
                text = { Text("Users (${users.size})") }
            )
            Tab(
                selected = selectedTab == 1,
                onClick = { selectedTab = 1 },
                text = { Text("Flights (${flights.size})") }
            )
            Tab(
                selected = selectedTab == 2,
                onClick = { selectedTab = 2 },
                text = { Text("Bookings (${bookings.size})") }
            )
        }

        // Content
        when (selectedTab) {
            0 -> {
                if (isLoading) {
                    CircularProgressIndicator(modifier = Modifier.align(Alignment.CenterHorizontally))
                } else {
                    UserList(users)
                }
            }
            1 -> {
                if (isLoading) {
                    CircularProgressIndicator(modifier = Modifier.align(Alignment.CenterHorizontally))
                } else {
                    FlightList(flights)
                }
            }
            2 -> {
                if (isLoading) {
                    CircularProgressIndicator(modifier = Modifier.align(Alignment.CenterHorizontally))
                } else {
                    BookingList(bookings)
                }
            }
        }
    }
}

@Composable
fun UserList(users: List<User>) {
    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(16.dp)
    ) {
        items(users) { user ->
            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(vertical = 4.dp)
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Text(text = user.name, fontWeight = FontWeight.Bold)
                    Text("Email: ${user.email}")
                    Text("Phone: ${user.phone}")
                }
            }
        }
    }
}

@Composable
fun FlightList(flights: List<Flight>) {
    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(16.dp)
    ) {
        items(flights) { flight ->
            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(vertical = 4.dp)
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Text(text = "${flight.origin.city} → ${flight.destination.city}", fontWeight = FontWeight.Bold)
                    Text("Flight: ${flight.flightNumber}")
                    Text("Airline: ${flight.airline.name}")
                    Text("Price: ${flight.price.amount} ${flight.price.currency}")
                    Text("Available Seats: ${flight.availableSeats}")
                }
            }
        }
    }
}

@Composable
fun BookingList(bookings: List<Booking>) {
    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(16.dp)
    ) {
        items(bookings) { booking ->
            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(vertical = 4.dp)
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Text(text = "Booking: ${booking.bookingReference}", fontWeight = FontWeight.Bold)
                    Text("Status: ${booking.status}")
                    Text("Payment: ${booking.paymentStatus}")
                    Text("Total: ${booking.totalPrice.amount} ${booking.totalPrice.currency}")
                    Text("Passengers: ${booking.passengers?.size ?: 0}")
                }
            }
        }
    }
}