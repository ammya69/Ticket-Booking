package com.example.ticketbooking.Utils

import android.content.Context
import android.util.Log
import com.example.ticketbooking.Data.Database.AppDatabase
import com.example.ticketbooking.Domain.Models.*
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.runBlocking
import kotlinx.coroutines.flow.first


object DatabaseAccessor {
    private const val TAG = "DatabaseAccessor"

    // View all users in the database
    fun viewAllUsers(context: Context) {
        CoroutineScope(Dispatchers.IO).launch {
            try {
                val database = AppDatabase.getDatabase(context)
                val users = database.userDao().getAllUsers().first()
                Log.d(TAG, "=== ALL USERS ===")
                Log.d(TAG, "Total Users: ${users.size}")
                users.forEach { user ->
                    Log.d(TAG, """
                        User ID: ${user.id}
                        Name: ${user.name}
                        Email: ${user.email}
                        Phone: ${user.phone}
                        Gender: ${user.gender}
                        Date of Birth: ${user.dateOfBirth}
                        Active: ${user.isActive}
                        Created: ${user.createdAt?.let { java.text.SimpleDateFormat("dd/MM/yyyy HH:mm").format(java.util.Date(it)) } ?: "N/A"}
                        Last Login: ${user.lastLoginAt?.let { java.text.SimpleDateFormat("dd/MM/yyyy HH:mm").format(java.util.Date(it)) } ?: "N/A"}
                        Address: ${user.address?.let { "${it.street}, ${it.city}, ${it.state}, ${it.country}" } ?: "Not specified"}
                        Preferences: ${user.preferences?.let { "Language: ${it.language}, Currency: ${it.currency}" } ?: "Not specified"}
                        ========================
                    """.trimIndent())
                }
            } catch (e: Exception) {
                Log.e(TAG, "Error viewing users: ${e.message}")
            }
        }
    }

    // View all flights in the database
    fun viewAllFlights(context: Context) {
        CoroutineScope(Dispatchers.IO).launch {
            try {
                val database = AppDatabase.getDatabase(context)
                val flights = database.flightDao().getAllFlights().first()
                Log.d(TAG, "=== ALL FLIGHTS ===")
                Log.d(TAG, "Total Flights: ${flights.size}")
                flights.forEach { flight ->
                    Log.d(TAG, """
                        Flight ID: ${flight.id}
                        Flight Number: ${flight.flightNumber}
                        Airline: ${flight.airline.name} (${flight.airline.code})
                        Route: ${flight.origin.city} (${flight.origin.code}) → ${flight.destination.city} (${flight.destination.code})
                        Price: $${flight.price.amount} ${flight.price.currency}
                        Available Seats: ${flight.availableSeats}/${flight.totalSeats}
                        Duration: ${flight.duration} minutes
                        Status: ${flight.status}
                        Aircraft: ${flight.aircraft.model} (${flight.aircraft.type})
                        Departure: ${flight.departureTime?.let { java.text.SimpleDateFormat("dd/MM/yyyy HH:mm").format(java.util.Date(it)) } ?: "N/A"}
                        Arrival: ${flight.arrivalTime?.let { java.text.SimpleDateFormat("dd/MM/yyyy HH:mm").format(java.util.Date(it)) } ?: "N/A"}
                        Amenities: ${flight.amenities.joinToString(", ")}
                        Baggage: Checked ${flight.baggageAllowance.checkedBaggage?.pieces ?: "?"}×${flight.baggageAllowance.checkedBaggage?.weight ?: "?"}kg, Carry-on ${flight.baggageAllowance.carryOnBaggage?.pieces ?: "?"}×${flight.baggageAllowance.carryOnBaggage?.weight ?: "?"}kg
                        ========================
                    """.trimIndent())
                }
            } catch (e: Exception) {
                Log.e(TAG, "Error viewing flights: ${e.message}")
            }
        }
    }

    // View all bookings in the database
    fun viewAllBookings(context: Context) {
        CoroutineScope(Dispatchers.IO).launch {
            try {
                val database = AppDatabase.getDatabase(context)
                val bookings = database.bookingDao().getAllBookings().first()
                Log.d(TAG, "=== ALL BOOKINGS ===")
                Log.d(TAG, "Total Bookings: ${bookings.size}")
                bookings.forEach { booking ->
                    Log.d(TAG, """
                        Booking ID: ${booking.id}
                        Reference: ${booking.bookingReference}
                        User ID: ${booking.userId}
                        Flight ID: ${booking.flightId}
                        Status: ${booking.status}
                        Payment Status: ${booking.paymentStatus}
                        Total Price: $${booking.totalPrice.amount} ${booking.totalPrice.currency}
                        Passengers: ${booking.passengers?.size ?: 0}
                        Seats: ${booking.seats?.size ?: 0}
                        Booking Date: ${booking.bookingDate?.let { java.text.SimpleDateFormat("dd/MM/yyyy HH:mm").format(java.util.Date(it)) } ?: "N/A"}
                        Travel Date: ${booking.travelDate?.let { java.text.SimpleDateFormat("dd/MM/yyyy HH:mm").format(java.util.Date(it)) } ?: "N/A"}
                        Special Requests: ${booking.specialRequests?.joinToString(", ") ?: ""}
                        Insurance: ${booking.insurance?.let { "${it.type} - $${it.amount} ${it.currency}" } ?: "None"}
                        ========================
                    """.trimIndent())
                }
            } catch (e: Exception) {
                Log.e(TAG, "Error viewing bookings: ${e.message}")
            }
        }
    }

    // Get database statistics
    fun getDatabaseStatistics(context: Context): Map<String, Int> {
        return kotlinx.coroutines.runBlocking {
            try {
                val database = AppDatabase.getDatabase(context)
                val users = database.userDao().getAllUsers().first()
                val flights = database.flightDao().getAllFlights().first()
                val bookings = database.bookingDao().getAllBookings().first()

                val stats = mapOf(
                    "users" to users.size,
                    "flights" to flights.size,
                    "bookings" to bookings.size
                )

                Log.d(TAG, "=== DATABASE STATISTICS ===")
                Log.d(TAG, "Users: ${stats["users"]}")
                Log.d(TAG, "Flights: ${stats["flights"]}")
                Log.d(TAG, "Bookings: ${stats["bookings"]}")

                stats
            } catch (e: Exception) {
                Log.e(TAG, "Error getting statistics: ${e.message}")
                emptyMap()
            }
        }
    }

    // Export database to JSON format
    fun exportDatabaseToJson(context: Context): String {
        return kotlinx.coroutines.runBlocking {
            try {
                val database = AppDatabase.getDatabase(context)
                val users = database.userDao().getAllUsers().first()
                val flights = database.flightDao().getAllFlights().first()
                val bookings = database.bookingDao().getAllBookings().first()

                val export = buildString {
                    appendLine("=== DATABASE EXPORT ===")
                    appendLine("Export Date: ${java.text.SimpleDateFormat("dd/MM/yyyy HH:mm:ss").format(java.util.Date())}")
                    appendLine("Users: ${users.size}")
                    appendLine("Flights: ${flights.size}")
                    appendLine("Bookings: ${bookings.size}")
                    appendLine("=====================")
                    appendLine()

                    // Export users
                    appendLine("USERS:")
                    users.forEach { user ->
                        appendLine("- ${user.name} (${user.email}) - ${user.id}")
                    }
                    appendLine()

                    // Export flights
                    appendLine("FLIGHTS:")
                    flights.forEach { flight ->
                        appendLine("- ${flight.flightNumber}: ${flight.origin.city} → ${flight.destination.city} - $${flight.price.amount}")
                    }
                    appendLine()

                    // Export bookings
                    appendLine("BOOKINGS:")
                    bookings.forEach { booking ->
                        appendLine("- ${booking.bookingReference}: ${booking.status} - $${booking.totalPrice.amount}")
                    }
                }

                Log.d(TAG, export)
                export
            } catch (e: Exception) {
                val error = "Error exporting database: ${e.message}"
                Log.e(TAG, error)
                error
            }
        }
    }

    // Clear all data (for testing)
    fun clearAllData(context: Context) {
        CoroutineScope(Dispatchers.IO).launch {
            try {
                val database = AppDatabase.getDatabase(context)
                database.clearAllTables()
                Log.d(TAG, "All database tables cleared successfully")
            } catch (e: Exception) {
                Log.e(TAG, "Error clearing database: ${e.message}")
            }
        }
    }
}