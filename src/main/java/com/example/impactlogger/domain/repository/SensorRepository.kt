package com.example.impactlogger.domain.repository

import com.example.impactlogger.domain.model.AccelerometerSample
import kotlinx.coroutines.flow.Flow

interface SensorRepository {
    val isAvailable: Boolean
    fun readings(): Flow<AccelerometerSample>
}
