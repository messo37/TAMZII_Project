package com.servicetracker

import android.app.Application
import com.servicetracker.data.AppDatabase
import com.servicetracker.data.DeviceRepository

class ServiceTrackerApp : Application() {
    val repository: DeviceRepository by lazy {
        DeviceRepository(AppDatabase.getInstance(this).deviceDao())
    }
}