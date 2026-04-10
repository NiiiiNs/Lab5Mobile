package com.example.lab5.data.local.dao

import androidx.room.Dao
import androidx.room.Query
import com.example.lab5.data.local.entity.Airport
import kotlinx.coroutines.flow.Flow

@Dao
interface AirportDao {
    @Query("""
        SELECT * FROM airport
        WHERE name LIKE '%' || :query || '%'
        OR iata_code LIKE '%' || :query || '%'
        LIMIT 20
    """)
    fun searchAirports(query: String): Flow<List<Airport>>

    @Query("SELECT * FROM airport WHERE iata_code = :iataCode LIMIT 1")
    fun getByIataCode(iataCode: String): Flow<Airport?>
}