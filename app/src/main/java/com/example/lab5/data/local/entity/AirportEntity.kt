package com.example.lab5.data.local.entity

import androidx.room.ColumnInfo
import androidx.room.Entity
import androidx.room.PrimaryKey
import com.example.lab5.domain.model.Airport

@Entity(tableName = "airport")
data class AirportEntity(
    @PrimaryKey
    val id: Int,
    val name: String,
    @ColumnInfo(name = "iata_code")
    val iataCode: String,
    val passengers: Int
)

fun AirportEntity.asDomainModel(): Airport {
    return Airport(
        id = id,
        iataCode = iataCode,
        name = name,
        passengers = passengers
    )
}
