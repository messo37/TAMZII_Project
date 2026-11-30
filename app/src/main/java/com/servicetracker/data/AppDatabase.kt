package com.servicetracker.data

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import com.servicetracker.data.device.Device
import com.servicetracker.data.device.DeviceDao
import com.servicetracker.data.record.ServiceRecord
import com.servicetracker.data.record.ServiceRecordDao

@Database(entities = [Device::class, ServiceRecord::class], version = 1, exportSchema = false)
abstract class AppDatabase : RoomDatabase() {

    abstract fun deviceDao(): DeviceDao

    abstract fun serviceRecordDao(): ServiceRecordDao

    companion object {
        private var instance: AppDatabase? = null

        fun getInstance(context: Context): AppDatabase {
            if (instance == null) {
                instance = Room.databaseBuilder(
                    context.applicationContext,
                    AppDatabase::class.java,
                    "servicetracker.db"
                ).build()
            }
            return instance!!
        }
    }
}