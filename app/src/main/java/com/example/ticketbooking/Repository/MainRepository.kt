package com.example.ticketbooking.Repository

import android.app.DownloadManager
import android.util.Log
import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import com.example.ticketbooking.Domain.FlightModel
import com.example.ticketbooking.Domain.LocationModel
import com.google.firebase.database.DataSnapshot
import com.google.firebase.database.DatabaseError
import com.google.firebase.database.FirebaseDatabase
import com.google.firebase.database.Query
import com.google.firebase.database.ValueEventListener

class MainRepository {
    private val firebaseDatabase = FirebaseDatabase.getInstance()

    init {
        // Test Firebase connection
        Log.d("Firebase", "Initializing Firebase")
        val testRef = firebaseDatabase.getReference("test")
        testRef.setValue("test")
            .addOnSuccessListener {
                Log.d("Firebase", "Connection test successful")
            }
            .addOnFailureListener { e ->
                Log.e("Firebase", "Connection test failed - ${e.message}")
            }
    }

    fun loadLocation(): LiveData<MutableList<LocationModel>>{
        val listData = MutableLiveData<MutableList<LocationModel>>()
        val ref = firebaseDatabase.getReference("Flights")
        Log.d("Firebase", "Attempting to load locations from flights data")
        
        ref.addValueEventListener(object : ValueEventListener{
            override fun onDataChange(snapshot: DataSnapshot) {
               val list = mutableListOf<LocationModel>()
                Log.d("Firebase", "Data received, ${snapshot.childrenCount} flights")
                
                val uniqueLocations = mutableSetOf<String>()
                
                for (childSnapshot in snapshot.children){
                    if (childSnapshot.exists()) {
                        val from = childSnapshot.child("from").getValue(String::class.java) ?: ""
                        val to = childSnapshot.child("to").getValue(String::class.java) ?: ""
                        
                        // Extract location names (remove airport codes)
                        val fromLocation = from.replace(Regex("\\([A-Z]{3}\\)"), "").trim()
                        val toLocation = to.replace(Regex("\\([A-Z]{3}\\)"), "").trim()
                        
                        uniqueLocations.add(fromLocation)
                        uniqueLocations.add(toLocation)
                    }
                }
                
                // Convert to LocationModel list
                uniqueLocations.forEachIndexed { index, locationName ->
                    if (locationName.isNotEmpty()) {
                        list.add(LocationModel(index + 1, locationName))
                        Log.d("Firebase", "Added location - $locationName")
                    }
                }
                
                Log.d("Firebase", "Total unique locations: ${list.size}")
                listData.value = list
            }

            override fun onCancelled(error: DatabaseError) {
                Log.e("Firebase", "Error loading locations: ${error.message}")
                Log.e("Firebase", "Error code: ${error.code}")
                Log.e("Firebase", "Error details: ${error.details}")
                listData.value = mutableListOf()
            }

        })
        return listData
    }

    fun loadFiltered(from: String,to: String): LiveData<MutableList<FlightModel>>{
        val listData = MutableLiveData<MutableList<FlightModel>>()
        val ref = firebaseDatabase.getReference("Flights")
        
        Log.d("Firebase", "Searching flights from: $from to: $to")
        
        ref.addListenerForSingleValueEvent(object : ValueEventListener {
            override fun onDataChange(snapshot: DataSnapshot) {
                val lists = mutableListOf<FlightModel>()
                Log.d("Firebase", "Flight search results: ${snapshot.childrenCount} flights found")
                
                for (childSnapshot in snapshot.children){
                    if (childSnapshot.exists()) {
                        val flightFrom = childSnapshot.child("from").getValue(String::class.java) ?: ""
                        val flightTo = childSnapshot.child("to").getValue(String::class.java) ?: ""
                        
                        // Extract location names (remove airport codes)
                        val fromLocation = flightFrom.replace(Regex("\\([A-Z]{3}\\)"), "").trim()
                        val toLocation = flightTo.replace(Regex("\\([A-Z]{3}\\)"), "").trim()
                        
                        if (fromLocation == from && toLocation == to) {
                            val flight = FlightModel(
                                airlineLogo = childSnapshot.child("airlineLogo").getValue(String::class.java) ?: "",
                                airlineName = childSnapshot.child("airlineName").getValue(String::class.java) ?: "",
                                arriveTime = childSnapshot.child("arriveTime").getValue(String::class.java) ?: "",
                                classSeat = childSnapshot.child("classSeat").getValue(String::class.java) ?: "",
                                date = childSnapshot.child("date").getValue(String::class.java) ?: "",
                                from = flightFrom,
                                fromShort = childSnapshot.child("fromShort").getValue(String::class.java) ?: "",
                                numberSeat = childSnapshot.child("numberSeat").getValue(Int::class.java) ?: 0,
                                price = childSnapshot.child("price").getValue(Double::class.java) ?: 0.0,
                                passenger = childSnapshot.child("passenger").getValue(String::class.java) ?: "",
                                reservedSeats = childSnapshot.child("reservedSeats").getValue(String::class.java) ?: "",
                                time = childSnapshot.child("time").getValue(String::class.java) ?: "",
                                to = flightTo,
                                toShort = childSnapshot.child("toShort").getValue(String::class.java) ?: ""
                            )
                            lists.add(flight)
                            Log.d("Firebase", "Added flight: $fromLocation to $toLocation")
                        }
                    }
                }
                listData.value = lists
                Log.d("Firebase", "Total matching flights: ${lists.size}")
            }

            override fun onCancelled(error: DatabaseError) {
                Log.e("Firebase", "Error searching flights: ${error.message}")
                Log.e("Firebase", "Error code: ${error.code}")
                listData.value = mutableListOf()
            }
        })
          return listData
    }
}


