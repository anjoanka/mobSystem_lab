package com.example.impactlogger.data.local

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "sensor_records")
data class SensorRecordEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val timestamp: Long,
    val gForce: Float,
    val tiltDeg: Float,
    val state: String,
    val confidence: Float,
    val actionTriggered: Boolean,
    val synced: Boolean
)
