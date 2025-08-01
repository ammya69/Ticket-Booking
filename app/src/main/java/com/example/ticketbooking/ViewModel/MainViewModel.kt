package com.example.ticketbooking.ViewModel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import com.example.ticketbooking.Domain.LocationModel
import com.example.ticketbooking.Domain.Models.*
import com.example.ticketbooking.Repository.*
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch
import javax.inject.Inject
import com.example.ticketbooking.Domain.FlightModel

@HiltViewModel
class MainViewModel @Inject constructor(
    private val mainRepository: MainRepository,
    private val userRepository: UserRepository,
    private val bookingRepository: BookingRepository,
    private val flightRepository: FlightRepository
) : ViewModel() {

    // UI State
    private val _isLoading = MutableStateFlow(false)
    val isLoading: StateFlow<Boolean> = _isLoading.asStateFlow()

    private val _error = MutableStateFlow<String?>(null)
    val error: StateFlow<String?> = _error.asStateFlow()

    private val _currentUser = MutableStateFlow<User?>(null)
    val currentUser: StateFlow<User?> = _currentUser.asStateFlow()

    private val _searchResults = MutableStateFlow<List<Flight>>(emptyList())
    val searchResults: StateFlow<List<Flight>> = _searchResults.asStateFlow()

    private val _userBookings = MutableStateFlow<List<Booking>>(emptyList())
    val userBookings: StateFlow<List<Booking>> = _userBookings.asStateFlow()

    // Load Locations
    fun loadLocations(): LiveData<MutableList<LocationModel>> {
        return mainRepository.loadLocation()
    }

    // Load flights between locations
    fun loadFiltered(from: String, to: String) {
        mainRepository.loadFiltered(from, to).observeForever { flightModels ->
            // Map FlightModel (from Firebase) to Flight (your UI model)
            val mappedFlights = flightModels?.mapIndexed { idx, fm ->
                Flight(
                    id = "firebase_${idx}_${System.currentTimeMillis()}",
                    flightNumber = fm.flightNumber ?: fm.airlineName ?: "", // fallback to airlineName if flightNumber is missing
                    airline = Airline(
                        code = "",
                        name = fm.airlineName ?: "",
                        logo = fm.airlineLogo ?: ""
                    ),
                    origin = Airport(
                        code = fm.fromShort ?: "",
                        name = fm.from ?: "",
                        city = fm.from?.replace(Regex("\\([A-Z]{3}\\)"), "")?.trim() ?: "",
                        country = "",
                        terminal = null
                    ),
                    destination = Airport(
                        code = fm.toShort ?: "",
                        name = fm.to ?: "",
                        city = fm.to?.replace(Regex("\\([A-Z]{3}\\)"), "")?.trim() ?: "",
                        country = "",
                        terminal = null
                    ),
                    departureTime = 0L,
                    arrivalTime = 0L,
                    duration = 0,
                    price = Price(
                        amount = fm.price ?: 0.0,
                        currency = "INR",
                        baseFare = fm.price ?: 0.0,
                        taxes = 0.0,
                        fees = 0.0,
                        discount = 0.0
                    ),
                    availableSeats = fm.numberSeat ?: 0,
                    totalSeats = fm.numberSeat ?: 0,
                    aircraft = Aircraft(type = "", model = "", capacity = fm.numberSeat ?: 0),
                    status = FlightStatus.SCHEDULED,
                    amenities = emptyList(),
                    stops = emptyList(),
                    baggageAllowance = BaggageAllowance(
                        checkedBaggage = BaggageInfo(0, 0.0, null),
                        carryOnBaggage = BaggageInfo(0, 0.0, null)
                    ),
                    cancellationPolicy = CancellationPolicy(
                        isRefundable = false,
                        refundPercentage = 0.0,
                        cancellationFee = 0.0,
                        freeCancellationHours = 0
                    )
                )
            } ?: emptyList()
            _searchResults.value = mappedFlights
            android.util.Log.d("MainViewModel", "Loaded flights: ${mappedFlights.size}")
        }
    }

    fun clearSearchResults() {
        _searchResults.value = emptyList()
    }

    fun clearError() {
        _error.value = null
    }

    // -------------------- Authentication --------------------

    fun registerUser(name: String, email: String, phone: String, password: String) {
        viewModelScope.launch {
            try {
                _isLoading.value = true
                val user = User(
                    id = "user_${System.currentTimeMillis()}",
                    name = name,
                    email = email,
                    phone = phone,
                    createdAt = System.currentTimeMillis(),
                    updatedAt = System.currentTimeMillis(),
                    isActive = true
                )
                userRepository.insertUser(user)
                _currentUser.value = user
            } catch (e: Exception) {
                _error.value = "Registration failed: ${e.message}"
            } finally {
                _isLoading.value = false
            }
        }
    }

    fun loginUser(email: String, password: String) {
        viewModelScope.launch {
            try {
                _isLoading.value = true
                val user = userRepository.getUserByEmail(email)
                if (user != null) {
                    _currentUser.value = user
                    loadUserBookings(user.id)
                    userRepository.updateLastLogin(user.id, System.currentTimeMillis())
                } else {
                    _error.value = "User not found"
                }
            } catch (e: Exception) {
                _error.value = "Login failed: ${e.message}"
            } finally {
                _isLoading.value = false
            }
        }
    }

    fun logoutUser() {
        _currentUser.value = null
        _userBookings.value = emptyList()
    }

    // -------------------- Flights & Booking --------------------

    fun searchFlights(
        originCode: String? = null,
        destinationCode: String? = null,
        departureDate: Long? = null,
        maxPrice: Double? = null,
        airlineCode: String? = null
    ) {
        viewModelScope.launch {
            try {
                _isLoading.value = true
                val results = flightRepository.searchFlights(
                    originCode, destinationCode, departureDate, maxPrice, airlineCode
                )
                _searchResults.value = results
            } catch (e: Exception) {
                _error.value = "Search failed: ${e.message}"
            } finally {
                _isLoading.value = false
            }
        }
    }

    fun getFlightById(flightId: String) {
        viewModelScope.launch {
            try {
                flightRepository.getFlightById(flightId)
            } catch (e: Exception) {
                _error.value = "Failed to get flight: ${e.message}"
            }
        }
    }

    fun createBooking(
        flightId: String,
        passengers: List<Passenger>,
        seats: List<Seat>,
        totalPrice: Price,
        travelDate: Long,
        specialRequests: List<String> = emptyList(),
        insurance: Insurance? = null
    ) {
        viewModelScope.launch {
            try {
                _isLoading.value = true
                val user = _currentUser.value
                if (user == null) {
                    _error.value = "User not logged in"
                    return@launch
                }

                val booking = bookingRepository.createBooking(
                    userId = user.id,
                    flightId = flightId,
                    passengers = passengers,
                    seats = seats,
                    totalPrice = totalPrice,
                    travelDate = travelDate,
                    specialRequests = specialRequests,
                    insurance = insurance
                )

                val flight = flightRepository.getFlightById(flightId)
                flight?.let {
                    val newAvailableSeats = it.availableSeats - seats.size
                    flightRepository.updateAvailableSeats(flightId, newAvailableSeats)
                }

                loadUserBookings(user.id)
            } catch (e: Exception) {
                _error.value = "Booking failed: ${e.message}"
            } finally {
                _isLoading.value = false
            }
        }
    }

    fun cancelBooking(bookingId: String) {
        viewModelScope.launch {
            try {
                _isLoading.value = true
                val success = bookingRepository.cancelBooking(bookingId)
                if (success) {
                    _currentUser.value?.let { loadUserBookings(it.id) }
                } else {
                    _error.value = "Failed to cancel booking"
                }
            } catch (e: Exception) {
                _error.value = "Cancel failed: ${e.message}"
            } finally {
                _isLoading.value = false
            }
        }
    }

    fun confirmBooking(bookingId: String) {
        viewModelScope.launch {
            try {
                _isLoading.value = true
                val success = bookingRepository.confirmBooking(bookingId)
                if (success) {
                    _currentUser.value?.let { loadUserBookings(it.id) }
                } else {
                    _error.value = "Failed to confirm booking"
                }
            } catch (e: Exception) {
                _error.value = "Confirmation failed: ${e.message}"
            } finally {
                _isLoading.value = false
            }
        }
    }

    private fun loadUserBookings(userId: String) {
        viewModelScope.launch {
            try {
                bookingRepository.getBookingsByUserId(userId).collect { bookings ->
                    _userBookings.value = bookings
                }
            } catch (e: Exception) {
                _error.value = "Failed to load bookings: ${e.message}"
            }
        }
    }

    // -------------------- Booking Stats --------------------

    suspend fun getUserBookingHistory(): List<Booking> {
        return _currentUser.value?.let {
            bookingRepository.getUserBookingHistory(it.id)
        } ?: emptyList()
    }

    suspend fun getUpcomingBookings(): List<Booking> {
        return _currentUser.value?.let {
            bookingRepository.getUpcomingBookings(it.id)
        } ?: emptyList()
    }

    suspend fun getBookingStatistics(): Map<String, Any> {
        return _currentUser.value?.let {
            bookingRepository.getBookingStatistics(it.id)
        } ?: emptyMap()
    }
}
