package com.example.flightsearch.ui

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import com.example.flightsearch.FlightSearchApplication
import com.example.flightsearch.data.Airport
import com.example.flightsearch.data.Favorite
import com.example.flightsearch.data.FlightRepository
import com.example.flightsearch.data.UserPreferencesRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

class FlightSearchViewModel(
    private val flightRepository: FlightRepository,
    private val userPreferencesRepository: UserPreferencesRepository
) : ViewModel() {

    private val _uiState = MutableStateFlow(FlightSearchUiState())
    val uiState: StateFlow<FlightSearchUiState> = _uiState.asStateFlow()

    init {
        viewModelScope.launch {
            userPreferencesRepository.searchModifierFlow.collect { savedQuery ->
                _uiState.update { it.copy(searchQuery = savedQuery) }
                updateAirportList(savedQuery)
            }
        }

        viewModelScope.launch {
            combine(
                flightRepository.getAllFavoritesStream(),
                flightRepository.getAllAirportsStream()
            ) { favorites, airports ->
                Pair(favorites, airports)
            }.collect { (favorites, airports) ->
                _uiState.update { it.copy(favoriteList = favorites) }
                _uiState.value.selectedAirport?.let { airport ->
                    generateFlightRoutes(airport, airports, favorites)
                }
            }
        }
    }

    fun onSearchQueryChanged(query: String) {
        viewModelScope.launch {
            userPreferencesRepository.saveSearchQuery(query)
        }
    }

    private fun updateAirportList(query: String) {
        viewModelScope.launch {
            if (query.isBlank()) {
                _uiState.update { it.copy(airportList = emptyList(), selectedAirport = null, flightRoutesList = emptyList()) }
            } else {
                flightRepository.getAirportsBySearchStream(query).collect { airports ->
                    _uiState.update { it.copy(airportList = airports) }
                }
            }
        }
    }

    fun onAirportSelected(airport: Airport) {
        viewModelScope.launch {
            _uiState.update { it.copy(selectedAirport = airport) }
            flightRepository.getAllAirportsStream().collect { allAirports ->
                generateFlightRoutes(airport, allAirports, _uiState.value.favoriteList)
            }
        }
    }

    private fun generateFlightRoutes(departure: Airport, allAirports: List<Airport>, favorites: List<Favorite>) {
        val routes = allAirports.filter { it.id != departure.id }.map { destination ->
            val fav = favorites.find {
                it.departureCode == departure.iataCode && it.destinationCode == destination.iataCode
            }
            FlightRoute(
                departureAirport = departure,
                destinationAirport = destination,
                isFavorite = fav != null,
                favoriteId = fav?.id ?: 0
            )
        }
        _uiState.update { it.copy(flightRoutesList = routes) }
    }

    fun toggleFavorite(route: FlightRoute) {
        viewModelScope.launch {
            if (route.isFavorite) {
                flightRepository.deleteFavorite(
                    Favorite(id = route.favoriteId, departureCode = route.departureAirport.iataCode, destinationCode = route.destinationAirport.iataCode)
                )
            } else {
                flightRepository.insertFavorite(
                    Favorite(departureCode = route.departureAirport.iataCode, destinationCode = route.destinationAirport.iataCode)
                )
            }
        }
    }

    companion object {
        val Factory: ViewModelProvider.Factory = viewModelFactory {
            initializer {
                val application = (this[ViewModelProvider.AndroidViewModelFactory.APPLICATION_KEY] as FlightSearchApplication)
                FlightSearchViewModel(
                    flightRepository = application.flightRepository,
                    userPreferencesRepository = application.userPreferencesRepository
                )
            }
        }
    }
}