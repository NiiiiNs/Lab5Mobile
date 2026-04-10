package com.example.lab5.data.local.entity

import androidx.room.ColumnInfo
import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "flight")
data class Flight(
    @PrimaryKey val id: Int,

    @ColumnInfo(name = "departure_airport_id")
    val departureAirportId: Int,

    @ColumnInfo(name = "arrival_airport_id")
    val arrivalAirportId: Int
)
