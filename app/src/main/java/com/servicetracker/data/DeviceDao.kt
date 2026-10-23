package com.servicetracker.data

import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.Query
import androidx.room.Update
import kotlinx.coroutines.flow.Flow

@Dao
interface DeviceDao {

    @Query("SELECT * FROM devices ORDER BY createdAt DESC")
    fun getAll(): Flow<List<Device>>

    @Query(
        "SELECT * FROM devices WHERE name LIKE '%' || :query || '%' " +
                "OR serialNumber LIKE '%' || :query || '%' " +
                "OR customer LIKE '%' || :query || '%' ORDER BY createdAt DESC"
    )
    fun search(query: String): Flow<List<Device>>

    @Query("SELECT * FROM devices WHERE id = :id")
    fun observeById(id: Long): Flow<Device?>

    @Query("SELECT * FROM devices WHERE id = :id")
    suspend fun getById(id: Long): Device?

    @Insert
    suspend fun insert(device: Device): Long

    @Update
    suspend fun update(device: Device)

    @Delete
    suspend fun delete(device: Device)
}