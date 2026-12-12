package com.example.impactlogger.data.local

import androidx.room.Database
import androidx.room.RoomDatabase

@Database(entities = [SensorRecordEntity::class], version = 2, exportSchema = false)
abstract class AppDatabase : RoomDatabase() {

    abstract fun sensorRecordDao(): SensorRecordDao

    companion object {
        const val NAME = "impact_logger.db"
    }
}
