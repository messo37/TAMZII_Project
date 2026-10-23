package com.servicetracker.ui

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.servicetracker.data.AppDatabase
import com.servicetracker.data.Device
import com.servicetracker.data.DeviceRepository
import com.servicetracker.util.PhotoStorage
import kotlinx.coroutines.launch

class DeviceViewModel(application: Application) : AndroidViewModel(application) {

    private val repository = DeviceRepository(AppDatabase.getInstance(application).deviceDao())

    suspend fun getAll(): List<Device> = repository.getAll()

    suspend fun getDevice(id: Long): Device? = repository.get(id)

    fun save(device: Device, originalPhotoPath: String?, onDone: () -> Unit) {
        viewModelScope.launch {
            repository.save(device)
            if (originalPhotoPath != null && originalPhotoPath != device.photoPath) {
                PhotoStorage.delete(originalPhotoPath)
            }
            onDone()
        }
    }

    fun delete(device: Device, onDone: () -> Unit) {
        viewModelScope.launch {
            repository.delete(device)
            PhotoStorage.delete(device.photoPath)
            onDone()
        }
    }
}