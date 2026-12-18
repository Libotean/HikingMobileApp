package com.example.hikingmobileapp

import com.example.hikingmobileapp.data.remote.WeatherApi
import kotlinx.coroutines.runBlocking
import org.junit.Assert.assertTrue
import org.junit.Test

// Test cu internet real: verifica daca apelul la Open-Meteo merge si JSON-ul se parseaza.
class WeatherApiTest {

    @Test
    fun getCurrentWeather_returnsTemperature() = runBlocking {
        // Varful Ignis, aproximativ
        val response = WeatherApi.instance.getCurrentWeather(latitude = 47.72, longitude = 23.68)

        println("Temperatura: ${response.current.temperature} °C, vânt: ${response.current.windSpeed} km/h, cod: ${response.current.weatherCode}")
        assertTrue(response.current.temperature in -50.0..50.0)
    }
}
