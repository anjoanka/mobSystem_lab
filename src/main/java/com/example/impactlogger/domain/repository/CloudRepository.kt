package com.example.impactlogger.domain.repository

import com.example.impactlogger.domain.model.SensorRecord

interface CloudRepository {
    suspend fun upload(record: SensorRecord): String
    suspend fun fetchLedStatus(): Boolean
}
