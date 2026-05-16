package com.example.lab5.domain.model

data class FavoriteFlight(
    val id: Int,
    val departureCode: String,
    val departureName: String,
    val destinationCode: String,
    val destinationName: String
)
