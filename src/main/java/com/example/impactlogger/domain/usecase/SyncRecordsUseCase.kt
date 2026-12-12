package com.example.impactlogger.domain.usecase

import com.example.impactlogger.domain.model.SyncResult
import com.example.impactlogger.domain.repository.CloudRepository
import com.example.impactlogger.domain.repository.NetworkRepository
import com.example.impactlogger.domain.repository.RecordRepository
import kotlinx.coroutines.CancellationException

class SyncRecordsUseCase(
    private val recordRepository: RecordRepository,
    private val cloudRepository: CloudRepository,
    private val networkRepository: NetworkRepository,
    private val batchSize: Int = DEFAULT_BATCH_SIZE
) {

    suspend operator fun invoke(): SyncResult {
        if (!networkRepository.isOnline()) {
            return SyncResult.Offline(recordRepository.countUnsynced())
        }

        var sent = 0
        return try {
            val batch = recordRepository.getUnsynced(batchSize)
            for (record in batch) {
                cloudRepository.upload(record)
                recordRepository.markSynced(listOf(record.id))
                sent++
            }
            SyncResult.Success(sent, recordRepository.countUnsynced())
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            SyncResult.Failed(sent, recordRepository.countUnsynced(), e)
        }
    }

    companion object {
        const val DEFAULT_BATCH_SIZE = 50
    }
}
