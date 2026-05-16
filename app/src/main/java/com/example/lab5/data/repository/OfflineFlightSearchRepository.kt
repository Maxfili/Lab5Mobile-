package com.example.lab5.data.repository

import com.example.lab5.data.local.FavoriteRouteRow
import com.example.lab5.data.local.FlightRouteRow
import com.example.lab5.data.local.FlightSearchDao
import com.example.lab5.data.local.entity.FavoriteEntity
import com.example.lab5.data.local.entity.asDomainModel
import com.example.lab5.data.preferences.SearchPreferencesRepository
import com.example.lab5.domain.model.Airport
import com.example.lab5.domain.model.FavoriteFlight
import com.example.lab5.domain.model.Flight
import com.example.lab5.domain.repository.FlightSearchRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

class OfflineFlightSearchRepository(
    private val dao: FlightSearchDao,
    private val preferencesRepository: SearchPreferencesRepository
) : FlightSearchRepository {

    override fun searchAirports(query: String): Flow<List<Airport>> {
        return dao.searchAirports(query.trim()).map { airports ->
            airports.map { it.asDomainModel() }
        }
    }

    override suspend fun resolveAirport(query: String): Airport? {
        return dao.resolveAirport(query.trim())?.asDomainModel()
    }

    override suspend fun getAirportByCode(iataCode: String): Airport? {
        return dao.getAirportByCode(iataCode.trim())?.asDomainModel()
    }

    override fun getFlightsFromAirport(departureCode: String): Flow<List<Flight>> {
        return dao.getFlightsFromAirport(departureCode.trim()).map { routes ->
            routes.map { it.asDomainModel() }
        }
    }

    override fun getFavoriteFlights(): Flow<List<FavoriteFlight>> {
        return dao.getFavoriteRoutes().map { favorites ->
            favorites.map { it.asDomainModel() }
        }
    }

    override suspend fun setFavoriteStatus(
        departureCode: String,
        destinationCode: String,
        isFavorite: Boolean
    ) {
        val normalizedDeparture = departureCode.trim().uppercase()
        val normalizedDestination = destinationCode.trim().uppercase()

        if (isFavorite) {
            if (!dao.isFavoriteRoute(normalizedDeparture, normalizedDestination)) {
                dao.insertFavorite(
                    FavoriteEntity(
                        departureCode = normalizedDeparture,
                        destinationCode = normalizedDestination
                    )
                )
            }
        } else {
            dao.deleteFavorite(normalizedDeparture, normalizedDestination)
        }
    }

    override fun observeSavedAirportCode(): Flow<String> {
        return preferencesRepository.selectedAirportCode
    }

    override suspend fun saveAirportCode(iataCode: String) {
        preferencesRepository.saveSelectedAirportCode(iataCode.trim().uppercase())
    }

    override suspend fun clearSavedAirportCode() {
        preferencesRepository.clearSelectedAirportCode()
    }
}

private fun FlightRouteRow.asDomainModel(): Flight {
    return Flight(
        id = flightId,
        departureAirportId = departureAirportId,
        arrivalAirportId = arrivalAirportId,
        departureCode = departureCode,
        departureName = departureName,
        arrivalCode = arrivalCode,
        arrivalName = arrivalName,
        isFavorite = isFavorite
    )
}

private fun FavoriteRouteRow.asDomainModel(): FavoriteFlight {
    return FavoriteFlight(
        id = id,
        departureCode = departureCode,
        departureName = departureName,
        destinationCode = destinationCode,
        destinationName = destinationName
    )
}
