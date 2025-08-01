package com.example.ticketbooking.Data.Database

import androidx.room.*
import com.example.ticketbooking.Domain.Models.Booking
import kotlinx.coroutines.flow.Flow

@Dao
interface BookingDao {
    
    @Query("SELECT * FROM bookings")
    fun getAllBookings(): Flow<List<Booking>>
    
    @Query("SELECT * FROM bookings WHERE id = :bookingId")
    suspend fun getBookingById(bookingId: String): Booking?
    
    @Query("SELECT * FROM bookings WHERE userId = :userId")
    fun getBookingsByUserId(userId: String): Flow<List<Booking>>
    
    @Query("SELECT * FROM bookings WHERE flightId = :flightId")
    suspend fun getBookingsByFlightId(flightId: String): List<Booking>
    
    @Query("SELECT * FROM bookings WHERE status = :status")
    suspend fun getBookingsByStatus(status: String): List<Booking>
    
    @Query("SELECT * FROM bookings WHERE paymentStatus = :paymentStatus")
    suspend fun getBookingsByPaymentStatus(paymentStatus: String): List<Booking>
    
    @Query("SELECT * FROM bookings WHERE travelDate >= :startDate AND travelDate <= :endDate")
    suspend fun getBookingsByDateRange(startDate: Long, endDate: Long): List<Booking>
    
    @Query("SELECT * FROM bookings WHERE bookingReference = :reference")
    suspend fun getBookingByReference(reference: String): Booking?
    
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertBooking(booking: Booking)
    
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertBookings(bookings: List<Booking>)
    
    @Update
    suspend fun updateBooking(booking: Booking)
    
    @Delete
    suspend fun deleteBooking(booking: Booking)
    
    @Query("DELETE FROM bookings WHERE id = :bookingId")
    suspend fun deleteBookingById(bookingId: String)
    
    @Query("UPDATE bookings SET status = :status WHERE id = :bookingId")
    suspend fun updateBookingStatus(bookingId: String, status: String)
    
    @Query("UPDATE bookings SET paymentStatus = :paymentStatus WHERE id = :bookingId")
    suspend fun updatePaymentStatus(bookingId: String, paymentStatus: String)
    
    @Query("SELECT COUNT(*) FROM bookings WHERE userId = :userId AND status = 'CONFIRMED'")
    suspend fun getConfirmedBookingsCount(userId: String): Int
} 