package com.example.ticketbooking.Domain.Models

import androidx.room.Entity
import androidx.room.PrimaryKey
import com.google.gson.annotations.SerializedName
import java.io.Serializable

@Entity(tableName = "flights")
data class Flight(
    @PrimaryKey
    @SerializedName("id")
    val id: String,
    
    @SerializedName("flightNumber")
    val flightNumber: String,
    
    @SerializedName("airline")
    val airline: Airline,
    
    @SerializedName("origin")
    val origin: Airport,
    
    @SerializedName("destination")
    val destination: Airport,
    
    @SerializedName("departureTime")
    val departureTime: Long,
    
    @SerializedName("arrivalTime")
    val arrivalTime: Long,
    
    @SerializedName("duration")
    val duration: Int, // in minutes
    
    @SerializedName("price")
    val price: Price,
    
    @SerializedName("availableSeats")
    val availableSeats: Int,
    
    @SerializedName("totalSeats")
    val totalSeats: Int,
    
    @SerializedName("aircraft")
    val aircraft: Aircraft,
    
    @SerializedName("status")
    val status: FlightStatus = FlightStatus.SCHEDULED,
    
    @SerializedName("amenities")
    val amenities: List<String> = emptyList(),
    
    @SerializedName("stops")
    val stops: List<Stop> = emptyList(),
    
    @SerializedName("baggageAllowance")
    val baggageAllowance: BaggageAllowance,
    
    @SerializedName("cancellationPolicy")
    val cancellationPolicy: CancellationPolicy
) : Serializable

data class Airline(
    @SerializedName("code")
    val code: String,
    
    @SerializedName("name")
    val name: String,
    
    @SerializedName("logo")
    val logo: String
) : Serializable

data class Airport(
    @SerializedName("code")
    val code: String,
    
    @SerializedName("name")
    val name: String,
    
    @SerializedName("city")
    val city: String,
    
    @SerializedName("country")
    val country: String,
    
    @SerializedName("terminal")
    val terminal: String? = null
) : Serializable

data class Price(
    @SerializedName("amount")
    val amount: Double,
    @SerializedName("currency")
    val currency: String = "USD",
    
    @SerializedName("baseFare")
    val baseFare: Double,
    
    @SerializedName("taxes")
    val taxes: Double,
    
    @SerializedName("fees")
    val fees: Double,
    
    @SerializedName("discount")
    val discount: Double = 0.0
) : Serializable

data class Aircraft(
    @SerializedName("type")
    val type: String,
    
    @SerializedName("model")
    val model: String,
    
    @SerializedName("capacity")
    val capacity: Int
) : Serializable

data class Stop(
    @SerializedName("airport")
    val airport: Airport,
    
    @SerializedName("duration")
    val duration: Int, // in minutes
    
    @SerializedName("arrivalTime")
    val arrivalTime: Long,
    
    @SerializedName("departureTime")
    val departureTime: Long
) : Serializable

data class BaggageAllowance(
    @SerializedName("checkedBaggage")
    val checkedBaggage: BaggageInfo,
    
    @SerializedName("carryOnBaggage")
    val carryOnBaggage: BaggageInfo
) : Serializable

data class BaggageInfo(
    @SerializedName("pieces")
    val pieces: Int,
    
    @SerializedName("weight")
    val weight: Double, // in kg
    
    @SerializedName("dimensions")
    val dimensions: String? = null
) : Serializable

data class CancellationPolicy(
    @SerializedName("isRefundable")
    val isRefundable: Boolean,
    
    @SerializedName("refundPercentage")
    val refundPercentage: Double,
    
    @SerializedName("cancellationFee")
    val cancellationFee: Double,
    
    @SerializedName("freeCancellationHours")
    val freeCancellationHours: Int
) : Serializable

enum class FlightStatus : Serializable {
    SCHEDULED,
    BOARDING,
    DEPARTED,
    ARRIVED,
    DELAYED,
    CANCELLED,
    DIVERTED
}

