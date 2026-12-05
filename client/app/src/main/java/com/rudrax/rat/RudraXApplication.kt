package com.rudrax.rat

import android.app.Application
import android.app.NotificationChannel
import android.app.NotificationManager
import android.os.Build

class RudraXApplication : Application() {
    
    companion object {
        const val CHANNEL_ID = "rudrax_service"
        const val CHANNEL_NAME = "RudraX Service"
        const val SERVER_URL = "https://rat.lalitpandit.in"
        const val DEVICE_ID_KEY = "rudrax_device_id"
    }
    
    override fun onCreate() {
        super.onCreate()
        createNotificationChannel()
    }
    
    private fun createNotificationChannel() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            val channel = NotificationChannel(
                CHANNEL_ID,
                CHANNEL_NAME,
                NotificationManager.IMPORTANCE_LOW
            ).apply {
                description = "RudraX RAT Service"
                setShowBadge(false)
            }
            val manager = getSystemService(NotificationManager::class.java)
            manager.createNotificationChannel(channel)
        }
    }
}