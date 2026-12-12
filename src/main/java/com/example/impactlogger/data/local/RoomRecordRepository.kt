package com.example.impactlogger.data.local

import com.example.impactlogger.core.coroutines.DispatcherProvider
import com.example.impactlogger.domain.model.SensorRecord
import com.example.impactlogger.domain.repository.RecordRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.withContext

class RoomRecordRepository(
    private val dao: SensorRecordDao,
    private val dispatchers: DispatcherProvider
) : RecordRepository {

    override suspend fun insert(record: SensorRecord): Long =
        withContext(dispatchers.io) { dao.insert(record.toEntity()) }

    override fun observeLatest(limit: Int): Flow<List<SensorRecord>> =
        dao.observeLatest(limit).map { list -> list.map { it.toDomain() } }

    override fun observeAlarms(limit: Int): Flow<List<SensorRecord>> =
        dao.observeAlarms(limit).map { list -> list.map { it.toDomain() } }

    override fun observeCount(): Flow<Int> = dao.observeCount()

    override fun observeUnsyncedCount(): Flow<Int> = dao.observeUnsyncedCount()

    override suspend fun getUnsynced(limit: Int): List<SensorRecord> =
        withContext(dispatchers.io) { dao.getUnsynced(limit).map { it.toDomain() } }

    override suspend fun countUnsynced(): Int =
        withContext(dispatchers.io) { dao.countUnsynced() }

    override suspend fun markSynced(ids: List<Long>) =
        withContext(dispatchers.io) { dao.markSynced(ids) }

    override suspend fun clear() =
        withContext(dispatchers.io) { dao.deleteAll() }
}
