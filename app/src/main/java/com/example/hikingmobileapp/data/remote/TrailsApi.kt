package com.example.hikingmobileapp.data.remote

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable
import kotlinx.serialization.json.Json
import okhttp3.MediaType.Companion.toMediaType
import retrofit2.Retrofit
import retrofit2.converter.kotlinx.serialization.asConverterFactory
import retrofit2.http.GET
import retrofit2.http.Headers
import retrofit2.http.Path
import retrofit2.http.Query
import kotlin.math.PI
import kotlin.math.atan
import kotlin.math.cos
import kotlin.math.exp
import kotlin.math.ln
import kotlin.math.tan

// Lista de trasee dintr-o zona: doar id, nume, tip si marcaj
@Serializable
data class TrailListResponse(
    val results: List<TrailSummary>
)

@Serializable
data class TrailSummary(
    val id: Int,
    val name: String? = null,
    // LOC = local, REG = regional, NAT = national, INT = international (sute/mii de km)
    val group: String? = null,
    @SerialName("symbol_id") val symbolId: String? = null
)

// Detaliile unui traseu
@Serializable
data class TrailDetailsResponse(
    val id: Int,
    val name: String? = null,
    @SerialName("symbol_id") val symbolId: String? = null,
    val description: String? = null,
    val itinerary: List<String> = emptyList(),
    val route: RouteInfo
)

// Lungimea in metri si bucatile de poteca ale traseului
@Serializable
data class RouteInfo(
    val length: Double,
    val main: List<RouteSection> = emptyList()
)

@Serializable
data class RouteSection(
    val ways: List<RouteWay> = emptyList()
)

@Serializable
data class RouteWay(
    val geometry: Geometry
)

// Punctele unei bucati de poteca, ca perechi [x, y] in coordonatele hartilor web (EPSG:3857)
@Serializable
data class Geometry(
    val coordinates: List<List<Double>>
)

interface TrailsApi {

    // Serverele OpenStreetMap refuza cererile fara un nume propriu de aplicatie
    @Headers("User-Agent: HikingMobileApp/1.0")
    @GET("api/v1/list/by_area")
    suspend fun getTrailsInArea(
        @Query("bbox") bbox: String,
        @Query("limit") limit: Int = 100
    ): TrailListResponse

    @Headers("User-Agent: HikingMobileApp/1.0")
    @GET("api/v1/details/relation/{id}")
    suspend fun getTrailDetails(
        @Path("id") id: Int
    ): TrailDetailsResponse

    companion object {
        private val json = Json { ignoreUnknownKeys = true }

        val instance: TrailsApi = Retrofit.Builder()
            .baseUrl("https://hiking.waymarkedtrails.org/")
            .addConverterFactory(json.asConverterFactory("application/json".toMediaType()))
            .build()
            .create(TrailsApi::class.java)
    }
}

// Raza Pamantului folosita de hartile web (EPSG:3857), in metri
private const val EARTH_RADIUS_M = 6378137.0

// Patratul (bbox) din jurul unui punct, in formatul cerut de server: "minX,minY,maxX,maxY" in metri EPSG:3857
fun bboxAround(lat: Double, lon: Double, radiusKm: Double): String {
    // 1 grad de latitudine are ~111 km; un grad de longitudine se micsoreaza spre poli
    val dLat = radiusKm / 111.0
    val dLon = radiusKm / (111.0 * cos(lat * PI / 180))

    val minX = lonToX(lon - dLon)
    val maxX = lonToX(lon + dLon)
    val minY = latToY(lat - dLat)
    val maxY = latToY(lat + dLat)
    return "$minX,$minY,$maxX,$maxY"
}

private fun lonToX(lon: Double): Double = lon * PI / 180 * EARTH_RADIUS_M

private fun latToY(lat: Double): Double = ln(tan(PI / 4 + lat * PI / 360)) * EARTH_RADIUS_M

// Invers: din metri EPSG:3857 (punctele traseului) inapoi in grade, pentru vreme si harta
fun xToLon(x: Double): Double = x / EARTH_RADIUS_M * 180 / PI

fun yToLat(y: Double): Double = (2 * atan(exp(y / EARTH_RADIUS_M)) - PI / 2) * 180 / PI
