package com.example.flightsearch

import android.app.Application
import com.example.flightsearch.data.FlightDatabase
import com.example.flightsearch.data.FlightRepository
import com.example.flightsearch.data.OfflineFlightRepository
import com.example.flightsearch.data.UserPreferencesRepository

class FlightSearchApplication : Application() {

    // Container chứa các Repository để chia sẻ cho ViewModel sử dụng
    lateinit var flightRepository: FlightRepository
    lateinit var userPreferencesRepository: UserPreferencesRepository

    override fun onCreate() {
        super.onCreate()
        // Khởi tạo Database và gán vào Repository
        val database = FlightDatabase.getDatabase(this)
        flightRepository = OfflineFlightRepository(database.airportDao(), database.favoriteDao())

        // Khởi tạo DataStore
        userPreferencesRepository = UserPreferencesRepository(this)
    }
}