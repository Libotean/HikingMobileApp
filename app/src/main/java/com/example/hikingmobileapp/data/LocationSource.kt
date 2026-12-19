package com.example.hikingmobileapp.data

import android.Manifest
import android.content.Context
import android.content.pm.PackageManager
import android.location.Location
import android.location.LocationManager
import android.os.CancellationSignal
import androidx.core.content.ContextCompat
import androidx.core.location.LocationManagerCompat
import kotlinx.coroutines.suspendCancellableCoroutine
import kotlin.coroutines.resume

// Afla pozitia curenta a telefonului cu LocationManager din Android (fara Google Play Services)
class LocationSource(private val context: Context) {

    // Intoarce pozitia, sau null daca nu avem permisiune, locatia e oprita sau nu s-a gasit nimic
    suspend fun getCurrentLocation(): Location? {
        val hasPermission = ContextCompat.checkSelfPermission(
            context, Manifest.permission.ACCESS_COARSE_LOCATION
        ) == PackageManager.PERMISSION_GRANTED
        if (!hasPermission) return null

        val manager = context.getSystemService(LocationManager::class.java)
        // Reteaua (Wi-Fi, antene) raspunde repede si in interior; GPS-ul e rezerva
        val provider = when {
            manager.isProviderEnabled(LocationManager.NETWORK_PROVIDER) -> LocationManager.NETWORK_PROVIDER
            manager.isProviderEnabled(LocationManager.GPS_PROVIDER) -> LocationManager.GPS_PROVIDER
            else -> return null
        }

        return try {
            // Android raspunde printr-un callback; il transformam intr-o functie suspend
            suspendCancellableCoroutine { continuation ->
                val signal = CancellationSignal()
                continuation.invokeOnCancellation { signal.cancel() }
                LocationManagerCompat.getCurrentLocation(
                    manager, provider, signal, ContextCompat.getMainExecutor(context)
                ) { location -> continuation.resume(location) }
            }
        } catch (e: SecurityException) {
            // permisiunea a fost retrasa intre timp
            null
        }
    }
}
