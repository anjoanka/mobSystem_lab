package com.example.impactlogger.domain.repository

import com.example.impactlogger.domain.model.SensorRecord
import kotlinx.coroutines.flow.Flow

interface RecordRepository {
    suspend fun insert(record: SensorRecord): Long
    fun observeLatest(limit: Int): Flow<List<SensorRecord>>
    fun observeAlarms(limit: Int): Flow<List<SensorRecord>>
    fun observeCount(): Flow<Int>
    fun observeUnsyncedCount(): Flow<Int>
    suspend fun getUnsynced(limit: Int): List<SensorRecord>
    suspend fun countUnsynced(): Int
    suspend fun markSynced(ids: List<Long>)
    suspend fun clear()
}
