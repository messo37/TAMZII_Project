package com.servicetracker.data.device

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "devices")
data class Device(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val name: String,
    val model: String = "",
    val serialNumber: String = "",
    val customer: String = "",
    val location: String = "",
    val note: String = "",
    val photoPath: String? = null,
    val createdAt: Long = System.currentTimeMillis()
)