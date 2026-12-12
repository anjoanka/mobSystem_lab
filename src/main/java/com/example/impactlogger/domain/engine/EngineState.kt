package com.example.impactlogger.domain.engine

import com.example.impactlogger.domain.model.AlarmSource
import com.example.impactlogger.domain.model.CloudStatus
import com.example.impactlogger.domain.model.Prediction

data class EngineState(
    val isRunning: Boolean = false,
    val isSensorAvailable: Boolean = true,
    val isAiAvailable: Boolean = true,
    val hasFlash: Boolean = false,
    val hasVibrator: Boolean = false,
    val x: Float = 0f,
    val y: Float = 0f,
    val z: Float = 0f,
    val gForce: Float = 1f,
    val tiltDeg: Float = 0f,
    val prediction: Prediction? = null,
    val alarmActive: Boolean = false,
    val alarmSource: AlarmSource? = null,
    val lastAlarmG: Float = 0f,
    val relayOn: Boolean = false,
    val flashlightOn: Boolean = false,
    val customRuleActive: Boolean = false,
    val cloudStatus: CloudStatus = CloudStatus.Idle,
    val lastSyncTime: Long? = null,
    val cloudLedOn: Boolean = false,
    val recordIntervalMs: Long = SmartSystemEngine.RECORD_INTERVAL_MS
)
