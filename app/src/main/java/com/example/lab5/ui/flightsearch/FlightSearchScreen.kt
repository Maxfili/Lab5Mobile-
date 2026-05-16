package com.example.lab5.ui.flightsearch

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Mic
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.Star
import androidx.compose.material.icons.outlined.StarOutline
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TextField
import androidx.compose.material3.TextFieldDefaults
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.lab5.R
import com.example.lab5.domain.model.Airport
import com.example.lab5.domain.model.FavoriteFlight
import com.example.lab5.domain.model.Flight
import com.example.lab5.ui.theme.FavoriteStar

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun FlightSearchScreen(
    uiState: FlightSearchUiState,
    onQueryChanged: (String) -> Unit,
    onSearchRequested: () -> Unit,
    onAirportSelected: (Airport) -> Unit,
    onFavoriteToggle: (Flight) -> Unit,
    onFavoriteRemoved: (FavoriteFlight) -> Unit,
    modifier: Modifier = Modifier
) {
    val focusManager = LocalFocusManager.current

    Scaffold(
        modifier = modifier.fillMaxSize(),
        containerColor = MaterialTheme.colorScheme.background,
        topBar = {
            TopAppBar(
                title = {
                    Text(
                        text = stringResource(R.string.app_name),
                        color = MaterialTheme.colorScheme.onPrimary
                    )
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = MaterialTheme.colorScheme.primary,
                    titleContentColor = MaterialTheme.colorScheme.onPrimary
                )
            )
        }
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .padding(horizontal = 16.dp, vertical = 12.dp)
        ) {
            SearchField(
                value = uiState.query,
                onValueChange = onQueryChanged,
                onSearch = {
                    focusManager.clearFocus()
                    onSearchRequested()
                }
            )

            Spacer(modifier = Modifier.height(14.dp))

            uiState.errorMessage?.let { message ->
                ErrorBanner(message = message)
                Spacer(modifier = Modifier.height(12.dp))
            }

            when {
                uiState.isRestoring -> {
                    EmptyState(text = stringResource(R.string.loading_message))
                }

                uiState.showSuggestions -> {
                    SuggestionContent(
                        query = uiState.query,
                        suggestions = uiState.suggestions,
                        onAirportSelected = {
                            focusManager.clearFocus()
                            onAirportSelected(it)
                        }
                    )
                }

                uiState.showFlights -> {
                    FlightsContent(
                        departureCode = uiState.selectedAirportCode.orEmpty(),
                        flights = uiState.flights,
                        onFavoriteToggle = onFavoriteToggle
                    )
                }

                else -> {
                    FavoriteRoutesContent(
                        favoriteFlights = uiState.favoriteFlights,
                        onFavoriteRemoved = onFavoriteRemoved
                    )
                }
            }
        }
    }
}

@Composable
private fun SearchField(
    value: String,
    onValueChange: (String) -> Unit,
    onSearch: () -> Unit
) {
    TextField(
        value = value,
        onValueChange = onValueChange,
        modifier = Modifier.fillMaxWidth(),
        placeholder = {
            Text(text = stringResource(R.string.search_placeholder))
        },
        singleLine = true,
        shape = RoundedCornerShape(28.dp),
        leadingIcon = {
            Icon(
                imageVector = Icons.Default.Search,
                contentDescription = stringResource(R.string.search_description)
            )
        },
        trailingIcon = {
            Icon(
                imageVector = Icons.Default.Mic,
                contentDescription = stringResource(R.string.microphone_description)
            )
        },
        keyboardOptions = KeyboardOptions(imeAction = ImeAction.Search),
        keyboardActions = KeyboardActions(onSearch = { onSearch() }),
        colors = TextFieldDefaults.colors(
            focusedContainerColor = MaterialTheme.colorScheme.secondaryContainer,
            unfocusedContainerColor = MaterialTheme.colorScheme.secondaryContainer,
            disabledContainerColor = MaterialTheme.colorScheme.secondaryContainer,
            focusedIndicatorColor = MaterialTheme.colorScheme.secondaryContainer,
            unfocusedIndicatorColor = MaterialTheme.colorScheme.secondaryContainer,
            disabledIndicatorColor = MaterialTheme.colorScheme.secondaryContainer
        )
    )
}

@Composable
private fun SuggestionContent(
    query: String,
    suggestions: List<Airport>,
    onAirportSelected: (Airport) -> Unit
) {
    if (suggestions.isEmpty()) {
        EmptyState(text = stringResource(R.string.no_airports_found, query))
        return
    }

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        verticalArrangement = Arrangement.spacedBy(2.dp),
        contentPadding = PaddingValues(bottom = 24.dp)
    ) {
        items(suggestions, key = { it.id }) { airport ->
            AirportSuggestionRow(
                airport = airport,
                onClick = { onAirportSelected(airport) }
            )
        }
    }
}

@Composable
private fun FlightsContent(
    departureCode: String,
    flights: List<Flight>,
    onFavoriteToggle: (Flight) -> Unit
) {
    Column(modifier = Modifier.fillMaxSize()) {
        SectionTitle(text = stringResource(R.string.flights_from, departureCode))
        Spacer(modifier = Modifier.height(12.dp))

        if (flights.isEmpty()) {
            EmptyState(text = stringResource(R.string.no_flights, departureCode))
            return
        }

        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            verticalArrangement = Arrangement.spacedBy(12.dp),
            contentPadding = PaddingValues(bottom = 24.dp)
        ) {
            items(flights, key = { it.id }) { flight ->
                FlightCard(
                    flight = flight,
                    onFavoriteToggle = { onFavoriteToggle(flight) }
                )
            }
        }
    }
}

@Composable
private fun FavoriteRoutesContent(
    favoriteFlights: List<FavoriteFlight>,
    onFavoriteRemoved: (FavoriteFlight) -> Unit
) {
    Column(modifier = Modifier.fillMaxSize()) {
        SectionTitle(text = stringResource(R.string.favorite_routes))
        Spacer(modifier = Modifier.height(12.dp))

        if (favoriteFlights.isEmpty()) {
            EmptyState(text = stringResource(R.string.no_favorites))
            return
        }

        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            verticalArrangement = Arrangement.spacedBy(12.dp),
            contentPadding = PaddingValues(bottom = 24.dp)
        ) {
            items(favoriteFlights, key = { it.id }) { favoriteFlight ->
                FavoriteRouteCard(
                    favoriteFlight = favoriteFlight,
                    onFavoriteRemoved = { onFavoriteRemoved(favoriteFlight) }
                )
            }
        }
    }
}

@Composable
private fun AirportSuggestionRow(
    airport: Airport,
    onClick: () -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick)
            .padding(vertical = 6.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(
            text = airport.iataCode,
            fontWeight = FontWeight.Bold,
            fontSize = 18.sp
        )
        Spacer(modifier = Modifier.width(12.dp))
        Text(
            text = airport.name,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis
        )
    }
}

@Composable
private fun FlightCard(
    flight: Flight,
    onFavoriteToggle: () -> Unit
) {
    RouteCard(
        departureCode = flight.departureCode,
        departureName = flight.departureName,
        arrivalCode = flight.arrivalCode,
        arrivalName = flight.arrivalName,
        isFavorite = flight.isFavorite,
        onFavoriteClick = onFavoriteToggle
    )
}

@Composable
private fun FavoriteRouteCard(
    favoriteFlight: FavoriteFlight,
    onFavoriteRemoved: () -> Unit
) {
    RouteCard(
        departureCode = favoriteFlight.departureCode,
        departureName = favoriteFlight.departureName,
        arrivalCode = favoriteFlight.destinationCode,
        arrivalName = favoriteFlight.destinationName,
        isFavorite = true,
        onFavoriteClick = onFavoriteRemoved
    )
}

@Composable
private fun RouteCard(
    departureCode: String,
    departureName: String,
    arrivalCode: String,
    arrivalName: String,
    isFavorite: Boolean,
    onFavoriteClick: () -> Unit
) {
    Card(
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.surfaceContainerHigh
        )
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                RouteInfoBlock(
                    label = stringResource(R.string.depart_label),
                    airportCode = departureCode,
                    airportName = departureName
                )
                RouteInfoBlock(
                    label = stringResource(R.string.arrive_label),
                    airportCode = arrivalCode,
                    airportName = arrivalName
                )
            }

            IconButton(onClick = onFavoriteClick) {
                if (isFavorite) {
                    Icon(
                        imageVector = Icons.Default.Star,
                        contentDescription = stringResource(R.string.remove_favorite),
                        tint = FavoriteStar,
                        modifier = Modifier.size(28.dp)
                    )
                } else {
                    Icon(
                        imageVector = Icons.Outlined.StarOutline,
                        contentDescription = stringResource(R.string.add_favorite),
                        tint = MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.size(28.dp)
                    )
                }
            }
        }
    }
}

@Composable
private fun RouteInfoBlock(
    label: String,
    airportCode: String,
    airportName: String
) {
    Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
        Text(
            text = label,
            style = MaterialTheme.typography.labelSmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
        Row(verticalAlignment = Alignment.CenterVertically) {
            Text(
                text = airportCode,
                style = MaterialTheme.typography.bodyLarge,
                fontWeight = FontWeight.Bold
            )
            Spacer(modifier = Modifier.width(8.dp))
            Text(
                text = airportName,
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis
            )
        }
    }
}

@Composable
private fun SectionTitle(text: String) {
    Text(
        text = text,
        style = MaterialTheme.typography.titleMedium,
        fontWeight = FontWeight.SemiBold
    )
}

@Composable
private fun ErrorBanner(message: String) {
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .background(
                color = MaterialTheme.colorScheme.errorContainer,
                shape = RoundedCornerShape(12.dp)
            )
            .padding(horizontal = 14.dp, vertical = 10.dp)
    ) {
        Text(
            text = message,
            color = MaterialTheme.colorScheme.onErrorContainer,
            style = MaterialTheme.typography.bodyMedium
        )
    }
}

@Composable
private fun EmptyState(text: String) {
    Box(
        modifier = Modifier.fillMaxSize(),
        contentAlignment = Alignment.TopStart
    ) {
        Text(
            text = text,
            style = MaterialTheme.typography.bodyLarge,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
    }
}
