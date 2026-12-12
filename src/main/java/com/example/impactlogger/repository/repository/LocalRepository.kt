package com.example.impactlogger.repository

import android.content.Context
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.withContext

class LocalRepository(context: Context) {

    private val dao = AppDatabase.getInstance(context).sensorRecordDao()

    fun lastRecords(limit: Int): Flow<List<SensorRecord>> = dao.getLast(limit)

    fun alarms(limit: Int): Flow<List<SensorRecord>> = dao.getAlarms(limit)

    fun count(): Flow<Int> = dao.getCount()

    suspend fun save(record: SensorRecord) {
        withContext(Dispatchers.IO) {
            dao.insert(record)
        }
    }

    suspend fun clear() {
        withContext(Dispatchers.IO) {
            dao.deleteAll()
        }
    }
}