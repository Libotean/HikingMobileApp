package com.example.hikingmobileapp.model

// Un traseu din lista primita de la API pentru o zona (lungimea si descrierea vin abia in detaliu)
data class TrailItem(
    val id: Int,
    val name: String,
    val marking: String
)
