package com.example.lab5.ui.flightsearch

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.example.lab5.domain.model.Airport
import com.example.lab5.domain.model.FavoriteFlight
import com.example.lab5.domain.model.Flight
import com.example.lab5.domain.repository.FlightSearchRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.debounce
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.FlowPreview

@OptIn(FlowPreview::class, ExperimentalCoroutinesApi::class)
class FlightSearchViewModel(
    private val repository: FlightSearchRepository
) : ViewModel() {
    private val query = MutableStateFlow("")
    private val selectedAirport = MutableStateFlow<Airport?>(null)
    private val errorMessage = MutableStateFlow<String?>(null)
    private val isRestoring = MutableStateFlow(true)

    private val suggestions: StateFlow<List<Airport>> = query
        .debounce(250)
        .flatMapLatest { searchQuery ->
            if (searchQuery.isBlank()) {
                flowOf(emptyList())
            } else {
                repository.searchAirports(searchQuery)
            }
        }
        .catch { throwable ->
            errorMessage.value = buildDatabaseErrorMessage(throwable)
            emit(emptyList())
        }
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5_000),
            initialValue = emptyList()
        )

    private val flights: StateFlow<List<Flight>> = selectedAirport
        .flatMapLatest { airport ->
            if (airport == null) {
                flowOf(emptyList())
            } else {
                repository.getFlightsFromAirport(airport.iataCode)
            }
        }
        .catch { throwable ->
            errorMessage.value = buildDatabaseErrorMessage(throwable)
            emit(emptyList())
        }
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5_000),
            initialValue = emptyList()
        )

    private val favoriteFlights: StateFlow<List<FavoriteFlight>> = repository.getFavoriteFlights()
        .catch { throwable ->
            errorMessage.value = buildDatabaseErrorMessage(throwable)
            emit(emptyList())
        }
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5_000),
            initialValue = emptyList()
        )

    private val baseState = combine(
        query,
        selectedAirport,
        errorMessage,
        isRestoring
    ) { queryText, airport, error, restoring ->
        BaseUiState(
            query = queryText,
            selectedAirport = airport,
            errorMessage = error,
            isRestoring = restoring
        )
    }

    val uiState: StateFlow<FlightSearchUiState> = combine(
        baseState,
        suggestions,
        flights,
        favoriteFlights
    ) { base, suggestions, flights, favorites ->
        FlightSearchUiState(
            query = base.query,
            selectedAirportCode = base.selectedAirport?.iataCode,
            suggestions = if (base.selectedAirport == null) suggestions else emptyList(),
            flights = if (base.selectedAirport == null) emptyList() else flights,
            favoriteFlights = favorites,
            errorMessage = base.errorMessage,
            isRestoring = base.isRestoring
        )
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5_000),
        initialValue = FlightSearchUiState()
    )

    init {
        restoreLastSearch()
    }

    fun onQueryChanged(newQuery: String) {
        query.value = newQuery
        errorMessage.value = null

        val currentSelection = selectedAirport.value?.iataCode.orEmpty()
        if (!newQuery.equals(currentSelection, ignoreCase = true)) {
            selectedAirport.value = null
        }

        if (newQuery.isBlank()) {
            viewModelScope.launch {
                repository.clearSavedAirportCode()
            }
        }
    }

    fun onSearchRequested() {
        val trimmedQuery = query.value.trim()
        if (trimmedQuery.isBlank()) {
            selectedAirport.value = null
            errorMessage.value = null
            return
        }

        viewModelScope.launch {
            runCatching {
                repository.resolveAirport(trimmedQuery)
            }.onSuccess { airport ->
                if (airport == null) {
                    errorMessage.value = "Choose an airport from suggestions or refine your query."
                } else {
                    selectAirport(airport)
                }
            }.onFailure { throwable ->
                errorMessage.value = buildDatabaseErrorMessage(throwable)
            }
        }
    }

    fun onAirportSelected(airport: Airport) {
        viewModelScope.launch {
            selectAirport(airport)
        }
    }

    fun onFavoriteToggle(flight: Flight) {
        viewModelScope.launch {
            runCatching {
                repository.setFavoriteStatus(
                    departureCode = flight.departureCode,
                    destinationCode = flight.arrivalCode,
                    isFavorite = !flight.isFavorite
                )
            }.onFailure { throwable ->
                errorMessage.value = buildDatabaseErrorMessage(throwable)
            }
        }
    }

    fun onFavoriteRemoved(favoriteFlight: FavoriteFlight) {
        viewModelScope.launch {
            runCatching {
                repository.setFavoriteStatus(
                    departureCode = favoriteFlight.departureCode,
                    destinationCode = favoriteFlight.destinationCode,
                    isFavorite = false
                )
            }.onFailure { throwable ->
                errorMessage.value = buildDatabaseErrorMessage(throwable)
            }
        }
    }

    private fun restoreLastSearch() {
        viewModelScope.launch {
            runCatching {
                repository.observeSavedAirportCode().first()
            }.onSuccess { savedAirportCode ->
                if (savedAirportCode.isNotBlank()) {
                    val restoredAirport = repository.getAirportByCode(savedAirportCode)
                    if (restoredAirport != null) {
                        query.value = restoredAirport.iataCode
                        selectedAirport.value = restoredAirport
                    } else {
                        repository.clearSavedAirportCode()
                    }
                }
            }.onFailure { throwable ->
                errorMessage.value = buildDatabaseErrorMessage(throwable)
            }

            isRestoring.value = false
        }
    }

    private suspend fun selectAirport(airport: Airport) {
        query.value = airport.iataCode
        selectedAirport.value = airport
        errorMessage.value = null
        repository.saveAirportCode(airport.iataCode)
    }

    private fun buildDatabaseErrorMessage(throwable: Throwable): String {
        return throwable.message?.takeIf { it.isNotBlank() }
            ?.let { "Unable to read local data: $it" }
            ?: "Unable to read local data."
    }

    companion object {
        fun factory(repository: FlightSearchRepository): ViewModelProvider.Factory {
            return object : ViewModelProvider.Factory {
                @Suppress("UNCHECKED_CAST")
                override fun <T : ViewModel> create(modelClass: Class<T>): T {
                    return FlightSearchViewModel(repository) as T
                }
            }
        }
    }
}

private data class BaseUiState(
    val query: String,
    val selectedAirport: Airport?,
    val errorMessage: String?,
    val isRestoring: Boolean
)
