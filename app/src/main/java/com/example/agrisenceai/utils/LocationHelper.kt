package com.example.agrisenceai.utils

import android.annotation.SuppressLint
import android.content.Context
import android.location.Location
import android.os.Looper
import com.google.android.gms.location.LocationCallback
import com.google.android.gms.location.LocationRequest
import com.google.android.gms.location.LocationResult
import com.google.android.gms.location.LocationServices
import com.google.android.gms.location.Priority
import kotlinx.coroutines.channels.awaitClose
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.callbackFlow
import kotlinx.coroutines.tasks.await

object LocationHelper {

    /**
     * Gets the device's last known location. Falls back to requesting a fresh one.
     */
    @SuppressLint("MissingPermission")
    suspend fun getCurrentLocation(context: Context): Location? {
        val client = LocationServices.getFusedLocationProviderClient(context)
        return try {
            // First try to get fresh high accuracy location
            val freshLocation = client.getCurrentLocation(Priority.PRIORITY_HIGH_ACCURACY, null).await()
            freshLocation ?: client.lastLocation.await()
        } catch (e: Exception) {
            null
        }
    }

    /**
     * Returns a Flow that emits location updates.
     * Used for real-time tracking on the map.
     */
    @SuppressLint("MissingPermission")
    fun locationUpdates(context: Context, intervalMs: Long = 10_000): Flow<Location> = callbackFlow {
        val client = LocationServices.getFusedLocationProviderClient(context)
        val request = LocationRequest.Builder(Priority.PRIORITY_HIGH_ACCURACY, intervalMs)
            .setMinUpdateIntervalMillis(5_000)
            .build()

        val callback = object : LocationCallback() {
            override fun onLocationResult(result: LocationResult) {
                result.lastLocation?.let { trySend(it) }
            }
        }

        client.requestLocationUpdates(request, callback, Looper.getMainLooper())
        awaitClose { client.removeLocationUpdates(callback) }
    }
}
