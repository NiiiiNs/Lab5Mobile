package com.example.lab5.data.repository

import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.stringPreferencesKey
import com.example.lab5.data.local.dao.AirportDao
import com.example.lab5.data.local.dao.FavoriteDao
import com.example.lab5.data.local.dao.FlightDao
import com.example.lab5.data.local.entity.Airport
import com.example.lab5.data.local.entity.FavoriteFlight
import com.example.lab5.domain.model.FlightDisplay
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.firstOrNull
import kotlinx.coroutines.flow.map

class AppRepository(
    private val airportDao: AirportDao,
    private val flightDao: FlightDao,
    private val favoriteDao: FavoriteDao,
    private val dataStore: DataStore<Preferences>
) {

    companion object {
        private val LAST_SEARCH_KEY = stringPreferencesKey("last_search_iata")
    }

    fun searchAirports(query: String): Flow<List<Airport>> =
        airportDao.searchAirports(query)

    suspend fun getAirportByIata(iataCode: String): Airport? {
        return airportDao.getByIataCode(iataCode).firstOrNull()
    }

    fun getFlightsByIata(iataCode: String): Flow<List<FlightDisplay>> =
        flightDao.getFlightsFromAirport(iataCode)

    fun getFavoriteFlights(): Flow<List<FlightDisplay>> =
        favoriteDao.getFavoriteFlightsWithDetails()

    suspend fun toggleFavorite(departureCode: String, arrivalCode: String) {
        val existing = favoriteDao.getFavorite(departureCode, arrivalCode)
        if (existing == null) {
            val allFavorites = favoriteDao.getAll().firstOrNull() ?: emptyList()
            val newId = (allFavorites.maxOfOrNull { it.id } ?: 0) + 1
            favoriteDao.insert(FavoriteFlight(newId, departureCode, arrivalCode))
        } else {
            favoriteDao.deleteByCodes(departureCode, arrivalCode)
        }
    }

    suspend fun saveLastSearchQuery(iataCode: String) {
        dataStore.edit { preferences ->
            preferences[LAST_SEARCH_KEY] = iataCode
        }
    }

    fun getLastSearchQuery(): Flow<String?> =
        dataStore.data.map { preferences ->
            preferences[LAST_SEARCH_KEY]
        }

    suspend fun clearLastSearchQuery() {
        dataStore.edit { preferences ->
            preferences.remove(LAST_SEARCH_KEY)
        }
    }
}