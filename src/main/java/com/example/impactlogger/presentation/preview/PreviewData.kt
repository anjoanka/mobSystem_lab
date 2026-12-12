package com.example.impactlogger.presentation.preview

import com.example.impactlogger.domain.engine.EngineState
import com.example.impactlogger.domain.model.AlarmSource
import com.example.impactlogger.domain.model.CargoState
import com.example.impactlogger.domain.model.CloudStatus
import com.example.impactlogger.domain.model.Prediction
import com.example.impactlogger.domain.model.SensorRecord

object PreviewData {
    private const val NOW = 1_796_000_000_000L

    val prediction = Prediction(
        state = CargoState.MOTION,
        confidence = 0.86f,
        probabilities = listOf(0.04f, 0.86f, 0.10f),
        inferenceUs = 240
    )

    val engineState = EngineState(
        isRunning = true,
        hasFlash = true,
        hasVibrator = true,
        x = 0.4f,
        y = 1.2f,
        z = 9.7f,
        gForce = 1.08f,
        tiltDeg = 7f,
        prediction = prediction,
        alarmActive = true,
        alarmSource = AlarmSource.AI,
        lastAlarmG = 1.62f,
        flashlightOn = true,
        cloudStatus = CloudStatus.Synced,
        lastSyncTime = NOW,
        cloudLedOn = true,
        recordIntervalMs = 200
    )

    val records = listOf(
        SensorRecord(5, NOW, 1.62f, 12f, CargoState.IMPACT, 0.92f, actionTriggered = true, synced = true),
        SensorRecord(4, NOW - 500, 1.10f, 10f, CargoState.MOTION, 0.81f, actionTriggered = false, synced = true),
        SensorRecord(3, NOW - 1000, 1.03f, 8f, CargoState.MOTION, 0.77f, actionTriggered = false, synced = false),
        SensorRecord(2, NOW - 1500, 1.00f, 2f, CargoState.CALM, 0.99f, actionTriggered = false, synced = false),
        SensorRecord(1, NOW - 2000, 1.00f, 1f, CargoState.CALM, 1.00f, actionTriggered = false, synced = false)
    )

    val chartRecords = (0 until 40).map { i ->
        val wave = kotlin.math.sin(i / 4.0).toFloat()
        SensorRecord(
            id = i.toLong(),
            timestamp = NOW - (40 - i) * 500L,
            gForce = if (i == 30) 1.7f else 1f + wave * 0.05f,
            tiltDeg = 45f + wave * 35f,
            state = if (i == 30) CargoState.IMPACT else CargoState.MOTION,
            confidence = 0.9f,
            actionTriggered = i == 30
        )
    }
}
