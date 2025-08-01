package com.example.ticketbooking.Domain.Models

import androidx.room.Entity
import androidx.room.PrimaryKey
import com.google.gson.annotations.SerializedName

@Entity(tableName = "bookings")
data class Booking(
    @PrimaryKey
    @SerializedName("id")
    val id: String,
    
    @SerializedName("userId")
    val userId: String,
    
    @SerializedName("flightId")
    val flightId: String,
    
    @SerializedName("passengers")
    val passengers: List<Passenger>,
    
    @SerializedName("seats")
    val seats: List<Seat>,
    
    @SerializedName("totalPrice")
    val totalPrice: Price,
    
    @SerializedName("status")
    val status: BookingStatus = BookingStatus.PENDING,
    
    @SerializedName("paymentStatus")
    val paymentStatus: PaymentStatus = PaymentStatus.PENDING,
    
    @SerializedName("bookingDate")
    val bookingDate: Long = System.currentTimeMillis(),
    
    @SerializedName("travelDate")
    val travelDate: Long,
    
    @SerializedName("bookingReference")
    val bookingReference: String,
    
    @SerializedName("specialRequests")
    val specialRequests: List<String> = emptyList(),
    
    @SerializedName("insurance")
    val insurance: Insurance? = null,
    
    @SerializedName("updatedAt")
    val updatedAt: Long = System.currentTimeMillis()
)

data class Passenger(
    @SerializedName("id")
    val id: String,
    
    @SerializedName("firstName")
    val firstName: String,
    
    @SerializedName("lastName")
    val lastName: String,
    
    @SerializedName("dateOfBirth")
    val dateOfBirth: String,
    
    @SerializedName("passportNumber")
    val passportNumber: String? = null,
    
    @SerializedName("passportExpiry")
    val passportExpiry: String? = null,
    
    @SerializedName("nationality")
    val nationality: String,
    
    @SerializedName("passengerType")
    val passengerType: PassengerType = PassengerType.ADULT,
    
    @SerializedName("specialAssistance")
    val specialAssistance: Boolean = false,
    
    @SerializedName("mealPreference")
    val mealPreference: String? = null
)

data class Seat(
    @SerializedName("id")
    val id: String,
    
    @SerializedName("seatNumber")
    val seatNumber: String,
    
    @SerializedName("seatClass")
    val seatClass: SeatClass = SeatClass.ECONOMY,
    
    @SerializedName("row")
    val row: String,
    
    @SerializedName("column")
    val column: String,
    
    @SerializedName("isWindow")
    val isWindow: Boolean = false,
    
    @SerializedName("isAisle")
    val isAisle: Boolean = false,
    
    @SerializedName("isExitRow")
    val isExitRow: Boolean = false,
    
    @SerializedName("price")
    val price: Double
)

data class Insurance(
    @SerializedName("type")
    val type: InsuranceType,
    
    @SerializedName("amount")
    val amount: Double,
    
    @SerializedName("currency")
    val currency: String = "USD",
    
    @SerializedName("coverage")
    val coverage: String,
    
    @SerializedName("terms")
    val terms: String
)

enum class PassengerType {
    ADULT,
    CHILD,
    INFANT
}

enum class SeatClass {
    ECONOMY,
    PREMIUM_ECONOMY,
    BUSINESS,
    FIRST
}

enum class BookingStatus {
    PENDING,
    CONFIRMED,
    CANCELLED,
    COMPLETED
}

enum class PaymentStatus {
    PENDING,
    COMPLETED,
    FAILED,
    REFUNDED
}

enum class InsuranceType {
    BASIC,
    PREMIUM,
    COMPREHENSIVE
} 