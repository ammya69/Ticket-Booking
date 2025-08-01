package com.example.ticketbooking.Utils

import android.content.Context
import android.util.Log
import com.example.ticketbooking.Data.Database.AppDatabase
import com.example.ticketbooking.Domain.Models.Flight
import com.example.ticketbooking.Domain.Models.Airline
import com.example.ticketbooking.Domain.Models.Airport
import com.example.ticketbooking.Domain.Models.Price
import com.example.ticketbooking.Domain.Models.Aircraft
import com.example.ticketbooking.Domain.Models.FlightStatus
import com.example.ticketbooking.Domain.Models.BaggageAllowance
import com.example.ticketbooking.Domain.Models.BaggageInfo
import com.example.ticketbooking.Domain.Models.CancellationPolicy
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.flow.first
import kotlin.random.Random
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class DataManager @Inject constructor(
    private val context: Context
) {
    private val database = AppDatabase.getDatabase(context)

    // Initialize database with production data
    fun initializeDatabase() {
        CoroutineScope(Dispatchers.IO).launch {
            try {
                val existingFlights = database.flightDao().getAllFlights().first()
                if (existingFlights.isEmpty()) {
                    Log.d("DataManager", "Initializing database with production data...")
                    insertProductionData()
                } else {
                    Log.d("DataManager", "Database already contains data, skipping initialization")
                }
            } catch (e: Exception) {
                Log.e("DataManager", "Error initializing database: ${e.message}")
            }
        }
    }

    private suspend fun insertProductionData() {
        try {
            // Insert airlines
            val airlines = createAirlines()
            
            // Insert airports
            val airports = createAirports()
            
            // Insert flights
            val flights = createFlights(airlines, airports)
            database.flightDao().insertFlights(flights)
            
            Log.d("DataManager", "Database initialized with ${flights.size} flights")
            
        } catch (e: Exception) {
            Log.e("DataManager", "Error inserting production data: ${e.message}")
        }
    }
    
    private fun createAirlines(): List<Airline> {
        return listOf(
            Airline("AA", "American Airlines", "https://example.com/aa-logo.png"),
            Airline("DL", "Delta Air Lines", "https://example.com/dl-logo.png"),
            Airline("UA", "United Airlines", "https://example.com/ua-logo.png"),
            Airline("SW", "Southwest Airlines", "https://example.com/sw-logo.png"),
            Airline("BA", "British Airways", "https://example.com/ba-logo.png"),
            Airline("LH", "Lufthansa", "https://example.com/lh-logo.png"),
            Airline("AF", "Air France", "https://example.com/af-logo.png"),
            Airline("EK", "Emirates", "https://example.com/ek-logo.png")
        )
    }
    
    private fun createAirports(): List<Airport> {
        return listOf(
            Airport("JFK", "John F. Kennedy International Airport", "New York", "USA"),
            Airport("LAX", "Los Angeles International Airport", "Los Angeles", "USA"),
            Airport("ORD", "O'Hare International Airport", "Chicago", "USA"),
            Airport("ATL", "Hartsfield-Jackson Atlanta International Airport", "Atlanta", "USA"),
            Airport("LHR", "London Heathrow Airport", "London", "UK"),
            Airport("CDG", "Charles de Gaulle Airport", "Paris", "France"),
            Airport("FRA", "Frankfurt Airport", "Frankfurt", "Germany"),
            Airport("DXB", "Dubai International Airport", "Dubai", "UAE"),
            Airport("NRT", "Narita International Airport", "Tokyo", "Japan"),
            Airport("SYD", "Sydney Airport", "Sydney", "Australia")
        )
    }
    
    private fun createFlights(airlines: List<Airline>, airports: List<Airport>): List<Flight> {
        val flights = mutableListOf<Flight>()
        val currentTime = System.currentTimeMillis()

        // Create domestic flights
        for (i in 0 until 20) {
            val origin = airports.random()
            val destination = airports.filter { it.code != origin.code }.random()
            val airline = airlines.random()

            val flight = Flight(
                id = "flight_${System.currentTimeMillis()}_$i",
                flightNumber = "${airline.code}${(1000..9999).random()}",
                airline = airline,
                origin = origin,
                destination = destination,
                departureTime = currentTime + (i * 3600000L), // 1 hour intervals
                arrivalTime = currentTime + (i * 3600000L) + 7200000L, // 2 hours later
                duration = 120, // 2 hours
                price = Price(
                    amount = Random.nextDouble(150.0, 800.0),
                    currency = "USD",
                    baseFare = Random.nextDouble(100.0, 600.0),
                    taxes = Random.nextDouble(20.0, 100.0),
                    fees = Random.nextDouble(30.0, 150.0)
                ),
                availableSeats = (10..200).random(),
                totalSeats = 200,
                aircraft = Aircraft("Boeing 737", "737-800", 200),
                status = FlightStatus.SCHEDULED,
                amenities = listOf("WiFi", "Entertainment", "Food Service"),
                stops = emptyList(),
                baggageAllowance = BaggageAllowance(
                    checkedBaggage = BaggageInfo(1, 23.0, "158cm"),
                    carryOnBaggage = BaggageInfo(1, 7.0, "115cm")
                ),
                cancellationPolicy = CancellationPolicy(
                    isRefundable = true,
                    refundPercentage = 80.0,
                    cancellationFee = 50.0,
                    freeCancellationHours = 24
                )
            )

            flights.add(flight)
        }

        // Create international flights
        for (i in 0 until 10) {
            val origin = airports.filter { it.country == "USA" }.random()
            val destination = airports.filter { it.country != "USA" }.random()
            val airline = airlines.random()

            val flight = Flight(
                id = "flight_int_${System.currentTimeMillis()}_$i",
                flightNumber = "${airline.code}${(1000..9999).random()}",
                airline = airline,
                origin = origin,
                destination = destination,
                departureTime = currentTime + ((i + 20) * 7200000L), // 2 hour intervals
                arrivalTime = currentTime + ((i + 20) * 7200000L) + 25200000L, // 7 hours later
                duration = 420, // 7 hours
                price = Price(
                    amount = Random.nextDouble(800.0, 2500.0),
                    currency = "USD",
                    baseFare = Random.nextDouble(600.0, 2000.0),
                    taxes = Random.nextDouble(100.0, 300.0),
                    fees = Random.nextDouble(100.0, 200.0)
                ),
                availableSeats = (20..300).random(),
                totalSeats = 300,
                aircraft = Aircraft("Boeing 777", "777-300ER", 300),
                status = FlightStatus.SCHEDULED,
                amenities = listOf("WiFi", "Entertainment", "Food Service", "Premium Seating"),
                stops = emptyList(),
                baggageAllowance = BaggageAllowance(
                    checkedBaggage = BaggageInfo(2, 32.0, "158cm"),
                    carryOnBaggage = BaggageInfo(1, 10.0, "115cm")
                ),
                cancellationPolicy = CancellationPolicy(
                    isRefundable = true,
                    refundPercentage = 90.0,
                    cancellationFee = 100.0,
                    freeCancellationHours = 48
                )
            )

            flights.add(flight)
        }

        return flights
    }
    
    // Clear all data (for testing)
    suspend fun clearAllData() {
        try {
            database.clearAllTables()
            Log.d("DataManager", "All database tables cleared")
        } catch (e: Exception) {
            Log.e("DataManager", "Error clearing database: ${e.message}")
        }
    }
    
    // Get database statistics
    suspend fun getDatabaseStatistics(): Map<String, Int> {
        return try {
            val users = database.userDao().getAllUsers().first()
            val flights = database.flightDao().getAllFlights().first()
            val bookings = database.bookingDao().getAllBookings().first()
            
            mapOf(
                "users" to users.size,
                "flights" to flights.size,
                "bookings" to bookings.size
            )
        } catch (e: Exception) {
            Log.e("DataManager", "Error getting statistics: ${e.message}")
            emptyMap()
        }
    }
    
    // Export database for backup
    suspend fun exportDatabase(): String {
        return try {
            val users = database.userDao().getAllUsers().first()
            val flights = database.flightDao().getAllFlights().first()
            val bookings = database.bookingDao().getAllBookings().first()
            
            buildString {
                appendLine("=== DATABASE EXPORT ===")
                appendLine("Export Date: ${System.currentTimeMillis()}")
                appendLine("Users: ${users.size}")
                appendLine("Flights: ${flights.size}")
                appendLine("Bookings: ${bookings.size}")
                appendLine("=====================")
            }
        } catch (e: Exception) {
            "Error exporting database: ${e.message}"
        }
    }

    // Add this helper to get all unique cities from airports in the database
    suspend fun getAllCities(): List<String> {
        return try {
            val airports = database.flightDao().getAllFlights().first().flatMap { listOf(it.origin, it.destination) }
            airports.map { it.city }.distinct().sorted()
        } catch (e: Exception) {
            Log.e("DataManager", "Error getting cities: ${e.message}")
            emptyList()
        }
    }
}