package com.research.datacollector

import android.app.ActivityManager
import android.app.usage.UsageStats
import android.app.usage.UsageStatsManager
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.location.Location
import android.location.LocationManager
import android.net.ConnectivityManager
import android.net.NetworkCapabilities
import android.net.wifi.WifiManager
import android.os.BatteryManager
import android.os.Build
import android.telephony.TelephonyManager
import android.telephony.SignalStrength
import android.util.Log
import java.util.*

/**
 * Helper class to collect all required sensor data
 */
class DataCollector(private val context: Context) {
    
    private val locationManager = context.getSystemService(Context.LOCATION_SERVICE) as LocationManager
    private val usageStatsManager = context.getSystemService(Context.USAGE_STATS_SERVICE) as UsageStatsManager
    private val batteryManager = context.getSystemService(Context.BATTERY_SERVICE) as BatteryManager
    private val connectivityManager = context.getSystemService(Context.CONNECTIVITY_SERVICE) as ConnectivityManager
    private val wifiManager = context.getSystemService(Context.WIFI_SERVICE) as WifiManager
    private val telephonyManager = context.getSystemService(Context.TELEPHONY_SERVICE) as TelephonyManager
    private val activityManager = context.getSystemService(Context.ACTIVITY_SERVICE) as ActivityManager
    
    companion object {
        private const val TAG = "DataCollector"
    }
    
    /**
     * Collect all data points and return CollectedData object
     */
    fun collectData(): CollectedData {
        val timestamp = System.currentTimeMillis()
        
        return CollectedData(
            timestamp = timestamp,
            latitude = getLocation().latitude,
            longitude = getLocation().longitude,
            foregroundApp = getForegroundApp(),
            batteryPercent = getBatteryPercentage(),
            isCharging = isBatteryCharging(),
            networkType = getNetworkType(),
            signalStrength = getSignalStrength()
        )
    }
    
    /**
     * Get current GPS location
     */
    private fun getLocation(): Location {
        return try {
            if (context.checkSelfPermission(android.Manifest.permission.ACCESS_FINE_LOCATION) == PackageManager.PERMISSION_GRANTED) {
                val lastKnownLocation = locationManager.getLastKnownLocation(LocationManager.GPS_PROVIDER)
                lastKnownLocation ?: Location("unknown").apply {
                    latitude = 0.0
                    longitude = 0.0
                }
            } else {
                Location("no_permission").apply {
                    latitude = 0.0
                    longitude = 0.0
                }
            }
        } catch (e: SecurityException) {
            Log.e(TAG, "Location permission denied", e)
            Location("error").apply {
                latitude = 0.0
                longitude = 0.0
            }
        }
    }
    
    /**
     * Get currently running foreground app
     */
    private fun getForegroundApp(): String {
        return try {
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.LOLLIPOP) {
                val time = System.currentTimeMillis()
                val usageStats = usageStatsManager.queryUsageStats(
                    UsageStatsManager.INTERVAL_DAILY,
                    time - 1000 * 60, // Last minute
                    time
                )
                
                if (usageStats.isNotEmpty()) {
                    val mostRecent = usageStats.maxByOrNull { it.lastTimeUsed }
                    mostRecent?.packageName ?: "unknown"
                } else {
                    "unknown"
                }
            } else {
                // Fallback for older Android versions
                val runningTasks = activityManager.getRunningTasks(1)
                if (runningTasks.isNotEmpty()) {
                    runningTasks[0].topActivity?.packageName ?: "unknown"
                } else {
                    "unknown"
                }
            }
        } catch (e: Exception) {
            Log.e(TAG, "Error getting foreground app", e)
            "error"
        }
    }
    
    /**
     * Get battery percentage
     */
    private fun getBatteryPercentage(): Int {
        return try {
            val batteryLevel = batteryManager.getIntProperty(BatteryManager.BATTERY_PROPERTY_CAPACITY)
            batteryLevel
        } catch (e: Exception) {
            Log.e(TAG, "Error getting battery level", e)
            0
        }
    }
    
    /**
     * Check if battery is charging
     */
    private fun isBatteryCharging(): Boolean {
        return try {
            val batteryStatus = batteryManager.getIntProperty(BatteryManager.BATTERY_PROPERTY_STATUS)
            batteryStatus == BatteryManager.BATTERY_STATUS_CHARGING || 
            batteryStatus == BatteryManager.BATTERY_STATUS_FULL
        } catch (e: Exception) {
            Log.e(TAG, "Error checking charging status", e)
            false
        }
    }
    
    /**
     * Get network type (WiFi/Mobile/None)
     */
    private fun getNetworkType(): String {
        return try {
            val network = connectivityManager.activeNetwork
            val capabilities = connectivityManager.getNetworkCapabilities(network)
            
            when {
                capabilities?.hasTransport(NetworkCapabilities.TRANSPORT_WIFI) == true -> "WiFi"
                capabilities?.hasTransport(NetworkCapabilities.TRANSPORT_CELLULAR) == true -> "Mobile"
                capabilities?.hasTransport(NetworkCapabilities.TRANSPORT_ETHERNET) == true -> "Ethernet"
                else -> "None"
            }
        } catch (e: Exception) {
            Log.e(TAG, "Error getting network type", e)
            "Unknown"
        }
    }
    
    /**
     * Get signal strength
     */
    private fun getSignalStrength(): Int {
        return try {
            val network = connectivityManager.activeNetwork
            val capabilities = connectivityManager.getNetworkCapabilities(network)
            
            when {
                capabilities?.hasTransport(NetworkCapabilities.TRANSPORT_WIFI) == true -> {
                    // WiFi signal strength
                    val wifiInfo = wifiManager.connectionInfo
                    wifiInfo.rssi
                }
                capabilities?.hasTransport(NetworkCapabilities.TRANSPORT_CELLULAR) == true -> {
                    // Mobile signal strength
                    if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
                        val signalStrength = telephonyManager.signalStrength
                        signalStrength?.level ?: 0
                    } else {
                        // Fallback for older versions
                        -1
                    }
                }
                else -> 0
            }
        } catch (e: Exception) {
            Log.e(TAG, "Error getting signal strength", e)
            0
        }
    }
    
    /**
     * Check if usage stats permission is granted
     */
    fun isUsageStatsPermissionGranted(): Boolean {
        return try {
            val time = System.currentTimeMillis()
            val usageStats = usageStatsManager.queryUsageStats(
                UsageStatsManager.INTERVAL_DAILY,
                time - 1000 * 60,
                time
            )
            usageStats.isNotEmpty()
        } catch (e: Exception) {
            false
        }
    }
}


