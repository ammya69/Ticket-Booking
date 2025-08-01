package com.example.ticketbooking.Data.Database

import androidx.room.*
import com.example.ticketbooking.Domain.Models.Flight
import kotlinx.coroutines.flow.Flow

@Dao
interface FlightDao {
    
    @Query("SELECT * FROM flights")
    fun getAllFlights(): Flow<List<Flight>>
    
    @Query("SELECT * FROM flights WHERE id = :flightId")
    suspend fun getFlightById(flightId: String): Flight?
    
    @Query("SELECT * FROM flights WHERE departureTime >= :startTime AND departureTime <= :endTime")
    suspend fun getFlightsByDateRange(startTime: Long, endTime: Long): List<Flight>
    
    @Query("SELECT * FROM flights WHERE availableSeats > 0")
    fun getAvailableFlights(): Flow<List<Flight>>
    
    @Query("SELECT * FROM flights WHERE status = :status")
    suspend fun getFlightsByStatus(status: String): List<Flight>
    
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertFlight(flight: Flight)
    
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertFlights(flights: List<Flight>)
    
    @Update
    suspend fun updateFlight(flight: Flight)
    
    @Delete
    suspend fun deleteFlight(flight: Flight)
    
    @Query("DELETE FROM flights WHERE id = :flightId")
    suspend fun deleteFlightById(flightId: String)
    
    @Query("UPDATE flights SET availableSeats = :seats WHERE id = :flightId")
    suspend fun updateAvailableSeats(flightId: String, seats: Int)
    
    @Query("UPDATE flights SET status = :status WHERE id = :flightId")
    suspend fun updateFlightStatus(flightId: String, status: String)
} 