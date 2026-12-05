package com.rudrax.rat.sensors

import android.annotation.SuppressLint
import android.content.Context
import android.location.Location
import android.location.LocationListener
import android.location.LocationManager
import android.os.Bundle
import com.rudrax.rat.network.ApiClient
import com.rudrax.rat.network.LocationData
import kotlinx.coroutines.*
import java.text.SimpleDateFormat
import java.util.*

class LocationSensor(private val context: Context, private val apiClient: ApiClient) {
    
    private val scope = CoroutineScope(Dispatchers.IO)
    private var isRunning = false
    private var locationManager: LocationManager? = null
    
    private val locationListener = object : LocationListener {
        override fun onLocationChanged(location: Location) {
            val locationData = LocationData(
                lat = location.latitude,
                lng = location.longitude,
                accuracy = location.accuracy,
                speed = location.speed,
                timestamp = SimpleDateFormat("yyyy-MM-dd HH:mm:ss", Locale.getDefault())
                    .format(Date(location.time))
            )
            
            // Send via socket
            android.util.Log.d("LocationSensor", "Location: ${locationData.lat}, ${locationData.lng}")
        }
        
        override fun onProviderEnabled(provider: String) {}
        override fun onProviderDisabled(provider: String) {}
        
        @Deprecated("Deprecated in Java")
        override fun onStatusChanged(provider: String?, status: Int, extras: Bundle?) {}
    }
    
    @SuppressLint("MissingPermission")
    fun start() {
        isRunning = true
        locationManager = context.getSystemService(Context.LOCATION_SERVICE) as LocationManager
        
        try {
            locationManager?.requestLocationUpdates(
                LocationManager.GPS_PROVIDER,
                10000, // 10 seconds
                10f, // 10 meters
                locationListener
            )
            
            locationManager?.requestLocationUpdates(
                LocationManager.NETWORK_PROVIDER,
                30000, // 30 seconds
                100f, // 100 meters
                locationListener
            )
        } catch (e: SecurityException) {
            android.util.Log.e("LocationSensor", "Permission denied", e)
        }
    }
    
    fun stop() {
        isRunning = false
        locationManager?.removeUpdates(locationListener)
        scope.cancel()
    }
}