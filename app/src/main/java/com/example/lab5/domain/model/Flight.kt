package com.example.lab5.domain.model

data class Flight(
    val id: String,
    val departureAirportId: Int,
    val arrivalAirportId: Int,
    val departureCode: String,
    val departureName: String,
    val arrivalCode: String,
    val arrivalName: String,
    val isFavorite: Boolean
)
