package com.servicetracker.data.record

class ServiceRecordRepository(private val dao: ServiceRecordDao) {

    suspend fun getForDevice(deviceId: Long): List<ServiceRecord> = dao.getForDevice(deviceId)

    suspend fun get(id: Long): ServiceRecord? = dao.getById(id)

    suspend fun save(record: ServiceRecord) {
        if (record.id == 0L) {
            dao.insert(record)
        } else {
            dao.update(record)
        }
    }

    suspend fun delete(record: ServiceRecord) {
        dao.delete(record)
    }

    suspend fun deleteForDevice(deviceId: Long) {
        dao.deleteForDevice(deviceId)
    }
}