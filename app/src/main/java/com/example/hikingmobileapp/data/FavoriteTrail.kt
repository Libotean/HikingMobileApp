package com.example.hikingmobileapp.data

import androidx.room.Entity
import androidx.room.PrimaryKey

// Tinem si numele si marcajul: lista se schimba dupa oras, deci favoritul trebuie sa se descurce singur
@Entity(tableName = "favorite_trails")
data class FavoriteTrail(
    @PrimaryKey val trailId: Int,
    val name: String,
    val marking: String
)
