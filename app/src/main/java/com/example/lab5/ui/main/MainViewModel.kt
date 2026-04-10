package com.example.lab5.ui.main

import android.util.Log
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.lab5.data.local.entity.Airport
import com.example.lab5.domain.model.FlightDisplay
import com.example.lab5.data.repository.AppRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.debounce
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.flow.onEach
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

class MainViewModel(
    private val repository: AppRepository
) : ViewModel() {

    companion object {
        private const val TAG = "MainViewModel"
    }

    private val _searchQuery = MutableStateFlow("")
    val searchQuery = _searchQuery.asStateFlow()

    private val _selectedAirport = MutableStateFlow<Airport?>(null)

    private val _isSearching = MutableStateFlow(false)
    val isSearching = _isSearching.asStateFlow()

    private val _isLoading = MutableStateFlow(false)
    val isLoading = _isLoading.asStateFlow()

    private val _shouldSearchAirports = MutableStateFlow(true)

    val airportSuggestions: StateFlow<List<Airport>> = _searchQuery
        .debounce(300)
        .distinctUntilChanged()
        .flatMapLatest { query ->
            if (query.isNotBlank() && _shouldSearchAirports.value) {
                Log.d(TAG, "Searching airports for: '$query'")
                _isLoading.value = true
                _isSearching.value = true
                repository.searchAirports(query)
                    .onEach { airports ->
                        Log.d(TAG, "Found ${airports.size} airports")
                        _isLoading.value = false
                    }
                    .catch { e ->
                        Log.e(TAG, "Error searching airports", e)
                        _isLoading.value = false
                        emit(emptyList())
                    }
            } else {
                Log.d(TAG, "Skipping airport search")
                _isLoading.value = false
                flowOf(emptyList())
            }
        }
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = emptyList()
        )

    val displayedFlights: StateFlow<List<FlightDisplay>> = _selectedAirport
        .flatMapLatest { airport ->
            if (airport != null) {
                Log.d(TAG, "Loading flights for: ${airport.iataCode}")
                _isLoading.value = true
                repository.getFlightsByIata(airport.iataCode)
                    .onEach { flights ->
                        Log.d(TAG, "Loaded ${flights.size} flights")
                        _isLoading.value = false
                    }
                    .catch { e ->
                        Log.e(TAG, "Error loading flights", e)
                        _isLoading.value = false
                        emit(emptyList())
                    }
            } else {
                if (_searchQuery.value.isBlank()) {
                    Log.d(TAG, "Loading favorites (no airport selected, empty query)")
                    _isLoading.value = true
                    repository.getFavoriteFlights()
                        .onEach { favorites ->
                            Log.d(TAG, "Loaded ${favorites.size} favorites")
                            _isLoading.value = false
                        }
                        .catch { e ->
                            Log.e(TAG, "Error loading favorites", e)
                            _isLoading.value = false
                            emit(emptyList())
                        }
                } else {
                    _isLoading.value = false
                    flowOf(emptyList())
                }
            }
        }
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = emptyList()
        )

    init {
        viewModelScope.launch {
            repository.getLastSearchQuery().collect { savedIata ->
                Log.d(TAG, "Restored query from DataStore: '$savedIata'")
                if (!savedIata.isNullOrBlank()) {
                    val airport = repository.getAirportByIata(savedIata)
                    if (airport != null) {
                        Log.d(TAG, "Restoring airport: ${airport.iataCode}")
                        _searchQuery.value = airport.iataCode
                        _selectedAirport.value = airport
                        _shouldSearchAirports.value = false
                        _isSearching.value = false
                    }
                } else {
                    Log.d(TAG, "No saved query, showing favorites")
                    _searchQuery.value = ""
                    _selectedAirport.value = null
                    _shouldSearchAirports.value = true
                    _isSearching.value = false
                }
            }
        }
    }

    fun onSearchQueryChanged(query: String) {
        Log.d(TAG, "onSearchQueryChanged: '$query'")
        _searchQuery.value = query

        if (query.isBlank()) {
            Log.d(TAG, "Query cleared — resetting to favorites")
            _selectedAirport.value = null
            _shouldSearchAirports.value = true
            _isSearching.value = false
            viewModelScope.launch {
                repository.clearLastSearchQuery()
            }
        } else {
            _shouldSearchAirports.value = true
            _isSearching.value = true
        }
    }

    fun onAirportSelected(airport: Airport) {
        Log.d(TAG, "Airport selected: ${airport.iataCode}")
        _searchQuery.value = airport.iataCode
        _selectedAirport.value = airport
        _shouldSearchAirports.value = false
        _isSearching.value = false
        _isLoading.value = false

        viewModelScope.launch {
            repository.saveLastSearchQuery(airport.iataCode)
        }
    }

    fun toggleFavorite(flight: FlightDisplay) {
        viewModelScope.launch {
            Log.d(TAG, "Toggling favorite: ${flight.departureCode} -> ${flight.arrivalCode}")
            repository.toggleFavorite(
                departureCode = flight.departureCode,
                arrivalCode = flight.arrivalCode
            )
        }
    }
}