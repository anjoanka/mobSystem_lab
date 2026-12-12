package com.example.impactlogger.data.remote.dto

data class SensorRecordDto(
    val deviceId: String,
    val type: String,
    val state: String,
    val value: Float,
    val tiltDeg: Float,
    val confidence: Float,
    val timestamp: Long
)
