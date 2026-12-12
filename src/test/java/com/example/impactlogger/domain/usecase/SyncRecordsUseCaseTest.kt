package com.example.impactlogger.domain.usecase

import com.example.impactlogger.domain.model.SyncResult
import com.example.impactlogger.fakes.FakeCloudRepository
import com.example.impactlogger.fakes.FakeNetworkRepository
import com.example.impactlogger.fakes.FakeRecordRepository
import com.example.impactlogger.fakes.record
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class SyncRecordsUseCaseTest {

    private val records = FakeRecordRepository()
    private val cloud = FakeCloudRepository()
    private val network = FakeNetworkRepository()
    private val sync = SyncRecordsUseCase(records, cloud, network, batchSize = 2)

    @Test
    fun `offline sync keeps records in database`() = runTest {
        records.insert(record(timestamp = 1))
        network.online = false
        val result = sync()
        assertEquals(SyncResult.Offline(1), result)
        assertTrue(cloud.uploaded.isEmpty())
    }

    @Test
    fun `online sync uploads oldest records in batch and marks them synced`() = runTest {
        records.insert(record(timestamp = 3))
        records.insert(record(timestamp = 1))
        records.insert(record(timestamp = 2))
        val result = sync()
        assertEquals(SyncResult.Success(sent = 2, pending = 1), result)
        assertEquals(listOf(1L, 2L), cloud.uploaded.map { it.timestamp })
    }

    @Test
    fun `failure in the middle keeps unsent records`() = runTest {
        records.insert(record(timestamp = 1))
        records.insert(record(timestamp = 2))
        cloud.failAfter = 1
        val result = sync() as SyncResult.Failed
        assertEquals(1, result.sent)
        assertEquals(1, result.pending)
    }

    @Test
    fun `empty database is a success with nothing sent`() = runTest {
        assertEquals(SyncResult.Success(0, 0), sync())
    }
}
