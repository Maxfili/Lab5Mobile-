package com.example.lab5.ui.flightsearch

import com.example.lab5.domain.model.Airport
import com.example.lab5.domain.model.FavoriteFlight
import com.example.lab5.domain.model.Flight

data class FlightSearchUiState(
    val query: String = "",
    val selectedAirportCode: String? = null,
    val suggestions: List<Airport> = emptyList(),
    val flights: List<Flight> = emptyList(),
    val favoriteFlights: List<FavoriteFlight> = emptyList(),
    val errorMessage: String? = null,
    val isRestoring: Boolean = true
) {
    val showSuggestions: Boolean
        get() = query.isNotBlank() && selectedAirportCode == null

    val showFlights: Boolean
        get() = selectedAirportCode != null

    val showFavorites: Boolean
        get() = query.isBlank() && selectedAirportCode == null
}
