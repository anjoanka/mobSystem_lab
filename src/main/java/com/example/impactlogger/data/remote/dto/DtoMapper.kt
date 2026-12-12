package com.example.impactlogger.data.remote.dto

import com.example.impactlogger.domain.model.SensorRecord

fun SensorRecord.toDto(deviceId: String): SensorRecordDto = SensorRecordDto(
    deviceId = deviceId,
    type = if (actionTriggered) TYPE_IMPACT else TYPE_STATE,
    state = state.name,
    value = gForce,
    tiltDeg = tiltDeg,
    confidence = confidence,
    timestamp = timestamp
)

const val TYPE_IMPACT = "impact"
const val TYPE_STATE = "state_report"
