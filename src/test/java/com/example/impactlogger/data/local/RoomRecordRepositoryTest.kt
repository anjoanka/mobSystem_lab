package com.example.impactlogger.data.local

import com.example.impactlogger.fakes.TestDispatcherProvider
import com.example.impactlogger.fakes.record
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.test.StandardTestDispatcher
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Test

private class FakeDao : SensorRecordDao {
    val rows = MutableStateFlow<List<SensorRecordEntity>>(emptyList())
    private var nextId = 1L

    override suspend fun insert(record: SensorRecordEntity): Long {
        val id = nextId++
        rows.value = rows.value + record.copy(id = id)
        return id
    }

    override fun observeLatest(limit: Int): Flow<List<SensorRecordEntity>> =
        rows.map { list -> list.sortedByDescending { it.timestamp }.take(limit) }

    override fun observeAlarms(limit: Int): Flow<List<SensorRecordEntity>> =
        rows.map { list -> list.filter { it.actionTriggered }.take(limit) }

    override fun observeCount(): Flow<Int> = rows.map { it.size }

    override fun observeUnsyncedCount(): Flow<Int> = rows.map { list -> list.count { !it.synced } }

    override suspend fun getUnsynced(limit: Int): List<SensorRecordEntity> =
        rows.value.filter { !it.synced }.take(limit)

    override suspend fun countUnsynced(): Int = rows.value.count { !it.synced }

    override suspend fun markSynced(ids: List<Long>) {
        rows.value = rows.value.map { if (it.id in ids) it.copy(synced = true) else it }
    }

    override suspend fun deleteAll() {
        rows.value = emptyList()
    }
}

class RoomRecordRepositoryTest {

    @Test
    fun `repository maps dao data to domain`() = runTest {
        val dao = FakeDao()
        val repository = RoomRecordRepository(dao, TestDispatcherProvider(StandardTestDispatcher(testScheduler)))

        repository.insert(record(timestamp = 1))
        val id = repository.insert(record(timestamp = 2, action = true))

        assertEquals(2, repository.observeCount().first())
        assertEquals(2, repository.observeUnsyncedCount().first())
        assertEquals(2L, repository.observeLatest(1).first().single().timestamp)
        assertEquals(1, repository.observeAlarms(10).first().size)
        assertEquals(2, repository.getUnsynced(10).size)

        repository.markSynced(listOf(id))
        assertEquals(1, repository.countUnsynced())

        repository.clear()
        assertEquals(0, repository.observeCount().first())
    }
}
