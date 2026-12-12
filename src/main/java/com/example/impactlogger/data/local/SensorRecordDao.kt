package com.example.impactlogger.data.local

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.Query
import kotlinx.coroutines.flow.Flow

@Dao
interface SensorRecordDao {

    @Insert
    suspend fun insert(record: SensorRecordEntity): Long

    @Query("SELECT * FROM sensor_records ORDER BY timestamp DESC LIMIT :limit")
    fun observeLatest(limit: Int): Flow<List<SensorRecordEntity>>

    @Query("SELECT * FROM sensor_records WHERE actionTriggered = 1 ORDER BY timestamp DESC LIMIT :limit")
    fun observeAlarms(limit: Int): Flow<List<SensorRecordEntity>>

    @Query("SELECT COUNT(*) FROM sensor_records")
    fun observeCount(): Flow<Int>

    @Query("SELECT COUNT(*) FROM sensor_records WHERE synced = 0")
    fun observeUnsyncedCount(): Flow<Int>

    @Query("SELECT * FROM sensor_records WHERE synced = 0 ORDER BY timestamp ASC LIMIT :limit")
    suspend fun getUnsynced(limit: Int): List<SensorRecordEntity>

    @Query("SELECT COUNT(*) FROM sensor_records WHERE synced = 0")
    suspend fun countUnsynced(): Int

    @Query("UPDATE sensor_records SET synced = 1 WHERE id IN (:ids)")
    suspend fun markSynced(ids: List<Long>)

    @Query("DELETE FROM sensor_records")
    suspend fun deleteAll()
}
