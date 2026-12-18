package com.example.hikingmobileapp.data

import com.example.hikingmobileapp.model.Trail

object TrailRepository {
    // shortcut: coordonate aproximative ale zonei (de verificat in Google Maps), inlocuite de cele din Overpass
    private val trails = listOf(
        Trail(1, "Varful Ignis", 8.0, "Banda rosie", "Ignis", "Descriere traseu...", 47.75, 23.71),
        Trail(2, "Creasta Cocosului", 6.0, "Punct albastru", "Gutai", "Descriere traseu...", 47.70, 23.87),
        Trail(3, "Varful Gutai", 8.0, "Cruce galbena", "Gutai", "Descriere traseu...", 47.70, 23.87),
        Trail(4, "Babele - Sfinxul - Varful Omu", 6.0, "Banda galbena", "Bucegi", "Descriere traseu...", 45.41, 25.46),
        Trail(5, "Pietrele Doamnei", 5.0, "Cruce albastra", "Rarau", "Descriere traseu...", 47.45, 25.57),
        Trail(6, "Cascada Cailor", 4.0, "Triunghi rosu", "Rodnei", "Descriere traseu...", 47.60, 24.83),
    )

    fun getAll(): List<Trail> = trails

    fun getById(id: Int): Trail? = trails.find {it.id == id}
}