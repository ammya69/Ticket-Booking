package com.example.ticketbooking.Utils

import android.content.Context
import android.util.Log
import com.example.ticketbooking.Data.Database.AppDatabase
import com.example.ticketbooking.Domain.Models.Booking
import com.example.ticketbooking.Domain.Models.Flight
import com.example.ticketbooking.Domain.Models.User
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

class DatabaseHelper(private val context: Context) {
    
    private val database = AppDatabase.getDatabase(context)
    
    // View all users
    fun viewAllUsers() {
        CoroutineScope(Dispatchers.IO).launch {
            try {
                val users = database.userDao().getAllUsers()
                users.collect { userList ->
                    Log.d("DatabaseHelper", "=== ALL USERS ===")
                    userList.forEach { user ->
                        Log.d("DatabaseHelper", """
                            User ID: ${user.id}
                            Name: ${user.name}
                            Email: ${user.email}
                            Phone: ${user.phone}
                            Created: ${user.createdAt}
                            Active: ${user.isActive}
                            ------------------------
                        """.trimIndent())
                    }
                }
            } catch (e: Exception) {
                Log.e("DatabaseHelper", "Error viewing users: ${e.message}")
            }
        }
    }
    
    // View user by ID
    suspend fun viewUserById(userId: String) {
        try {
            val user = database.userDao().getUserById(userId)
            if (user != null) {
                Log.d("DatabaseHelper", """
                    === USER DETAILS ===
                    ID: ${user.id}
                    Name: ${user.name}
                    Email: ${user.email}
                    Phone: ${user.phone}
                    Profile Image: ${user.profileImage}
                    Date of Birth: ${user.dateOfBirth}
                    Gender: ${user.gender}
                    Address: ${user.address}
                    Preferences: ${user.preferences}
                    Created: ${user.createdAt}
                    Updated: ${user.updatedAt}
                    Last Login: ${user.lastLoginAt}
                    Active: ${user.isActive}
                    ===================
                """.trimIndent())
            } else {
                Log.d("DatabaseHelper", "User not found with ID: $userId")
            }
        } catch (e: Exception) {
            Log.e("DatabaseHelper", "Error viewing user: ${e.message}")
        }
    }
    
    // View all flights
    fun viewAllFlights() {
        CoroutineScope(Dispatchers.IO).launch {
            try {
                val flights = database.flightDao().getAllFlights()
                flights.collect { flightList ->
                    Log.d("DatabaseHelper", "=== ALL FLIGHTS ===")
                    flightList.forEach { flight ->
                        Log.d("DatabaseHelper", """
                            Flight ID: ${flight.id}
                            Number: ${flight.flightNumber}
                            Airline: ${flight.airline.name}
                            Origin: ${flight.origin.city} (${flight.origin.code})
                            Destination: ${flight.destination.city} (${flight.destination.code})
                            Departure: ${flight.departureTime}
                            Arrival: ${flight.arrivalTime}
                            Duration: ${flight.duration} minutes
                            Price: ${flight.price.amount} ${flight.price.currency}
                            Available Seats: ${flight.availableSeats}
                            Status: ${flight.status}
                            ------------------------
                        """.trimIndent())
                    }
                }
            } catch (e: Exception) {
                Log.e("DatabaseHelper", "Error viewing flights: ${e.message}")
            }
        }
    }
    
    // View all bookings
    fun viewAllBookings() {
        CoroutineScope(Dispatchers.IO).launch {
            try {
                val bookings = database.bookingDao().getAllBookings()
                bookings.collect { bookingList ->
                    Log.d("DatabaseHelper", "=== ALL BOOKINGS ===")
                    bookingList.forEach { booking ->
                        Log.d("DatabaseHelper", """
                            Booking ID: ${booking.id}
                            User ID: ${booking.userId}
                            Flight ID: ${booking.flightId}
                            Reference: ${booking.bookingReference}
                            Status: ${booking.status}
                            Payment Status: ${booking.paymentStatus}
                            Total Price: ${booking.totalPrice.amount} ${booking.totalPrice.currency}
                            Travel Date: ${booking.travelDate}
                            Booking Date: ${booking.bookingDate}
                            Passengers: ${booking.passengers.size}
                            Seats: ${booking.seats.size}
                            ------------------------
                        """.trimIndent())
                    }
                }
            } catch (e: Exception) {
                Log.e("DatabaseHelper", "Error viewing bookings: ${e.message}")
            }
        }
    }
    
    // Export database to JSON (for debugging)
    suspend fun exportDatabaseToJson(): String {
        return withContext(Dispatchers.IO) {
            try {
                val users = database.userDao().getAllUsers().first()
                val flights = database.flightDao().getAllFlights().first()
                val bookings = database.bookingDao().getAllBookings().first()
                
                val exportData = mapOf(
                    "users" to users,
                    "flights" to flights,
                    "bookings" to bookings,
                    "exported_at" to System.currentTimeMillis()
                )
                
                // Convert to JSON (you can use Gson or other JSON library)
                // For now, just return a string representation
                buildString {
                    appendLine("=== DATABASE EXPORT ===")
                    appendLine("Users: ${users.size}")
                    appendLine("Flights: ${flights.size}")
                    appendLine("Bookings: ${bookings.size}")
                    appendLine("=====================")
                }
            } catch (e: Exception) {
                "Error exporting database: ${e.message}"
            }
        }
    }
    
    // Clear all data (for testing)
    suspend fun clearAllData() {
        withContext(Dispatchers.IO) {
            try {
                database.clearAllTables()
                Log.d("DatabaseHelper", "All database tables cleared")
            } catch (e: Exception) {
                Log.e("DatabaseHelper", "Error clearing database: ${e.message}")
            }
        }
    }
} 