package com.example.hikingmobileapp.data.remote

import com.example.hikingmobileapp.model.TrailDetails
import com.example.hikingmobileapp.model.TrailItem
import org.osmdroid.util.GeoPoint

// Transformarea raspunsului de la Waymarked Trails in traseele afisate de aplicatie

// Pastram doar traseele locale si regionale; cele nationale/internationale au sute sau mii de km
fun toTrailItems(results: List<TrailSummary>): List<TrailItem> =
    results
        .filter { it.group == "LOC" || it.group == "REG" }
        .map { TrailItem(it.id, it.name ?: "Traseu fara nume", markingFromSymbol(it.symbolId)) }

fun toTrailDetails(response: TrailDetailsResponse): TrailDetails {
    // Fiecare bucata de poteca devine o linie; punctele vin in metri EPSG:3857 [x, y] si le trecem in grade
    val lines = response.route.main
        .flatMap { it.ways }
        .map { way -> way.geometry.coordinates.map { GeoPoint(yToLat(it[1]), xToLon(it[0])) } }

    return TrailDetails(
        id = response.id,
        name = response.name ?: "Traseu fara nume",
        marking = markingFromSymbol(response.symbolId),
        lengthKm = response.route.length / 1000,
        description = response.description,
        itinerary = response.itinerary,
        lines = lines
    )
}

private val shapes = mapOf(
    "stripe" to "Banda",
    "cross" to "Cruce",
    "triangle" to "Triunghi",
    "dot" to "Punct",
    "circle" to "Cerc"
)

// Banda si cruce sunt feminine ("banda rosie"); restul sunt masculine/neutre ("triunghi rosu")
private val feminineShapes = setOf("stripe", "cross")

// culoare -> (forma feminina, forma masculina)
private val colors = mapOf(
    "red" to ("rosie" to "rosu"),
    "blue" to ("albastra" to "albastru"),
    "yellow" to ("galbena" to "galben"),
    "green" to ("verde" to "verde")
)

// "osmc_LOC_white_stripe_red" sau "osmc_LOC_white_red-triangle" -> "Banda rosie" / "Triunghi rosu"
fun markingFromSymbol(symbolId: String?): String {
    // Primele 3 bucati sunt "osmc", tipul traseului si culoarea fundalului; dupa ele vin forma si culoarea
    val parts = symbolId?.split("_", "-")?.drop(3) ?: return "Marcaj necunoscut"
    val shape = parts.firstOrNull { it in shapes } ?: return "Marcaj necunoscut"
    val color = parts.firstOrNull { it in colors } ?: return shapes.getValue(shape)

    val (feminine, masculine) = colors.getValue(color)
    val colorName = if (shape in feminineShapes) feminine else masculine
    return "${shapes.getValue(shape)} $colorName"
}
