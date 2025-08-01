package com.example.ticketbooking.Data.Database

import androidx.room.TypeConverter
import com.example.ticketbooking.Domain.Models.FlightStatus
import com.example.ticketbooking.Domain.Models.BookingStatus
import com.example.ticketbooking.Domain.Models.PaymentStatus
import com.example.ticketbooking.Domain.Models.PassengerType
import com.example.ticketbooking.Domain.Models.SeatClass
import com.example.ticketbooking.Domain.Models.InsuranceType
import com.example.ticketbooking.Domain.Models.Passenger
import com.example.ticketbooking.Domain.Models.Seat
import com.example.ticketbooking.Domain.Models.Stop
import com.example.ticketbooking.Domain.Models.Airline
import com.example.ticketbooking.Domain.Models.Airport
import com.example.ticketbooking.Domain.Models.Price
import com.example.ticketbooking.Domain.Models.Aircraft
import com.example.ticketbooking.Domain.Models.BaggageAllowance
import com.example.ticketbooking.Domain.Models.CancellationPolicy
import com.example.ticketbooking.Domain.Models.Insurance
import com.example.ticketbooking.Domain.Models.Address
import com.example.ticketbooking.Domain.Models.UserPreferences
import com.google.gson.Gson
import com.google.gson.reflect.TypeToken

class Converters {
    private val gson = Gson()
    

    
    // Lists
    @TypeConverter
    fun fromStringList(value: List<String>): String {
        return gson.toJson(value)
    }
    
    @TypeConverter
    fun toStringList(value: String): List<String> {
        val listType = object : TypeToken<List<String>>() {}.type
        return gson.fromJson(value, listType)
    }
    
    // Passengers
    @TypeConverter
    fun fromPassengerList(passengers: List<Passenger>): String {
        return gson.toJson(passengers)
    }
    
    @TypeConverter
    fun toPassengerList(value: String): List<Passenger> {
        val listType = object : TypeToken<List<Passenger>>() {}.type
        return gson.fromJson(value, listType)
    }
    
    // Seats
    @TypeConverter
    fun fromSeatList(seats: List<Seat>): String {
        return gson.toJson(seats)
    }
    
    @TypeConverter
    fun toSeatList(value: String): List<Seat> {
        val listType = object : TypeToken<List<Seat>>() {}.type
        return gson.fromJson(value, listType)
    }
    
    // Stops
    @TypeConverter
    fun fromStopList(stops: List<Stop>): String {
        return gson.toJson(stops)
    }
    
    @TypeConverter
    fun toStopList(value: String): List<Stop> {
        val listType = object : TypeToken<List<Stop>>() {}.type
        return gson.fromJson(value, listType)
    }
    
    // Enums
    @TypeConverter
    fun fromFlightStatus(status: FlightStatus): String {
        return status.name
    }
    
    @TypeConverter
    fun toFlightStatus(value: String): FlightStatus {
        return FlightStatus.valueOf(value)
    }
    
    @TypeConverter
    fun fromBookingStatus(status: BookingStatus): String {
        return status.name
    }
    
    @TypeConverter
    fun toBookingStatus(value: String): BookingStatus {
        return BookingStatus.valueOf(value)
    }
    
    @TypeConverter
    fun fromPaymentStatus(status: PaymentStatus): String {
        return status.name
    }
    
    @TypeConverter
    fun toPaymentStatus(value: String): PaymentStatus {
        return PaymentStatus.valueOf(value)
    }
    
    @TypeConverter
    fun fromPassengerType(type: PassengerType): String {
        return type.name
    }
    
    @TypeConverter
    fun toPassengerType(value: String): PassengerType {
        return PassengerType.valueOf(value)
    }
    
    @TypeConverter
    fun fromSeatClass(seatClass: SeatClass): String {
        return seatClass.name
    }
    
    @TypeConverter
    fun toSeatClass(value: String): SeatClass {
        return SeatClass.valueOf(value)
    }
    
    @TypeConverter
    fun fromInsuranceType(type: InsuranceType): String {
        return type.name
    }
    
    @TypeConverter
    fun toInsuranceType(value: String): InsuranceType {
        return InsuranceType.valueOf(value)
    }
    
    // Airline
    @TypeConverter
    fun fromAirline(airline: Airline?): String? {
        return airline?.let { gson.toJson(it) }
    }
    
    @TypeConverter
    fun toAirline(data: String?): Airline? {
        return data?.let { gson.fromJson(it, Airline::class.java) }
    }
    
    // Airport
    @TypeConverter
    fun fromAirport(airport: Airport?): String? {
        return airport?.let { gson.toJson(it) }
    }
    
    @TypeConverter
    fun toAirport(data: String?): Airport? {
        return data?.let { gson.fromJson(it, Airport::class.java) }
    }
    
    // Price
    @TypeConverter
    fun fromPrice(price: Price?): String? {
        return price?.let { gson.toJson(it) }
    }
    
    @TypeConverter
    fun toPrice(data: String?): Price? {
        return data?.let { gson.fromJson(it, Price::class.java) }
    }
    
    // Aircraft
    @TypeConverter
    fun fromAircraft(aircraft: Aircraft?): String? {
        return aircraft?.let { gson.toJson(it) }
    }
    
    @TypeConverter
    fun toAircraft(data: String?): Aircraft? {
        return data?.let { gson.fromJson(it, Aircraft::class.java) }
    }
    
    // BaggageAllowance
    @TypeConverter
    fun fromBaggageAllowance(baggageAllowance: BaggageAllowance?): String? {
        return baggageAllowance?.let { gson.toJson(it) }
    }
    
    @TypeConverter
    fun toBaggageAllowance(data: String?): BaggageAllowance? {
        return data?.let { gson.fromJson(it, BaggageAllowance::class.java) }
    }
    
    // CancellationPolicy
    @TypeConverter
    fun fromCancellationPolicy(cancellationPolicy: CancellationPolicy?): String? {
        return cancellationPolicy?.let { gson.toJson(it) }
    }
    
    @TypeConverter
    fun toCancellationPolicy(data: String?): CancellationPolicy? {
        return data?.let { gson.fromJson(it, CancellationPolicy::class.java) }
    }
    
    // Insurance
    @TypeConverter
    fun fromInsurance(insurance: Insurance?): String? {
        return insurance?.let { gson.toJson(it) }
    }
    
    @TypeConverter
    fun toInsurance(data: String?): Insurance? {
        return data?.let { gson.fromJson(it, Insurance::class.java) }
    }
    
    // Address
    @TypeConverter
    fun fromAddress(address: Address?): String? {
        return address?.let { gson.toJson(it) }
    }
    
    @TypeConverter
    fun toAddress(data: String?): Address? {
        return data?.let { gson.fromJson(it, Address::class.java) }
    }
    
    // UserPreferences
    @TypeConverter
    fun fromUserPreferences(preferences: UserPreferences?): String? {
        return preferences?.let { gson.toJson(it) }
    }
    
    @TypeConverter
    fun toUserPreferences(data: String?): UserPreferences? {
        return data?.let { gson.fromJson(it, UserPreferences::class.java) }
    }
} 