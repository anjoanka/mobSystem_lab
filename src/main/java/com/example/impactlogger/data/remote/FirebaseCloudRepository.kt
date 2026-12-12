package com.example.impactlogger.data.remote

import com.example.impactlogger.data.remote.dto.toDto
import com.example.impactlogger.domain.model.SensorRecord
import com.example.impactlogger.domain.repository.CloudRepository

class FirebaseCloudRepository(
    private val api: CloudApi,
    private val deviceId: String
) : CloudRepository {

    override suspend fun upload(record: SensorRecord): String {
        val response = api.sendRecord(record.toDto(deviceId))
        return response.name ?: throw IllegalStateException("Firebase returned empty key")
    }

    override suspend fun fetchLedStatus(): Boolean {
        val response = api.getControl()
        if (!response.isSuccessful) throw IllegalStateException("HTTP ${response.code()}")
        return response.body()?.ledStatus ?: false
    }
}
