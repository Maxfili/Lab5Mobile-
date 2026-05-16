package com.example.lab5.domain.repository

import com.example.lab5.domain.model.Airport
import com.example.lab5.domain.model.FavoriteFlight
import com.example.lab5.domain.model.Flight
import kotlinx.coroutines.flow.Flow

interface FlightSearchRepository {
    fun searchAirports(query: String): Flow<List<Airport>>

    suspend fun resolveAirport(query: String): Airport?

    suspend fun getAirportByCode(iataCode: String): Airport?

    fun getFlightsFromAirport(departureCode: String): Flow<List<Flight>>

    fun getFavoriteFlights(): Flow<List<FavoriteFlight>>

    suspend fun setFavoriteStatus(
        departureCode: String,
        destinationCode: String,
        isFavorite: Boolean
    )

    fun observeSavedAirportCode(): Flow<String>

    suspend fun saveAirportCode(iataCode: String)

    suspend fun clearSavedAirportCode()
}
