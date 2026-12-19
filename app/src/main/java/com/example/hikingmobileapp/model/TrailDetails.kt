package com.example.hikingmobileapp.model

import org.osmdroid.util.GeoPoint

// Tot ce afisam in ecranul de detaliu, venit de la API dupa id-ul traseului
data class TrailDetails(
    val id: Int,
    val name: String,
    val marking: String,
    val lengthKm: Double,
    val description: String?,
    // Punctele principale, ex. ["Sat Breb", "Varful Gutai"]
    val itinerary: List<String>,
    // Forma traseului: o linie de puncte pentru fiecare bucata de poteca (bucatile nu sunt lipite intre ele).
    // Primul punct al primei linii e startul. Lista e goala daca serverul nu trimite puncte.
    val lines: List<List<GeoPoint>>
) {
    val start: GeoPoint? get() = lines.firstOrNull()?.firstOrNull()
}
