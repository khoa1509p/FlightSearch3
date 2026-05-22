package com.example.flightsearch.ui

import com.example.flightsearch.data.Airport
import com.example.flightsearch.data.Favorite

data class FlightSearchUiState(
    val searchQuery: String = "",
    val airportList: List<Airport> = emptyList(),
    val favoriteList: List<Favorite> = emptyList(),
    val selectedAirport: Airport? = null,
    val flightRoutesList: List<FlightRoute> = emptyList()
)

data class FlightRoute(
    val departureAirport: Airport,
    val destinationAirport: Airport,
    val isFavorite: Boolean,
    val favoriteId: Int = 0
)