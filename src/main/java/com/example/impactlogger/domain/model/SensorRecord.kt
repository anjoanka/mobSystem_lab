package com.example.impactlogger.domain.model

data class SensorRecord(
    val id: Long = 0,
    val timestamp: Long,
    val gForce: Float,
    val tiltDeg: Float,
    val state: CargoState,
    val confidence: Float,
    val actionTriggered: Boolean,
    val synced: Boolean = false
)
