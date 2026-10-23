package com.servicetracker.data

import kotlinx.coroutines.flow.Flow

class DeviceRepository(private val dao: DeviceDao) {

    fun getAll(): Flow<List<Device>> = dao.getAll()

    fun search(query: String): Flow<List<Device>> = dao.search(query)

    fun observe(id: Long): Flow<Device?> = dao.observeById(id)

    suspend fun get(id: Long): Device? = dao.getById(id)

    suspend fun save(device: Device) {
        if (device.id == 0L) dao.insert(device) else dao.update(device)
    }

    suspend fun delete(device: Device) = dao.delete(device)
}