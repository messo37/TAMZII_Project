package com.servicetracker.data.record

import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.Query
import androidx.room.Update

@Dao
interface ServiceRecordDao {

    @Query("SELECT * FROM service_records WHERE deviceId = :deviceId ORDER BY createdAt DESC")
    suspend fun getForDevice(deviceId: Long): List<ServiceRecord>

    @Query("SELECT * FROM service_records WHERE id = :id")
    suspend fun getById(id: Long): ServiceRecord?

    @Insert
    suspend fun insert(record: ServiceRecord)

    @Update
    suspend fun update(record: ServiceRecord)

    @Delete
    suspend fun delete(record: ServiceRecord)

    @Query("DELETE FROM service_records WHERE deviceId = :deviceId")
    suspend fun deleteForDevice(deviceId: Long)
}