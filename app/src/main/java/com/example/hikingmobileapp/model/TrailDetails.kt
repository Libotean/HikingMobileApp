package com.example.hikingmobileapp.model

// Tot ce afisam in ecranul de detaliu, venit de la API dupa id-ul traseului
data class TrailDetails(
    val id: Int,
    val name: String,
    val marking: String,
    val lengthKm: Double,
    val description: String?,
    // Punctele principale, ex. ["Sat Breb", "Varful Gutai"]
    val itinerary: List<String>,
    // Startul traseului, pentru vreme; null daca serverul nu trimite puncte
    val startLat: Double?,
    val startLon: Double?
)
