package com.research.datacollector

import android.Manifest
import android.app.usage.UsageStatsManager
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.net.Uri
import android.os.Build
import android.os.Bundle
import android.provider.Settings
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.core.app.ActivityCompat
import androidx.core.content.ContextCompat
import com.research.datacollector.databinding.ActivityMainBinding
import com.google.android.gms.location.LocationRequest
import com.google.android.gms.location.LocationServices
import com.google.android.gms.location.LocationSettingsRequest
import com.google.android.gms.common.api.ResolvableApiException

class MainActivity : AppCompatActivity() {
    
    private lateinit var binding: ActivityMainBinding
    private lateinit var dataCollectionService: DataCollectionService
    private var isServiceBound = false
    
    companion object {
        private const val LOCATION_PERMISSION_REQUEST = 1001
        private const val NOTIFICATION_PERMISSION_REQUEST = 1002
    }
    
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityMainBinding.inflate(layoutInflater)
        setContentView(binding.root)
        
        setupUI()
        checkPermissions()
    }
    
    private fun setupUI() {
        binding.btnStartCollection.setOnClickListener {
            if (checkAllPermissions()) {
                startDataCollection()
            } else {
                requestPermissions()
            }
        }
        
        binding.btnStopCollection.setOnClickListener {
            stopDataCollection()
        }
        
        binding.btnExportCsv.setOnClickListener {
            exportData("CSV")
        }
        
        binding.btnExportJson.setOnClickListener {
            exportData("JSON")
        }
        
        binding.btnClearData.setOnClickListener {
            clearData()
        }
        
        binding.btnUsageStatsSettings.setOnClickListener {
            openUsageStatsSettings()
        }
        
        updateUI()
    }
    
    private fun startDataCollection() {
        val intent = Intent(this, DataCollectionService::class.java).apply {
            action = "START_COLLECTION"
        }
        startService(intent)
        
        // Bind to service to get updates
        bindService(intent, serviceConnection, Context.BIND_AUTO_CREATE)
        
        Toast.makeText(this, "Data collection started", Toast.LENGTH_SHORT).show()
        updateUI()
    }
    
    private fun stopDataCollection() {
        val intent = Intent(this, DataCollectionService::class.java).apply {
            action = "STOP_COLLECTION"
        }
        startService(intent)
        
        if (isServiceBound) {
            unbindService(serviceConnection)
            isServiceBound = false
        }
        
        Toast.makeText(this, "Data collection stopped", Toast.LENGTH_SHORT).show()
        updateUI()
    }
    
    private fun exportData(format: String) {
        if (!isServiceBound) {
            Toast.makeText(this, "Service not connected", Toast.LENGTH_SHORT).show()
            return
        }
        
        val filePath = if (format == "CSV") {
            dataCollectionService.getDataStorage().exportAsCsv()
        } else {
            dataCollectionService.getDataStorage().exportAsJson()
        }
        
        if (filePath != null) {
            Toast.makeText(this, "$format file exported to: $filePath", Toast.LENGTH_LONG).show()
        } else {
            Toast.makeText(this, "Export failed", Toast.LENGTH_SHORT).show()
        }
    }
    
    private fun clearData() {
        if (!isServiceBound) {
            Toast.makeText(this, "Service not connected", Toast.LENGTH_SHORT).show()
            return
        }
        
        dataCollectionService.getDataStorage().clearData()
        Toast.makeText(this, "Data cleared", Toast.LENGTH_SHORT).show()
        updateUI()
    }
    
    private fun openUsageStatsSettings() {
        val intent = Intent(Settings.ACTION_USAGE_ACCESS_SETTINGS)
        startActivity(intent)
        Toast.makeText(this, "Please enable 'Research Data Collector' in the list", Toast.LENGTH_LONG).show()
    }
    
    private fun updateUI() {
        if (isServiceBound) {
            val isCollecting = dataCollectionService.isCollecting()
            val dataCount = dataCollectionService.getDataStorage().getDataCount()
            val summary = dataCollectionService.getDataStorage().getDataSummary()
            
            binding.btnStartCollection.isEnabled = !isCollecting
            binding.btnStopCollection.isEnabled = isCollecting
            binding.tvStatus.text = if (isCollecting) "Collecting data..." else "Stopped"
            binding.tvDataCount.text = "Data points: $dataCount"
            binding.tvDataSummary.text = summary
        } else {
            binding.btnStartCollection.isEnabled = true
            binding.btnStopCollection.isEnabled = false
            binding.tvStatus.text = "Service not connected"
            binding.tvDataCount.text = "Data points: 0"
            binding.tvDataSummary.text = "No data available"
        }
    }
    
    private val serviceConnection = object : android.content.ServiceConnection {
        override fun onServiceConnected(name: android.content.ComponentName?, service: android.os.IBinder?) {
            val binder = service as DataCollectionService.LocalBinder
            dataCollectionService = binder.getService()
            isServiceBound = true
            updateUI()
        }
        
        override fun onServiceDisconnected(name: android.content.ComponentName?) {
            isServiceBound = false
            updateUI()
        }
    }
    
    private fun checkAllPermissions(): Boolean {
        val locationPermission = ContextCompat.checkSelfPermission(
            this, Manifest.permission.ACCESS_FINE_LOCATION
        ) == PackageManager.PERMISSION_GRANTED
        
        val notificationPermission = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            ContextCompat.checkSelfPermission(
                this, Manifest.permission.POST_NOTIFICATIONS
            ) == PackageManager.PERMISSION_GRANTED
        } else {
            true
        }
        
        val usageStatsPermission = checkUsageStatsPermission()
        
        return locationPermission && notificationPermission && usageStatsPermission
    }
    
    private fun checkUsageStatsPermission(): Boolean {
        val usageStatsManager = getSystemService(Context.USAGE_STATS_SERVICE) as UsageStatsManager
        val time = System.currentTimeMillis()
        val usageStats = usageStatsManager.queryUsageStats(
            UsageStatsManager.INTERVAL_DAILY,
            time - 1000 * 60,
            time
        )
        return usageStats.isNotEmpty()
    }
    
    private fun checkPermissions() {
        if (!checkAllPermissions()) {
            requestPermissions()
        }
    }

    private fun requestPermissions() {
        val permissionsToRequest = mutableListOf<String>()

        // Fine & coarse location
        if (ContextCompat.checkSelfPermission(
                this, Manifest.permission.ACCESS_FINE_LOCATION
            ) != PackageManager.PERMISSION_GRANTED) {
            permissionsToRequest.add(Manifest.permission.ACCESS_FINE_LOCATION)
            permissionsToRequest.add(Manifest.permission.ACCESS_COARSE_LOCATION)
        }

        // Background location (Android 10+)
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q &&
            ContextCompat.checkSelfPermission(
                this, Manifest.permission.ACCESS_BACKGROUND_LOCATION
            ) != PackageManager.PERMISSION_GRANTED) {
            permissionsToRequest.add(Manifest.permission.ACCESS_BACKGROUND_LOCATION)
        }

        // Notifications
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU &&
            ContextCompat.checkSelfPermission(
                this, Manifest.permission.POST_NOTIFICATIONS
            ) != PackageManager.PERMISSION_GRANTED) {
            permissionsToRequest.add(Manifest.permission.POST_NOTIFICATIONS)
        }

        if (permissionsToRequest.isNotEmpty()) {
            ActivityCompat.requestPermissions(
                this,
                permissionsToRequest.toTypedArray(),
                LOCATION_PERMISSION_REQUEST
            )
        }

        // Prompt user to enable GPS if disabled
        val locationRequest = LocationRequest.Builder(10000)
            .setPriority(com.google.android.gms.location.Priority.PRIORITY_HIGH_ACCURACY)
            .build()
        val builder = LocationSettingsRequest.Builder()
            .addLocationRequest(locationRequest)
        val client = LocationServices.getSettingsClient(this)
        val task = client.checkLocationSettings(builder.build())

        task.addOnFailureListener { exception ->
            if (exception is ResolvableApiException) {
                try {
                    exception.startResolutionForResult(this, 2001)
                } catch (_: Exception) { }
            }
        }

        if (!checkUsageStatsPermission()) {
            Toast.makeText(
                this,
                "Please grant Usage Access permission in Settings",
                Toast.LENGTH_LONG
            ).show()
        }
    }

    override fun onRequestPermissionsResult(
        requestCode: Int,
        permissions: Array<out String>,
        grantResults: IntArray
    ) {
        super.onRequestPermissionsResult(requestCode, permissions, grantResults)
        
        when (requestCode) {
            LOCATION_PERMISSION_REQUEST -> {
                if (grantResults.isNotEmpty() && grantResults[0] == PackageManager.PERMISSION_GRANTED) {
                    Toast.makeText(this, "Location permission granted", Toast.LENGTH_SHORT).show()
                } else {
                    Toast.makeText(this, "Location permission denied", Toast.LENGTH_SHORT).show()
                }
            }
        }
        
        updateUI()
    }
    
    override fun onResume() {
        super.onResume()
        updateUI()
    }
    
    override fun onDestroy() {
        super.onDestroy()
        if (isServiceBound) {
            unbindService(serviceConnection)
            isServiceBound = false
        }
    }
}


