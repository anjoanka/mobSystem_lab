package com.example.impactlogger.domain.model

data class AccelerometerSample(
    val x: Float,
    val y: Float,
    val z: Float,
    val timestamp: Long = 0L
)
