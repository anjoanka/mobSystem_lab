package com.example.impactlogger.repository

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "sensor_records")
data class SensorRecord(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val timestamp: Long,
    val sensorValue: Float,
    val tiltDeg: Float,
    val actionTriggered: Boolean
)