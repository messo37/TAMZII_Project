package com.servicetracker.ui

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.servicetracker.data.AppDatabase
import com.servicetracker.data.device.Device
import com.servicetracker.data.device.DeviceRepository
import com.servicetracker.data.record.ServiceRecord
import com.servicetracker.data.record.ServiceRecordRepository
import com.servicetracker.util.PhotoStorage
import kotlinx.coroutines.launch

class DeviceViewModel(application: Application) : AndroidViewModel(application) {

    private val database = AppDatabase.getInstance(application)
    private val repository = DeviceRepository(database.deviceDao())
    private val recordRepository = ServiceRecordRepository(database.serviceRecordDao())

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
            recordRepository.deleteForDevice(device.id)
            repository.delete(device)
            PhotoStorage.delete(device.photoPath)
            onDone()
        }
    }

    suspend fun getRecords(deviceId: Long): List<ServiceRecord> = recordRepository.getForDevice(deviceId)

    suspend fun getRecord(id: Long): ServiceRecord? = recordRepository.get(id)

    fun saveRecord(record: ServiceRecord, onDone: () -> Unit) {
        viewModelScope.launch {
            recordRepository.save(record)
            onDone()
        }
    }

    fun deleteRecord(record: ServiceRecord, onDone: () -> Unit) {
        viewModelScope.launch {
            recordRepository.delete(record)
            onDone()
        }
    }
}