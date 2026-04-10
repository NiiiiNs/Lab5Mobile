package com.example.lab5.ui.main

import android.content.Context
import android.os.Bundle
import android.text.Editable
import android.text.TextWatcher
import android.view.View
import android.widget.EditText
import android.widget.ProgressBar
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.datastore.preferences.preferencesDataStore
import androidx.lifecycle.lifecycleScope
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.example.lab5.R
import com.example.lab5.data.local.database.AppDatabase
import com.example.lab5.data.repository.AppRepository
import com.example.lab5.ui.adapter.AirportAdapter
import com.example.lab5.ui.adapter.FlightAdapter
import kotlinx.coroutines.launch

private val Context.dataStore by preferencesDataStore(name = "flight_settings")

class MainActivity : AppCompatActivity() {

    private lateinit var viewModel: MainViewModel

    private lateinit var searchInput: EditText
    private lateinit var recyclerView: RecyclerView
    private lateinit var progressBar: ProgressBar
    private lateinit var emptyView: View

    private lateinit var airportAdapter: AirportAdapter
    private lateinit var flightAdapter: FlightAdapter

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContentView(R.layout.activity_main)

        initViews()
        initViewModel()
        initAdapters()
        setupSearchWatcher()
        observeViewModel()
    }

    private fun initViews() {
        searchInput = findViewById(R.id.searchInput)
        recyclerView = findViewById(R.id.recyclerView)
        progressBar = findViewById(R.id.progressBar)
        emptyView = findViewById(R.id.emptyView)

        recyclerView.layoutManager = LinearLayoutManager(this)
    }

    private fun initViewModel() {
        val database = AppDatabase.getInstance(this)

        val repository = AppRepository(
            airportDao = database.airportDao(),
            flightDao = database.flightDao(),
            favoriteDao = database.favoriteDao(),
            dataStore = dataStore
        )

        viewModel = MainViewModel(repository)
    }

    private fun initAdapters() {
        airportAdapter = AirportAdapter { airport ->
            viewModel.onAirportSelected(airport)
        }

        flightAdapter = FlightAdapter { flight ->
            viewModel.toggleFavorite(flight)
        }
    }

    private fun setupSearchWatcher() {
        searchInput.addTextChangedListener(object : TextWatcher {
            override fun beforeTextChanged(s: CharSequence?, start: Int, count: Int, after: Int) {}

            override fun onTextChanged(s: CharSequence?, start: Int, before: Int, count: Int) {
                val query = s?.toString() ?: ""
                viewModel.onSearchQueryChanged(query)
            }

            override fun afterTextChanged(s: Editable?) {}
        })
    }

    private fun observeViewModel() {
        lifecycleScope.launch {
            viewModel.isLoading.collect { isLoading ->
                progressBar.visibility = if (isLoading) View.VISIBLE else View.GONE
            }
        }

        lifecycleScope.launch {
            viewModel.isSearching.collect { isSearching ->
                if (isSearching) {
                    recyclerView.adapter = airportAdapter
                }
            }
        }

        lifecycleScope.launch {
            viewModel.airportSuggestions.collect { airports ->
                if (viewModel.isSearching.value) {
                    if (airports.isEmpty()) {
                        emptyView.visibility = View.VISIBLE
                        recyclerView.visibility = View.GONE
                    } else {
                        emptyView.visibility = View.GONE
                        recyclerView.visibility = View.VISIBLE
                        airportAdapter.update(airports)
                    }
                }
            }
        }

        lifecycleScope.launch {
            viewModel.displayedFlights.collect { flights ->
                if (!viewModel.isSearching.value) {
                    recyclerView.adapter = flightAdapter

                    if (flights.isEmpty()) {
                        emptyView.visibility = View.VISIBLE
                        recyclerView.visibility = View.GONE
                    } else {
                        emptyView.visibility = View.GONE
                        recyclerView.visibility = View.VISIBLE
                        flightAdapter.update(flights)
                    }
                }
            }
        }

        lifecycleScope.launch {
            viewModel.searchQuery.collect { query ->
                if (searchInput.text.toString() != query) {
                    searchInput.setText(query)
                    searchInput.setSelection(query.length)
                }
            }
        }
    }
}