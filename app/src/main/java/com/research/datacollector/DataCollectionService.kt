package com.research.datacollector

import android.app.Notification
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.app.Service
import android.content.Intent
import android.os.Binder
import android.os.Build
import android.os.Handler
import android.os.IBinder
import android.os.Looper
import android.util.Log
import androidx.core.app.NotificationCompat
import com.google.android.gms.location.LocationServices
import com.google.android.gms.location.Priority
import com.google.android.gms.tasks.CancellationTokenSource


/**
 * Foreground service for continuous data collection
 */
class DataCollectionService : Service() {
    
    private val binder = LocalBinder()
    private var isCollecting = false
    private lateinit var dataCollector: DataCollector
    private lateinit var dataStorage: DataStorage
    private val handler = Handler(Looper.getMainLooper())
    private var collectionRunnable: Runnable? = null
    
    companion object {
        private const val TAG = "DataCollectionService"
        private const val NOTIFICATION_ID = 1
        private const val CHANNEL_ID = "data_collection_channel"
        private const val COLLECTION_INTERVAL = 60 * 1000L // 1 minute
    }
    
    inner class LocalBinder : Binder() {
        fun getService(): DataCollectionService = this@DataCollectionService
    }
    
    override fun onBind(intent: Intent): IBinder = binder
    
    override fun onCreate() {
        super.onCreate()
        dataCollector = DataCollector(this)
        dataStorage = DataStorage(this)
        dataStorage.loadFromInternalStorage()
        createNotificationChannel()
    }
    
    override fun onStartCommand(intent: Intent?, flags: Int, startId: Int): Int {
        when (intent?.action) {
            "START_COLLECTION" -> startCollection()
            "STOP_COLLECTION" -> stopCollection()
        }
        return START_STICKY
    }
    
    /**
     * Start data collection
     */
    fun startCollection() {
        if (isCollecting) return
        
        isCollecting = true
        startForeground(NOTIFICATION_ID, createNotification())
        
        collectionRunnable = object : Runnable {
            override fun run() {
                if (isCollecting) {
                    try {
                        val fusedClient = LocationServices.getFusedLocationProviderClient(this@DataCollectionService)

                        fusedClient.getCurrentLocation(
                            Priority.PRIORITY_HIGH_ACCURACY,
                            CancellationTokenSource().token
                        ).addOnSuccessListener { location ->
                            val data = dataCollector.collectData()

                            if (location != null) {
                                data.latitude = location.latitude
                                data.longitude = location.longitude
                            } else {
                                data.latitude = 0.0
                                data.longitude = 0.0
                                Log.w(TAG, "Location unavailable, using 0.0,0.0")
                            }

                            dataStorage.addData(data)
                            dataStorage.saveToInternalStorage()
                            Log.d(TAG, "Collected data: ${data.foregroundApp} at ${data.latitude}, ${data.longitude}")
                        }

                        handler.postDelayed(this, COLLECTION_INTERVAL)
                    } catch (e: Exception) {
                        Log.e(TAG, "Error during data collection", e)
                        // Continue collection even if one attempt fails
                        handler.postDelayed(this, COLLECTION_INTERVAL)
                    }
                }
            }
        }
        
        handler.post(collectionRunnable!!)
        Log.d(TAG, "Data collection started")
    }
    
    /**
     * Stop data collection
     */
    fun stopCollection() {
        isCollecting = false
        collectionRunnable?.let { handler.removeCallbacks(it) }
        dataStorage.saveToInternalStorage()
        stopForeground(true)
        stopSelf()
        Log.d(TAG, "Data collection stopped")
    }
    
    /**
     * Check if currently collecting
     */
    fun isCollecting(): Boolean = isCollecting
    
    /**
     * Get data storage instance
     */
    fun getDataStorage(): DataStorage = dataStorage
    
    /**
     * Create notification channel for Android 8.0+
     */
    private fun createNotificationChannel() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            val channel = NotificationChannel(
                CHANNEL_ID,
                "Data Collection Service",
                NotificationManager.IMPORTANCE_LOW
            ).apply {
                description = "Notification for background data collection"
                setShowBadge(false)
            }
            
            val notificationManager = getSystemService(NotificationManager::class.java)
            notificationManager.createNotificationChannel(channel)
        }
    }
    
    /**
     * Create foreground service notification
     */
    private fun createNotification(): Notification {
        val intent = Intent(this, MainActivity::class.java)
        val pendingIntent = PendingIntent.getActivity(
            this, 0, intent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )
        
        return NotificationCompat.Builder(this, CHANNEL_ID)
            .setContentTitle("Research Data Collection")
            .setContentText("Collecting data every minute...")
            .setSmallIcon(android.R.drawable.ic_menu_mylocation)
            .setContentIntent(pendingIntent)
            .setOngoing(true)
            .setPriority(NotificationCompat.PRIORITY_LOW)
            .setCategory(NotificationCompat.CATEGORY_SERVICE)
            .build()
    }
    
    override fun onDestroy() {
        super.onDestroy()
        stopCollection()
    }
}


