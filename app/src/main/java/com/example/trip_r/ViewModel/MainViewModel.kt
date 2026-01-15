package com.example.trip_r.ViewModel

import androidx.lifecycle.LiveData
import androidx.lifecycle.ViewModel
import com.example.trip_r.Model.Place
import com.example.trip_r.Model.Trip
import com.example.trip_r.Repository.TripsRepository

class MainViewModel (
    private val repository: TripsRepository= TripsRepository()
): ViewModel(){
    val upcomingTrips: LiveData<List<Trip>> = repository.getUpcomingTrips()
    val recommendedPlaces: LiveData<List<Place>> =repository.getRecommendedTrips()
}