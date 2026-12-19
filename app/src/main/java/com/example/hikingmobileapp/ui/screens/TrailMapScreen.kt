package com.example.hikingmobileapp.ui.screens

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.example.hikingmobileapp.R
import com.example.hikingmobileapp.ui.components.TrailMap
import com.example.hikingmobileapp.ui.theme.HikingMobileAppTheme
import org.osmdroid.util.GeoPoint

// Harta traseului pe tot ecranul: aici se poate muta si face zoom
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun TrailMapScreen(
    lines: List<List<GeoPoint>>,
    hasLocationPermission: Boolean,
    onBack: () -> Unit,
    modifier: Modifier = Modifier
) {
    Column(modifier = modifier.fillMaxSize()) {
        TopAppBar(
            title = { Text(stringResource(R.string.trail_map)) },
            navigationIcon = {
                IconButton(onClick = onBack) {
                    Icon(
                        painter = painterResource(R.drawable.ic_arrow_back),
                        contentDescription = stringResource(R.string.back)
                    )
                }
            },
            // Scaffold-ul din MainActivity lasa deja loc pentru bara de stare
            windowInsets = WindowInsets(0)
        )

        // Fara permisiune harta merge, dar fara pozitia ta: spunem de ce lipseste
        if (!hasLocationPermission) {
            Text(
                text = stringResource(R.string.map_no_location_permission),
                modifier = Modifier.padding(16.dp)
            )
        }

        TrailMap(
            lines = lines,
            interactive = true,
            modifier = Modifier.fillMaxSize()
        )
    }
}

@Preview(showBackground = true)
@Composable
fun TrailMapScreenPreview() {
    HikingMobileAppTheme {
        TrailMapScreen(
            lines = listOf(listOf(GeoPoint(47.74, 23.90), GeoPoint(47.75, 23.92))),
            hasLocationPermission = true,
            onBack = {}
        )
    }
}

@Preview(showBackground = true)
@Composable
fun TrailMapScreenNoPermissionPreview() {
    HikingMobileAppTheme {
        TrailMapScreen(
            lines = listOf(listOf(GeoPoint(47.74, 23.90), GeoPoint(47.75, 23.92))),
            hasLocationPermission = false,
            onBack = {}
        )
    }
}
