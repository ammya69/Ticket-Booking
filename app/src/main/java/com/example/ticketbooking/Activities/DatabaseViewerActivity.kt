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
import com.example.ticketbooking.Data.Database.AppDatabase
import com.example.ticketbooking.Domain.Models.Booking
import com.example.ticketbooking.Domain.Models.Flight
import com.example.ticketbooking.Domain.Models.User
import com.example.ticketbooking.Utils.DatabaseAccessor
import com.example.ticketbooking.Utils.DatabaseHelper
import dagger.hilt.android.AndroidEntryPoint
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

@AndroidEntryPoint
class DatabaseViewerActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        setContent {
            MaterialTheme {
                Surface(
                    modifier = Modifier.fillMaxSize(),
                    color = MaterialTheme.colorScheme.background
                ) {
                    DatabaseViewerScreen()
                }
            }
        }
    }
}

@Composable
fun DatabaseViewerScreen() {
    val context = LocalContext.current
    val databaseHelper = remember { DatabaseHelper(context) }
    val scope = rememberCoroutineScope()

    var users by remember { mutableStateOf<List<User>>(emptyList()) }
    var flights by remember { mutableStateOf<List<Flight>>(emptyList()) }
    var bookings by remember { mutableStateOf<List<Booking>>(emptyList()) }
    var selectedTab by remember { mutableStateOf(0) }
    var showStats by remember { mutableStateOf(false) }
    var stats by remember { mutableStateOf<Map<String, Int>>(emptyMap()) }

    val database = remember { AppDatabase.getDatabase(context) }

    LaunchedEffect(Unit) {
        loadData(database) { u, f, b ->
            users = u
            flights = f
            bookings = b
        }
    }

    Column(modifier = Modifier.fillMaxSize()) {
        // Tabs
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
            Tab(
                selected = selectedTab == 3,
                onClick = { selectedTab = 3 },
                text = { Text("Statistics") }
            )
        }

        // Action Buttons
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            horizontalArrangement = Arrangement.SpaceEvenly
        ) {
            Button(
                onClick = {
                    scope.launch { databaseHelper.viewAllUsers() }
                }
            ) { Text("View Users in Logs") }

            Button(
                onClick = {
                    scope.launch { databaseHelper.viewAllFlights() }
                }
            ) { Text("View Flights in Logs") }

            Button(
                onClick = {
                    scope.launch { databaseHelper.viewAllBookings() }
                }
            ) { Text("View Bookings in Logs") }

            Button(
                onClick = {
                    showStats = true
                    scope.launch {
                        // Fix: Use DatabaseAccessor.getDatabaseStatistics(context)
                        stats = withContext(Dispatchers.IO) {
                            DatabaseAccessor.getDatabaseStatistics(context)
                        }
                    }
                }
            ) { Text("Show Statistics") }
        }

        // Display tab content
        when (selectedTab) {
            0 -> UsersTab(users = users)
            1 -> FlightsTab(flights = flights)
            2 -> BookingsTab(bookings = bookings)
            3 -> StatisticsTab(stats)
        }
    }
}




@Composable
fun UsersTab(users: List<User>) {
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
                    Text(
                        text = user.name,
                        style = MaterialTheme.typography.titleMedium
                    )
                    Text("Email: ${user.email}")
                    Text("Phone: ${user.phone}")
                    Text(
                        "Created: " + (
                            user.createdAt?.let { java.text.SimpleDateFormat("dd/MM/yyyy HH:mm").format(java.util.Date(it)) }
                            ?: "N/A"
                        )
                    )
                    Text("Active: ${user.isActive}")
                }
            }
        }
    }
}

@Composable
fun FlightsTab(flights: List<Flight>) {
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
                    Text(
                        text = "${flight.origin.city} → ${flight.destination.city}",
                        style = MaterialTheme.typography.titleMedium
                    )
                    Text("Flight: ${flight.flightNumber}")
                    Text("Airline: ${flight.airline.name}")
                    Text("Price: ${flight.price.amount} ${flight.price.currency}")
                    Text("Available Seats: ${flight.availableSeats}")
                    Text("Status: ${flight.status}")
                }
            }
        }
    }
}

@Composable
fun BookingsTab(bookings: List<Booking>) {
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
                    Text(
                        text = "Booking: ${booking.bookingReference}",
                        style = MaterialTheme.typography.titleMedium
                    )
                    Text("Status: ${booking.status}")
                    Text("Payment: ${booking.paymentStatus}")
                    Text("Total: ${booking.totalPrice.amount} ${booking.totalPrice.currency}")
                    Text("Passengers: ${booking.passengers?.size ?: 0}")
                    Text(
                        "Travel Date: " + (
                            booking.travelDate?.let { java.text.SimpleDateFormat("dd/MM/yyyy HH:mm").format(java.util.Date(it)) }
                            ?: "N/A"
                        )
                    )
                }
            }
        }
    }
}

@Composable
fun StatisticsTab(stats: Map<String, Int>) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(32.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Text("Database Statistics", style = MaterialTheme.typography.headlineMedium)
        Spacer(modifier = Modifier.height(24.dp))
        Text("Users: ${stats["users"] ?: 0}", style = MaterialTheme.typography.titleMedium)
        Text("Flights: ${stats["flights"] ?: 0}", style = MaterialTheme.typography.titleMedium)
        Text("Bookings: ${stats["bookings"] ?: 0}", style = MaterialTheme.typography.titleMedium)
    }
}

suspend fun loadData(
    database: AppDatabase,
    onDataLoaded: (List<User>, List<Flight>, List<Booking>) -> Unit
) {
    try {
        val usersList = database.userDao().getAllUsers().first()
        val flightsList = database.flightDao().getAllFlights().first()
        val bookingsList = database.bookingDao().getAllBookings().first()

        onDataLoaded(usersList, flightsList, bookingsList)
    } catch (e: Exception) {
        e.printStackTrace()
    }
}
