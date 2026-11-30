package com.servicetracker.data.record

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "service_records")
data class ServiceRecord(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val deviceId: Long,
    val description: String,
    val note: String = "",
    val done: Boolean = false,
    val createdAt: Long = System.currentTimeMillis()
)