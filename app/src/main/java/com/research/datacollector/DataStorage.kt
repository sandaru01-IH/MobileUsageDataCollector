package com.research.datacollector

import android.content.Context
import android.os.Environment
import android.util.Log
import com.google.gson.Gson
import com.google.gson.reflect.TypeToken
import java.io.File
import java.io.FileWriter
import java.text.SimpleDateFormat
import java.util.*

/**
 * Handles local storage and export of collected data
 */
class DataStorage(private val context: Context) {
    
    private val gson = Gson()
    private val dataList = mutableListOf<CollectedData>()
    private val dateFormat = SimpleDateFormat("yyyyMMdd_HHmmss", Locale.getDefault())
    
    companion object {
        private const val TAG = "DataStorage"
        private const val DATA_FILE_NAME = "research_data.json"
    }
    
    /**
     * Add new data point to collection
     */
    fun addData(data: CollectedData) {
        synchronized(dataList) {
            dataList.add(data)
            Log.d(TAG, "Added data point. Total: ${dataList.size}")
        }
    }
    
    /**
     * Get current data count
     */
    fun getDataCount(): Int {
        return synchronized(dataList) { dataList.size }
    }
    
    /**
     * Save data to internal storage
     */
    fun saveToInternalStorage() {
        try {
            val file = File(context.filesDir, DATA_FILE_NAME)
            val json = gson.toJson(dataList)
            file.writeText(json)
            Log.d(TAG, "Data saved to internal storage: ${file.absolutePath}")
        } catch (e: Exception) {
            Log.e(TAG, "Error saving to internal storage", e)
        }
    }
    
    /**
     * Load data from internal storage
     */
    fun loadFromInternalStorage() {
        try {
            val file = File(context.filesDir, DATA_FILE_NAME)
            if (file.exists()) {
                val json = file.readText()
                val type = object : TypeToken<List<CollectedData>>() {}.type
                val loadedData = gson.fromJson<List<CollectedData>>(json, type)
                synchronized(dataList) {
                    dataList.clear()
                    dataList.addAll(loadedData)
                }
                Log.d(TAG, "Loaded ${dataList.size} data points from storage")
            }
        } catch (e: Exception) {
            Log.e(TAG, "Error loading from internal storage", e)
        }
    }
    
    /**
     * Export data as CSV file
     */
    fun exportAsCsv(): String? {
        return try {
            val timestamp = dateFormat.format(Date())
            val fileName = "research_data_$timestamp.csv"
            val file = File(getExportDirectory(), fileName)
            
            FileWriter(file).use { writer ->
                // Write header
                writer.write(CollectedData.getCsvHeader())
                writer.write("\n")
                
                // Write data
                synchronized(dataList) {
                    dataList.forEach { data ->
                        writer.write(data.toCsvLine())
                        writer.write("\n")
                    }
                }
            }
            
            Log.d(TAG, "CSV exported to: ${file.absolutePath}")
            file.absolutePath
        } catch (e: Exception) {
            Log.e(TAG, "Error exporting CSV", e)
            null
        }
    }
    
    /**
     * Export data as JSON file
     */
    fun exportAsJson(): String? {
        return try {
            val timestamp = dateFormat.format(Date())
            val fileName = "research_data_$timestamp.json"
            val file = File(getExportDirectory(), fileName)
            
            val json = gson.toJson(dataList)
            file.writeText(json)
            
            Log.d(TAG, "JSON exported to: ${file.absolutePath}")
            file.absolutePath
        } catch (e: Exception) {
            Log.e(TAG, "Error exporting JSON", e)
            null
        }
    }
    
    /**
     * Get export directory (Downloads folder)
     */
    private fun getExportDirectory(): File {
        val downloadsDir = Environment.getExternalStoragePublicDirectory(Environment.DIRECTORY_DOWNLOADS)
        val appDir = File(downloadsDir, "ResearchDataCollector")
        
        if (!appDir.exists()) {
            appDir.mkdirs()
        }
        
        return appDir
    }
    
    /**
     * Clear all collected data
     */
    fun clearData() {
        synchronized(dataList) {
            dataList.clear()
        }
        Log.d(TAG, "Data cleared")
    }
    
    /**
     * Get data summary for display
     */
    fun getDataSummary(): String {
        val count = getDataCount()
        return if (count > 0) {
            val firstData = dataList.firstOrNull()
            val lastData = dataList.lastOrNull()
            "Collected $count data points\n" +
            "First: ${firstData?.let { formatTimestamp(it.timestamp) }}\n" +
            "Last: ${lastData?.let { formatTimestamp(it.timestamp) }}"
        } else {
            "No data collected yet"
        }
    }
    
    private fun formatTimestamp(timestamp: Long): String {
        val formatter = SimpleDateFormat("MM-dd HH:mm", Locale.getDefault())
        return formatter.format(Date(timestamp))
    }
}
