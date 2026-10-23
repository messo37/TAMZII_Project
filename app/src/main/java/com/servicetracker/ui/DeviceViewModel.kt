package com.servicetracker.ui

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider.AndroidViewModelFactory.Companion.APPLICATION_KEY
import androidx.lifecycle.viewModelScope
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import com.servicetracker.ServiceTrackerApp
import com.servicetracker.data.Device
import com.servicetracker.data.DeviceRepository
import com.servicetracker.util.PhotoStorage
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

class DeviceViewModel(private val repository: DeviceRepository) : ViewModel() {

    private val _searchQuery = MutableStateFlow("")
    val searchQuery: StateFlow<String> = _searchQuery.asStateFlow()

    @OptIn(ExperimentalCoroutinesApi::class)
    val devices: StateFlow<List<Device>> = _searchQuery
        .flatMapLatest { query ->
            if (query.isBlank()) repository.getAll() else repository.search(query.trim())
        }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), emptyList())

    fun onSearchChange(query: String) {
        _searchQuery.value = query
    }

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

    companion object {
        val Factory = viewModelFactory {
            initializer {
                val app = this[APPLICATION_KEY] as ServiceTrackerApp
                DeviceViewModel(app.repository)
            }
        }
    }
}