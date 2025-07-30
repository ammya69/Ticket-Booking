package com.example.ticketbooking.ViewModel

import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import com.example.ticketbooking.Domain.FlightModel
import com.example.ticketbooking.Domain.LocationModel
import com.example.ticketbooking.Repository.MainRepository

class MainViewModel : ViewModel() {
    private val repository = MainRepository()
    private val _filteredFlights = MutableLiveData<MutableList<FlightModel>>()
    val filteredFlights: LiveData<MutableList<FlightModel>> get() = _filteredFlights

    fun loadLocations(): LiveData<MutableList<LocationModel>> {
        return repository.loadLocation()
    }

    fun loadFiltered(from: String, to: String) {
        repository.loadFiltered(from, to).observeForever { flights ->
            _filteredFlights.value = flights
        }
    }
}
