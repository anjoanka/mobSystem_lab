package com.example.impactlogger.data.local

import com.example.impactlogger.domain.model.CargoState
import com.example.impactlogger.domain.model.SensorRecord

fun SensorRecordEntity.toDomain(): SensorRecord = SensorRecord(
    id = id,
    timestamp = timestamp,
    gForce = gForce,
    tiltDeg = tiltDeg,
    state = CargoState.fromName(state),
    confidence = confidence,
    actionTriggered = actionTriggered,
    synced = synced
)

fun SensorRecord.toEntity(): SensorRecordEntity = SensorRecordEntity(
    id = id,
    timestamp = timestamp,
    gForce = gForce,
    tiltDeg = tiltDeg,
    state = state.name,
    confidence = confidence,
    actionTriggered = actionTriggered,
    synced = synced
)
