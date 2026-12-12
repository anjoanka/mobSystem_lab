package com.example.impactlogger.repository

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.Query
import kotlinx.coroutines.flow.Flow

@Dao
interface SensorRecordDao {

    @Insert
    suspend fun insert(record: SensorRecord)

    @Query("SELECT * FROM sensor_records ORDER BY timestamp DESC LIMIT :limit")
    fun getLast(limit: Int): Flow<List<SensorRecord>>

    @Query("SELECT * FROM sensor_records WHERE actionTriggered = 1 ORDER BY timestamp DESC LIMIT :limit")
    fun getAlarms(limit: Int): Flow<List<SensorRecord>>

    @Query("SELECT COUNT(*) FROM sensor_records")
    fun getCount(): Flow<Int>

    @Query("DELETE FROM sensor_records")
    suspend fun deleteAll()
}