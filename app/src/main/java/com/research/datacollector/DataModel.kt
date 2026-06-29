package com.research.datacollector

import java.text.SimpleDateFormat
import java.util.*

/**
 * Data model for collected research information
 */
data class CollectedData(
    val timestamp: Long,
    var latitude: Double,
    var longitude: Double,
    val foregroundApp: String,
    val batteryPercent: Int,
    val isCharging: Boolean,
    val networkType: String,
    val signalStrength: Int
) {
    /**
     * Convert to CSV format
     */
    fun toCsvLine(): String {
        val dateFormat = SimpleDateFormat("yyyy-MM-dd HH:mm:ss", Locale.getDefault())
        val formattedTime = dateFormat.format(Date(timestamp))
        
        return "$formattedTime,$latitude,$longitude,\"$foregroundApp\",$batteryPercent,$isCharging,$networkType,$signalStrength"
    }
    
    /**
     * Convert to JSON format
     */
    fun toJson(): String {
        val dateFormat = SimpleDateFormat("yyyy-MM-dd HH:mm:ss", Locale.getDefault())
        val formattedTime = dateFormat.format(Date(timestamp))
        
        return """
            {
                "timestamp": "$formattedTime",
                "latitude": $latitude,
                "longitude": $longitude,
                "foregroundApp": "$foregroundApp",
                "batteryPercent": $batteryPercent,
                "isCharging": $isCharging,
                "networkType": "$networkType",
                "signalStrength": $signalStrength
            }
        """.trimIndent()
    }
    
    companion object {
        /**
         * CSV header for the data
         */
        fun getCsvHeader(): String {
            return "Timestamp,Latitude,Longitude,ForegroundApp,BatteryPercent,IsCharging,NetworkType,SignalStrength"
        }
    }
}


