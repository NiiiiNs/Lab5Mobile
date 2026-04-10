package com.example.lab5.data.local.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import com.example.lab5.data.local.entity.FavoriteFlight
import com.example.lab5.domain.model.FlightDisplay
import kotlinx.coroutines.flow.Flow

@Dao
interface FavoriteDao {
    @Query("SELECT * FROM favorite")
    fun getAll(): Flow<List<FavoriteFlight>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(favorite: FavoriteFlight)

    @Query("DELETE FROM favorite WHERE departure_code = :departure AND destination_code = :arrival")
    suspend fun deleteByCodes(departure: String, arrival: String)

    @Query("""
        SELECT * FROM favorite 
        WHERE departure_code = :departure AND destination_code = :arrival
        LIMIT 1
    """)
    suspend fun getFavorite(departure: String, arrival: String): FavoriteFlight?

    @Query("DELETE FROM favorite WHERE id = :id")
    suspend fun deleteById(id: Int)

    @Query("""
    SELECT 
        0 AS flightId,
        fav.departure_code AS departureCode,
        dep.name AS departureName,
        fav.destination_code AS arrivalCode,
        arr.name AS arrivalName,
        1 AS isFavorite
    FROM favorite fav
    INNER JOIN airport dep ON fav.departure_code = dep.iata_code
    INNER JOIN airport arr ON fav.destination_code = arr.iata_code
""")
    fun getFavoriteFlightsWithDetails(): Flow<List<FlightDisplay>>
}