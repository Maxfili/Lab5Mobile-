package com.example.lab5

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.runtime.getValue
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.ViewModelProvider
import com.example.lab5.data.AppContainer
import com.example.lab5.ui.flightsearch.FlightSearchScreen
import com.example.lab5.ui.flightsearch.FlightSearchViewModel
import com.example.lab5.ui.theme.Lab5Theme

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        val repository = AppContainer.provideRepository(applicationContext)
        val flightSearchViewModel = ViewModelProvider(
            this,
            FlightSearchViewModel.factory(repository)
        )[FlightSearchViewModel::class.java]

        setContent {
            Lab5Theme(darkTheme = false, dynamicColor = false) {
                val uiState by flightSearchViewModel.uiState.collectAsStateWithLifecycle()

                FlightSearchScreen(
                    uiState = uiState,
                    onQueryChanged = flightSearchViewModel::onQueryChanged,
                    onSearchRequested = flightSearchViewModel::onSearchRequested,
                    onAirportSelected = flightSearchViewModel::onAirportSelected,
                    onFavoriteToggle = flightSearchViewModel::onFavoriteToggle,
                    onFavoriteRemoved = flightSearchViewModel::onFavoriteRemoved
                )
            }
        }
    }
}
