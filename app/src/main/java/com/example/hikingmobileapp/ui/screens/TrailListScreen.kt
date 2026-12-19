package com.example.hikingmobileapp.ui.screens

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.Button
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ExposedDropdownMenuAnchorType
import androidx.compose.material3.ExposedDropdownMenuBox
import androidx.compose.material3.ExposedDropdownMenuDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.example.hikingmobileapp.R
import com.example.hikingmobileapp.data.Cities
import com.example.hikingmobileapp.model.City
import com.example.hikingmobileapp.model.TrailItem
import com.example.hikingmobileapp.ui.TrailListUiState
import com.example.hikingmobileapp.ui.components.TrailCard
import com.example.hikingmobileapp.ui.theme.HikingMobileAppTheme

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun TrailListScreen(
    cities: List<City>,
    selectedCity: City,
    onCitySelected: (City) -> Unit,
    onNearMeClick: () -> Unit,
    searchQuery: String,
    onSearchQueryChange: (String) -> Unit,
    state: TrailListUiState,
    onRetry: () -> Unit,
    onTrailClick: (Int) -> Unit,
    onFavoritesClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Column(modifier = modifier.fillMaxSize()) {
        TopAppBar(
            title = { Text(stringResource(R.string.trails_title)) },
            actions = {
                IconButton(onClick = onFavoritesClick) {
                    Icon(
                        painter = painterResource(R.drawable.ic_favorite),
                        contentDescription = stringResource(R.string.favorites_title)
                    )
                }
            },
            // Scaffold-ul din MainActivity lasa deja loc pentru bara de stare
            windowInsets = WindowInsets(0)
        )

        CityDropdown(
            cities = cities,
            selectedCity = selectedCity,
            onCitySelected = onCitySelected,
            modifier = Modifier.padding(horizontal = 16.dp, vertical = 8.dp)
        )

        // Aceeasi cautare ca la oras, dar in jurul pozitiei telefonului
        OutlinedButton(
            onClick = onNearMeClick,
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp)
        ) {
            Text(stringResource(R.string.near_me))
        }

        // Cautare dupa nume in traseele orasului ales; filtrarea o face ViewModel-ul
        OutlinedTextField(
            value = searchQuery,
            onValueChange = onSearchQueryChange,
            label = { Text(stringResource(R.string.search_trail)) },
            singleLine = true,
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp)
        )

        when (state) {
            TrailListUiState.Loading -> CenteredMessage {
                Text(stringResource(R.string.trails_loading))
            }

            TrailListUiState.Error -> CenteredMessage {
                Text(stringResource(R.string.trails_error))
                Spacer(modifier = Modifier.height(8.dp))
                Button(onClick = onRetry) {
                    Text(stringResource(R.string.retry))
                }
            }

            TrailListUiState.NoLocation -> CenteredMessage {
                Text(
                    text = stringResource(R.string.no_location),
                    modifier = Modifier.padding(horizontal = 24.dp)
                )
            }

            is TrailListUiState.Success ->
                if (state.trails.isEmpty()) {
                    CenteredMessage { Text(stringResource(R.string.no_trails)) }
                } else {
                    LazyColumn {
                        items(state.trails, key = { it.id }) { trail ->
                            TrailCard(
                                name = trail.name,
                                marking = trail.marking,
                                onClick = { onTrailClick(trail.id) }
                            )
                        }
                    }
                }
        }
    }
}

// Meniul cu orase. Orasul ales vine din ViewModel; aici se tine minte doar daca meniul e deschis
@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun CityDropdown(
    cities: List<City>,
    selectedCity: City,
    onCitySelected: (City) -> Unit,
    modifier: Modifier = Modifier
) {
    var expanded by remember { mutableStateOf(false) }

    ExposedDropdownMenuBox(
        expanded = expanded,
        onExpandedChange = { expanded = it },
        modifier = modifier
    ) {
        OutlinedTextField(
            value = selectedCity.name,
            onValueChange = {},
            readOnly = true,
            label = { Text(stringResource(R.string.city_label)) },
            trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = expanded) },
            modifier = Modifier
                .menuAnchor(ExposedDropdownMenuAnchorType.PrimaryNotEditable)
                .fillMaxWidth()
        )
        ExposedDropdownMenu(
            expanded = expanded,
            onDismissRequest = { expanded = false }
        ) {
            cities.forEach { city ->
                DropdownMenuItem(
                    text = { Text(city.name) },
                    onClick = {
                        onCitySelected(city)
                        expanded = false
                    }
                )
            }
        }
    }
}

// Pune mesajele (si butonul) in mijlocul ecranului
@Composable
private fun CenteredMessage(content: @Composable () -> Unit) {
    Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            content()
        }
    }
}

@Composable
private fun TrailListPreview(state: TrailListUiState) {
    HikingMobileAppTheme {
        TrailListScreen(
            cities = Cities.all,
            selectedCity = Cities.all.first(),
            onCitySelected = {},
            onNearMeClick = {},
            searchQuery = "",
            onSearchQueryChange = {},
            state = state,
            onRetry = {},
            onTrailClick = {},
            onFavoritesClick = {}
        )
    }
}

@Preview(showBackground = true)
@Composable
fun TrailListLoadingPreview() {
    TrailListPreview(TrailListUiState.Loading)
}

@Preview(showBackground = true)
@Composable
fun TrailListErrorPreview() {
    TrailListPreview(TrailListUiState.Error)
}

@Preview(showBackground = true)
@Composable
fun TrailListNoLocationPreview() {
    TrailListPreview(TrailListUiState.NoLocation)
}

@Preview(showBackground = true)
@Composable
fun TrailListEmptyPreview() {
    TrailListPreview(TrailListUiState.Success(emptyList()))
}

@Preview(showBackground = true)
@Composable
fun TrailListSuccessPreview() {
    TrailListPreview(
        TrailListUiState.Success(
            listOf(
                TrailItem(1, "Varful Ignis", "Banda rosie"),
                TrailItem(2, "Creasta Cocosului", "Punct albastru"),
                TrailItem(3, "Varful Gutai", "Cruce galbena")
            )
        )
    )
}
