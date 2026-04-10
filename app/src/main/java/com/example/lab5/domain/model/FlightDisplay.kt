package com.example.lab5.domain.model

data class FlightDisplay(
    val flightId: Int,
    val departureCode: String,
    val departureName: String,
    val arrivalCode: String,
    val arrivalName: String,
    val isFavorite: Boolean = false
)
