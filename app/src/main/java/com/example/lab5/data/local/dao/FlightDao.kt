package com.example.lab5.data.local.dao

import androidx.room.Dao
import androidx.room.Query
import com.example.lab5.domain.model.FlightDisplay
import kotlinx.coroutines.flow.Flow

@Dao
interface FlightDao {
    @Query("""
        SELECT 
            f.id AS flightId,
            d.iata_code AS departureCode,
            d.name AS departureName,
            a.iata_code AS arrivalCode,
            a.name AS arrivalName,
            COALESCE(fav.id, 0) > 0 AS isFavorite
        FROM flight f
        INNER JOIN airport d ON f.departure_airport_id = d.id
        INNER JOIN airport a ON f.arrival_airport_id = a.id
        LEFT JOIN favorite fav ON fav.departure_code = d.iata_code 
            AND fav.destination_code = a.iata_code
        WHERE d.iata_code = :iataCode
    """)
    fun getFlightsFromAirport(iataCode: String): Flow<List<FlightDisplay>>
}