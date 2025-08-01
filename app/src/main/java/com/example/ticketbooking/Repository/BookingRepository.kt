package com.example.ticketbooking.Repository

import com.example.ticketbooking.Data.Database.BookingDao
import com.example.ticketbooking.Domain.Models.Booking
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.first
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class BookingRepository @Inject constructor(
    private val bookingDao: BookingDao
) {
    
    // Get all bookings
    fun getAllBookings(): Flow<List<Booking>> {
        return bookingDao.getAllBookings()
    }
    
    // Get booking by ID
    suspend fun getBookingById(bookingId: String): Booking? {
        return bookingDao.getBookingById(bookingId)
    }
    
    // Get bookings by user ID
    fun getBookingsByUserId(userId: String): Flow<List<Booking>> {
        return bookingDao.getBookingsByUserId(userId)
    }
    
    // Get bookings by flight ID
    suspend fun getBookingsByFlightId(flightId: String): List<Booking> {
        return bookingDao.getBookingsByFlightId(flightId)
    }
    
    // Get bookings by status
    suspend fun getBookingsByStatus(status: String): List<Booking> {
        return bookingDao.getBookingsByStatus(status)
    }
    
    // Get bookings by payment status
    suspend fun getBookingsByPaymentStatus(paymentStatus: String): List<Booking> {
        return bookingDao.getBookingsByPaymentStatus(paymentStatus)
    }
    
    // Get bookings by date range
    suspend fun getBookingsByDateRange(startDate: Long, endDate: Long): List<Booking> {
        return bookingDao.getBookingsByDateRange(startDate, endDate)
    }
    
    // Get booking by reference
    suspend fun getBookingByReference(reference: String): Booking? {
        return bookingDao.getBookingByReference(reference)
    }
    
    // Insert booking
    suspend fun insertBooking(booking: Booking) {
        bookingDao.insertBooking(booking)
    }
    
    // Insert multiple bookings
    suspend fun insertBookings(bookings: List<Booking>) {
        bookingDao.insertBookings(bookings)
    }
    
    // Update booking
    suspend fun updateBooking(booking: Booking) {
        bookingDao.updateBooking(booking)
    }
    
    // Delete booking
    suspend fun deleteBooking(booking: Booking) {
        bookingDao.deleteBooking(booking)
    }
    
    // Update booking status
    suspend fun updateBookingStatus(bookingId: String, status: String) {
        bookingDao.updateBookingStatus(bookingId, status)
    }
    
    // Update payment status
    suspend fun updatePaymentStatus(bookingId: String, paymentStatus: String) {
        bookingDao.updatePaymentStatus(bookingId, paymentStatus)
    }
    
    // Get confirmed bookings count
    suspend fun getConfirmedBookingsCount(userId: String): Int {
        return bookingDao.getConfirmedBookingsCount(userId)
    }
    
    // Create new booking
    suspend fun createBooking(
        userId: String,
        flightId: String,
        passengers: List<com.example.ticketbooking.Domain.Models.Passenger>,
        seats: List<com.example.ticketbooking.Domain.Models.Seat>,
        totalPrice: com.example.ticketbooking.Domain.Models.Price,
        travelDate: Long,
        specialRequests: List<String> = emptyList(),
        insurance: com.example.ticketbooking.Domain.Models.Insurance? = null
    ): Booking {
        val booking = Booking(
            id = "booking_${System.currentTimeMillis()}",
            userId = userId,
            flightId = flightId,
            passengers = passengers,
            seats = seats,
            totalPrice = totalPrice,
            status = com.example.ticketbooking.Domain.Models.BookingStatus.PENDING,
            paymentStatus = com.example.ticketbooking.Domain.Models.PaymentStatus.PENDING,
            bookingDate = System.currentTimeMillis(),
            travelDate = travelDate,
            bookingReference = generateBookingReference(),
            specialRequests = specialRequests,
            insurance = insurance
        )
        
        insertBooking(booking)
        return booking
    }
    
    // Generate unique booking reference
    private fun generateBookingReference(): String {
        val timestamp = System.currentTimeMillis()
        val random = (1000..9999).random()
        return "TB${timestamp}${random}"
    }
    
    // Get user's booking history
    suspend fun getUserBookingHistory(userId: String): List<Booking> {
        val allBookings = bookingDao.getBookingsByUserId(userId).first()
        return allBookings.sortedByDescending { it.bookingDate }
    }
    
    // Get upcoming bookings
    suspend fun getUpcomingBookings(userId: String): List<Booking> {
        val currentTime = System.currentTimeMillis()
        val allBookings = bookingDao.getBookingsByUserId(userId).first()
        return allBookings.filter { 
            it.travelDate > currentTime && 
            it.status == com.example.ticketbooking.Domain.Models.BookingStatus.CONFIRMED 
        }.sortedBy { it.travelDate }
    }
    
    // Get past bookings
    suspend fun getPastBookings(userId: String): List<Booking> {
        val currentTime = System.currentTimeMillis()
        val allBookings = bookingDao.getBookingsByUserId(userId).first()
        return allBookings.filter { 
            it.travelDate < currentTime 
        }.sortedByDescending { it.travelDate }
    }
    
    // Cancel booking
    suspend fun cancelBooking(bookingId: String): Boolean {
        val booking = getBookingById(bookingId)
        return booking?.let {
            val updatedBooking = it.copy(
                status = com.example.ticketbooking.Domain.Models.BookingStatus.CANCELLED,
                updatedAt = System.currentTimeMillis()
            )
            updateBooking(updatedBooking)
            true
        } ?: false
    }
    
    // Confirm booking
    suspend fun confirmBooking(bookingId: String): Boolean {
        val booking = getBookingById(bookingId)
        return booking?.let {
            val updatedBooking = it.copy(
                status = com.example.ticketbooking.Domain.Models.BookingStatus.CONFIRMED,
                paymentStatus = com.example.ticketbooking.Domain.Models.PaymentStatus.COMPLETED,
                updatedAt = System.currentTimeMillis()
            )
            updateBooking(updatedBooking)
            true
        } ?: false
    }
    
    // Get booking statistics
    suspend fun getBookingStatistics(userId: String): Map<String, Any> {
        val allBookings = bookingDao.getBookingsByUserId(userId).first()
        
        val totalBookings = allBookings.size
        val confirmedBookings = allBookings.count { it.status == com.example.ticketbooking.Domain.Models.BookingStatus.CONFIRMED }
        val cancelledBookings = allBookings.count { it.status == com.example.ticketbooking.Domain.Models.BookingStatus.CANCELLED }
        val totalSpent = allBookings
            .filter { it.paymentStatus == com.example.ticketbooking.Domain.Models.PaymentStatus.COMPLETED }
            .sumOf { it.totalPrice.amount }
        
        return mapOf(
            "totalBookings" to totalBookings,
            "confirmedBookings" to confirmedBookings,
            "cancelledBookings" to cancelledBookings,
            "totalSpent" to totalSpent
        )
    }
} 