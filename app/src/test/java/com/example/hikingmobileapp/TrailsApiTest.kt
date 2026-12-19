package com.example.hikingmobileapp

import com.example.hikingmobileapp.data.remote.TrailsApi
import com.example.hikingmobileapp.data.remote.bboxAround
import com.example.hikingmobileapp.data.remote.toTrailDetails
import com.example.hikingmobileapp.data.remote.toTrailItems
import kotlinx.coroutines.runBlocking
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

// Teste cu internet real pentru Waymarked Trails (si unul fara internet, pentru bbox)
class TrailsApiTest {

    @Test
    fun bboxAround_isCenteredOnPoint() {
        // Pe ecuator, punctul (0, 0) trebuie sa fie exact in mijlocul patratului
        val (minX, minY, maxX, maxY) = bboxAround(0.0, 0.0, 10.0).split(",").map { it.toDouble() }
        assertEquals(0.0, minX + maxX, 0.001)
        assertEquals(0.0, minY + maxY, 0.001)
        // 10 km in fiecare parte => latimea ~20 km
        assertEquals(20_000.0, maxX - minX, 100.0)
    }

    @Test
    fun getTrailsInArea_returnsTrailsAroundBaiaMare() = runBlocking {
        val response = TrailsApi.instance.getTrailsInArea(bboxAround(47.6567, 23.5850, 25.0))

        println("Trasee in jurul Baii Mari: ${response.results.size}")
        response.results.take(3).forEach { println("  ${it.id} | ${it.name} | ${it.group} | ${it.symbolId}") }
        assertTrue(response.results.isNotEmpty())
    }

    @Test
    fun toTrailItems_onRealTrailsAroundBrasov() = runBlocking {
        val response = TrailsApi.instance.getTrailsInArea(bboxAround(45.6427, 25.5887, 25.0))
        val items = toTrailItems(response.results)

        println("Brasov: ${response.results.size} de la server, ${items.size} pastrate")
        println("  marcaje: ${items.groupingBy { it.marking }.eachCount()}")
        assertTrue(items.isNotEmpty())
    }

    @Test
    fun getTrailDetails_returnsLengthAndGeometry() = runBlocking {
        // sat Breb - Varful Gutai
        val details = TrailsApi.instance.getTrailDetails(9724838)
        val points = details.route.main.flatMap { it.ways }.sumOf { it.geometry.coordinates.size }

        println("${details.name}: ${details.route.length / 1000} km, $points puncte, ${details.itinerary}")
        assertTrue(details.route.length > 0)
        assertTrue(points > 0)
    }

    @Test
    fun toTrailDetails_startIsNearBreb() = runBlocking {
        val details = toTrailDetails(TrailsApi.instance.getTrailDetails(9724838))

        val start = details.start!!
        println("${details.name} | ${details.marking} | ${details.lengthKm} km | ${details.lines.size} linii | start ${start.latitude}, ${start.longitude}")
        // Breb e la ~47.75 N, 23.90 E; startul traseului trebuie sa fie pe aproape
        assertEquals(47.75, start.latitude, 0.1)
        assertEquals(23.90, start.longitude, 0.1)
    }
}
