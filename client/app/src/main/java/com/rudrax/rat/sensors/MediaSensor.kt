package com.rudrax.rat.sensors

import android.content.Context
import android.provider.MediaStore
import com.rudrax.rat.network.ApiClient
import kotlinx.coroutines.*

class MediaSensor(private val context: Context, private val apiClient: ApiClient) {
    
    private val scope = CoroutineScope(Dispatchers.IO)
    private var isRunning = false
    
    fun start() {
        isRunning = true
        scope.launch {
            while (isActive && isRunning) {
                syncMedia()
                delay(1800000) // Sync every 30 minutes
            }
        }
    }
    
    fun stop() {
        isRunning = false
        scope.cancel()
    }
    
    private suspend fun syncMedia() = withContext(Dispatchers.IO) {
        try {
            // Photos
            val photoCursor = context.contentResolver.query(
                MediaStore.Images.Media.EXTERNAL_CONTENT_URI,
                arrayOf(
                    MediaStore.Images.Media._ID,
                    MediaStore.Images.Media.DISPLAY_NAME,
                    MediaStore.Images.Media.MIME_TYPE,
                    MediaStore.Images.Media.SIZE,
                    MediaStore.Images.Media.DATE_ADDED
                ),
                null,
                null,
                MediaStore.Images.Media.DATE_ADDED + " DESC"
            )
            
            var photoCount = 0
            photoCursor?.use {
                photoCount = it.count
            }
            
            // Videos
            val videoCursor = context.contentResolver.query(
                MediaStore.Video.Media.EXTERNAL_CONTENT_URI,
                arrayOf(MediaStore.Video.Media._ID),
                null,
                null,
                null
            )
            
            var videoCount = 0
            videoCursor?.use {
                videoCount = it.count
            }
            
            android.util.Log.d("MediaSensor", "Found $photoCount photos, $videoCount videos")
            
        } catch (e: Exception) {
            android.util.Log.e("MediaSensor", "Error syncing media", e)
        }
    }
}