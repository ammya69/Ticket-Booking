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
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.platform.LocalContext
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Info
import androidx.hilt.navigation.compose.hiltViewModel
import com.example.ticketbooking.Domain.Models.Flight
import com.example.ticketbooking.ViewModel.MainViewModel
import dagger.hilt.android.AndroidEntryPoint
import androidx.compose.runtime.getValue


@AndroidEntryPoint
class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            MaterialTheme {
                Surface(
                    modifier = Modifier.fillMaxSize(),
                    color = MaterialTheme.colorScheme.background
                ) {
                    TicketBookingApp()
                }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun TicketBookingApp(viewModel: MainViewModel = hiltViewModel()) {
    // Only use searchResults for now
    val searchResultsState = viewModel.searchResults.collectAsState()
    val searchResults = searchResultsState.value

    var selectedTab by remember { mutableStateOf(0) }
    val context = LocalContext.current

    Column(
        modifier = Modifier.fillMaxSize()
    ) {
        // App Bar
        TopAppBar(
            title = { Text("TicketBooking Pro") },
            colors = TopAppBarDefaults.topAppBarColors(
                containerColor = MaterialTheme.colorScheme.primaryContainer
            ),
            actions = {
                IconButton(
                    onClick = {
                        val intent = android.content.Intent(
                            context,
                            com.example.ticketbooking.Activities.DataViewerActivity::class.java
                        )
                        context.startActivity(intent)
                    }
                ) {
                    // Fix: Use a different icon if DataUsage is not available
                    Icon(
                        imageVector = Icons.Default.Info, // Use Info or another available icon
                        contentDescription = "Data Usage"
                    )
                }
            }
        )
        // Tab Row
        TabRow(selectedTabIndex = selectedTab) {
            Tab(
                selected = selectedTab == 0,
                onClick = { selectedTab = 0 },
                text = { Text("Flights") }
            )
        }
        // Only show search results for now
        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(16.dp)
        ) {
            items(searchResults) { flight ->
                FlightCard(
                    flight = flight,
                    onBookClick = { /* Handle booking */ }
                )
            }
        }
    }
}

@Composable
fun FlightCard(
    flight: Flight,
    onBookClick: () -> Unit
) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 4.dp)
    ) {
        Column(
            modifier = Modifier.padding(16.dp)
        ) {
            Text(
                text = "${flight.origin?.city ?: "?"} → ${flight.destination?.city ?: "?"}",
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold
            )
            Text("Flight: ${flight.flightNumber ?: "?"}")
            Text("Airline: ${flight.airline?.name ?: "?"}")
            Text("Price: $${flight.price?.amount ?: "?"} ${flight.price?.currency ?: ""}")
            Text("Available Seats: ${flight.availableSeats ?: "?"}")
            Text("Duration: ${flight.duration ?: "?"} minutes")

            Spacer(modifier = Modifier.height(8.dp))

            Button(
                onClick = onBookClick,
                modifier = Modifier.fillMaxWidth()
            ) {
                Text("Book Flight")
            }
        }
    }
}