package com.example.ticketbooking.Repository

import com.example.ticketbooking.Data.Database.FlightDao
import com.example.ticketbooking.Domain.Models.Flight
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.first
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class FlightRepository @Inject constructor(
    private val flightDao: FlightDao
) {
    
    // Get all flights
    fun getAllFlights(): Flow<List<Flight>> {
        return flightDao.getAllFlights()
    }
    
    // Get flight by ID
    suspend fun getFlightById(flightId: String): Flight? {
        return flightDao.getFlightById(flightId)
    }
    
    // Get flights by date range
    suspend fun getFlightsByDateRange(startTime: Long, endTime: Long): List<Flight> {
        return flightDao.getFlightsByDateRange(startTime, endTime)
    }
    
    // Get available flights
    fun getAvailableFlights(): Flow<List<Flight>> {
        return flightDao.getAvailableFlights()
    }
    
    // Get flights by status
    suspend fun getFlightsByStatus(status: String): List<Flight> {
        return flightDao.getFlightsByStatus(status)
    }
    
    // Insert flight
    suspend fun insertFlight(flight: Flight) {
        flightDao.insertFlight(flight)
    }
    
    // Insert multiple flights
    suspend fun insertFlights(flights: List<Flight>) {
        flightDao.insertFlights(flights)
    }
    
    // Update flight
    suspend fun updateFlight(flight: Flight) {
        flightDao.updateFlight(flight)
    }
    
    // Delete flight
    suspend fun deleteFlight(flight: Flight) {
        flightDao.deleteFlight(flight)
    }
    
    // Update available seats
    suspend fun updateAvailableSeats(flightId: String, seats: Int) {
        flightDao.updateAvailableSeats(flightId, seats)
    }
    
    // Update flight status
    suspend fun updateFlightStatus(flightId: String, status: String) {
        flightDao.updateFlightStatus(flightId, status)
    }
    
    // Search flights with filters
    suspend fun searchFlights(
        originCode: String? = null,
        destinationCode: String? = null,
        departureDate: Long? = null,
        maxPrice: Double? = null,
        airlineCode: String? = null
    ): List<Flight> {
        val allFlights = flightDao.getAllFlights().first()
        
        return allFlights.filter { flight ->
            var matches = true
            
            originCode?.let { 
                matches = matches && flight.origin.code.equals(it, ignoreCase = true)
            }
            
            destinationCode?.let { 
                matches = matches && flight.destination.code.equals(it, ignoreCase = true)
            }
            
            departureDate?.let { 
                matches = matches && flight.departureTime >= it
            }
            
            maxPrice?.let { 
                matches = matches && flight.price.amount <= it
            }
            
            airlineCode?.let { 
                matches = matches && flight.airline.code.equals(it, ignoreCase = true)
            }
            
            matches
        }
    }
    
    // Get flights by route
    suspend fun getFlightsByRoute(originCode: String, destinationCode: String): List<Flight> {
        val allFlights = flightDao.getAllFlights().first()
        return allFlights.filter { flight ->
            flight.origin.code.equals(originCode, ignoreCase = true) &&
            flight.destination.code.equals(destinationCode, ignoreCase = true)
        }
    }
    
    // Get flights by airline
    suspend fun getFlightsByAirline(airlineCode: String): List<Flight> {
        val allFlights = flightDao.getAllFlights().first()
        return allFlights.filter { flight ->
            flight.airline.code.equals(airlineCode, ignoreCase = true)
        }
    }
    
    // Get cheapest flights
    suspend fun getCheapestFlights(limit: Int = 10): List<Flight> {
        val allFlights = flightDao.getAllFlights().first()
        return allFlights.sortedBy { it.price.amount }.take(limit)
    }
    
    // Get flights with available seats
    suspend fun getFlightsWithAvailableSeats(minSeats: Int = 1): List<Flight> {
        val allFlights = flightDao.getAllFlights().first()
        return allFlights.filter { it.availableSeats >= minSeats }
    }
} 