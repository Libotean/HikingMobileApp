package com.example.hikingmobileapp.ui.components

import android.Manifest
import android.content.Context
import android.content.pm.PackageManager
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clipToBounds
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.platform.LocalInspectionMode
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.viewinterop.AndroidView
import androidx.core.content.ContextCompat
import com.example.hikingmobileapp.R
import com.example.hikingmobileapp.ui.theme.HikingMobileAppTheme
import org.osmdroid.config.Configuration
import org.osmdroid.tileprovider.tilesource.TileSourcePolicy
import org.osmdroid.tileprovider.tilesource.XYTileSource
import org.osmdroid.util.BoundingBox
import org.osmdroid.util.GeoPoint
import org.osmdroid.views.CustomZoomButtonsController
import org.osmdroid.views.MapView
import org.osmdroid.views.overlay.CopyrightOverlay
import org.osmdroid.views.overlay.Marker
import org.osmdroid.views.overlay.Polyline
import org.osmdroid.views.overlay.mylocation.GpsMyLocationProvider
import org.osmdroid.views.overlay.mylocation.MyLocationNewOverlay

// Harta OpenStreetMap (osmdroid) cu traseul desenat, marker la start si pozitia ta (daca avem permisiunea)
@Composable
fun TrailMap(
    lines: List<List<GeoPoint>>,
    modifier: Modifier = Modifier,
    // true = harta pe tot ecranul: o poti muta si face zoom; false = harta mica din detaliu, doar de privit
    interactive: Boolean = false,
    onClick: () -> Unit = {}
) {
    // In Preview-ul din Android Studio nu se descarca harti: aratam doar un dreptunghi
    if (LocalInspectionMode.current) {
        Box(modifier.background(MaterialTheme.colorScheme.surfaceVariant))
        return
    }

    val lineColor = MaterialTheme.colorScheme.primary.toArgb()
    val description = stringResource(R.string.trail_map)

    // clipToBounds: MapView deseneaza si in afara locului sau (peste texte si vreme); taiem ce iese
    Box(modifier.clipToBounds()) {
        // MapView e un View clasic Android; AndroidView il pune intr-un ecran Compose
        AndroidView(
            factory = { context -> createMapView(context, lines, lineColor, interactive) },
            // Cand ecranul dispare, oprim descarcarea hartilor si locatia
            onRelease = { it.onDetach() },
            modifier = Modifier.matchParentSize()
        )
        // Strat transparent peste harta mica: atingerile nu ajung la ea, deci pagina se deruleaza normal,
        // iar o apasare deschide harta pe tot ecranul (clickable nu opreste derularea)
        if (!interactive) {
            Box(
                Modifier
                    .matchParentSize()
                    .clickable(onClick = onClick)
                    .semantics { contentDescription = description }
            )
        }
    }
}

// La fel ca TileSourceFactory.MAPNIK, dar fara FLAG_USER_AGENT_NORMALIZED: cu el, osmdroid trimite numele
// pachetului (com.example.hikingmobileapp) in loc de numele nostru, iar OSM blocheaza "com.example"
private val osmTiles = XYTileSource(
    // Nume propriu: hartile salvate deja sub "Mapnik" sunt imaginile "Access blocked"
    "OpenStreetMap", 0, 19, 256, ".png",
    arrayOf("https://tile.openstreetmap.org/"),
    "© OpenStreetMap contributors",
    TileSourcePolicy(
        2, // cel mult 2 descarcari deodata, ca la MAPNIK
        TileSourcePolicy.FLAG_NO_BULK or TileSourcePolicy.FLAG_NO_PREVENTIVE or TileSourcePolicy.FLAG_USER_AGENT_MEANINGFUL
    )
)

private fun createMapView(context: Context, lines: List<List<GeoPoint>>, lineColor: Int, interactive: Boolean): MapView {
    // Setarile osmdroid se pastreaza in memoria aplicatiei (folder propriu pentru hartile descarcate)
    Configuration.getInstance().load(context, context.getSharedPreferences("osmdroid", Context.MODE_PRIVATE))
    // Serverele OpenStreetMap blocheaza hartile cerute fara un nume propriu de aplicatie
    Configuration.getInstance().userAgentValue = "HikingMobileApp/1.0"

    val map = MapView(context)
    map.setTileSource(osmTiles)
    map.zoomController.setVisibility(CustomZoomButtonsController.Visibility.NEVER)
    // Zoom cu doua degete, doar pe harta mare
    map.setMultiTouchControls(interactive)
    // Regulile OSM cer sa apara pe harta "© OpenStreetMap contributors"
    map.overlays.add(CopyrightOverlay(context))

    // O linie pe harta pentru fiecare bucata de poteca
    for (line in lines) {
        val polyline = Polyline(map)
        polyline.setPoints(line)
        polyline.outlinePaint.color = lineColor
        polyline.outlinePaint.strokeWidth = 8f
        map.overlays.add(polyline)
    }

    val start = lines.firstOrNull()?.firstOrNull()
    if (start != null) {
        val marker = Marker(map)
        marker.position = start
        marker.setAnchor(Marker.ANCHOR_CENTER, Marker.ANCHOR_BOTTOM)
        map.overlays.add(marker)
    }

    // Pozitia ta apare doar daca permisiunea a fost data deja (la "In jurul meu")
    val hasPermission = ContextCompat.checkSelfPermission(
        context, Manifest.permission.ACCESS_COARSE_LOCATION
    ) == PackageManager.PERMISSION_GRANTED
    if (hasPermission) {
        val myLocation = MyLocationNewOverlay(GpsMyLocationProvider(context), map)
        myLocation.enableMyLocation()
        map.overlays.add(myLocation)
    }

    // Zoom-ul ca tot traseul sa incapa se poate face abia cand harta are dimensiune pe ecran
    val points = lines.flatten()
    if (points.isNotEmpty()) {
        map.addOnFirstLayoutListener { _, _, _, _, _ ->
            map.zoomToBoundingBox(BoundingBox.fromGeoPointsSafe(points), false, 64)
        }
    }
    return map
}

@Preview(showBackground = true)
@Composable
fun TrailMapPreview() {
    HikingMobileAppTheme {
        TrailMap(
            lines = listOf(listOf(GeoPoint(47.74, 23.90), GeoPoint(47.75, 23.92))),
            modifier = Modifier
                .fillMaxWidth()
                .height(220.dp)
        )
    }
}
