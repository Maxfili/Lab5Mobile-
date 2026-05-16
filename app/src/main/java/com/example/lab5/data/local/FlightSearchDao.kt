package com.example.lab5.data.local

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import com.example.lab5.data.local.entity.AirportEntity
import com.example.lab5.data.local.entity.FavoriteEntity
import kotlinx.coroutines.flow.Flow

data class FlightRouteRow(
    val flightId: String,
    val departureAirportId: Int,
    val arrivalAirportId: Int,
    val departureCode: String,
    val departureName: String,
    val arrivalCode: String,
    val arrivalName: String,
    val isFavorite: Boolean
)

data class FavoriteRouteRow(
    val id: Int,
    val departureCode: String,
    val departureName: String,
    val destinationCode: String,
    val destinationName: String
)

@Dao
interface FlightSearchDao {
    @Query(
        """
        SELECT id, name, iata_code, passengers
        FROM airport
        WHERE UPPER(iata_code) LIKE '%' || UPPER(:query) || '%'
            OR LOWER(name) LIKE '%' || LOWER(:query) || '%'
        ORDER BY passengers DESC, name ASC
        LIMIT 10
        """
    )
    fun searchAirports(query: String): Flow<List<AirportEntity>>

    @Query(
        """
        SELECT id, name, iata_code, passengers
        FROM airport
        WHERE UPPER(iata_code) = UPPER(:iataCode)
        LIMIT 1
        """
    )
    suspend fun getAirportByCode(iataCode: String): AirportEntity?

    @Query(
        """
        SELECT id, name, iata_code, passengers
        FROM airport
        WHERE UPPER(iata_code) = UPPER(:query)
            OR LOWER(name) = LOWER(:query)
            OR UPPER(iata_code) LIKE '%' || UPPER(:query) || '%'
            OR LOWER(name) LIKE '%' || LOWER(:query) || '%'
        ORDER BY CASE
            WHEN UPPER(iata_code) = UPPER(:query) THEN 0
            WHEN LOWER(name) = LOWER(:query) THEN 1
            ELSE 2
        END,
        passengers DESC,
        name ASC
        LIMIT 1
        """
    )
    suspend fun resolveAirport(query: String): AirportEntity?

    @Query(
        """
        SELECT
            departure.iata_code || '_' || arrival.iata_code AS flightId,
            departure.id AS departureAirportId,
            arrival.id AS arrivalAirportId,
            departure.iata_code AS departureCode,
            departure.name AS departureName,
            arrival.iata_code AS arrivalCode,
            arrival.name AS arrivalName,
            EXISTS(
                SELECT 1
                FROM favorite
                WHERE departure_code = departure.iata_code
                    AND destination_code = arrival.iata_code
            ) AS isFavorite
        FROM airport AS departure
        JOIN airport AS arrival
            ON departure.iata_code != arrival.iata_code
        WHERE UPPER(departure.iata_code) = UPPER(:departureCode)
        ORDER BY arrival.passengers DESC, arrival.name ASC
        """
    )
    fun getFlightsFromAirport(departureCode: String): Flow<List<FlightRouteRow>>

    @Query(
        """
        SELECT
            favorite.id AS id,
            favorite.departure_code AS departureCode,
            departure.name AS departureName,
            favorite.destination_code AS destinationCode,
            arrival.name AS destinationName
        FROM favorite
        JOIN airport AS departure
            ON departure.iata_code = favorite.departure_code
        JOIN airport AS arrival
            ON arrival.iata_code = favorite.destination_code
        ORDER BY favorite.id DESC
        """
    )
    fun getFavoriteRoutes(): Flow<List<FavoriteRouteRow>>

    @Query(
        """
        SELECT EXISTS(
            SELECT 1
            FROM favorite
            WHERE departure_code = :departureCode
                AND destination_code = :destinationCode
        )
        """
    )
    suspend fun isFavoriteRoute(departureCode: String, destinationCode: String): Boolean

    @Insert(onConflict = OnConflictStrategy.IGNORE)
    suspend fun insertFavorite(favoriteEntity: FavoriteEntity)

    @Query(
        """
        DELETE FROM favorite
        WHERE departure_code = :departureCode
            AND destination_code = :destinationCode
        """
    )
    suspend fun deleteFavorite(departureCode: String, destinationCode: String)
}
