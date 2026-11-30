package com.servicetracker.data.device

class DeviceRepository(private val dao: DeviceDao) {

    suspend fun getAll(): List<Device> = dao.getAll()

    suspend fun get(id: Long): Device? = dao.getById(id)

    suspend fun save(device: Device) {
        if (device.id == 0L) {
            dao.insert(device)
        } else {
            dao.update(device)
        }
    }

    suspend fun delete(device: Device) {
        dao.delete(device)
    }
}