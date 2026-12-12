package com.example.impactlogger.presentation.dashboard

import com.example.impactlogger.domain.engine.EngineState
import com.example.impactlogger.domain.model.BleConnectionState
import com.example.impactlogger.domain.model.SensorRecord

data class DashboardState(
    val engine: EngineState = EngineState(),
    val bleState: BleConnectionState = BleConnectionState.Disconnected,
    val bleDeviceName: String? = null,
    val recentRecords: List<SensorRecord> = emptyList(),
    val pendingRecords: Int = 0
)

sealed interface DashboardAction {
    data class SetFlashlight(val on: Boolean) : DashboardAction
    data class SetRelay(val on: Boolean) : DashboardAction
    data object TestAlarm : DashboardAction
    data object ResetAlarm : DashboardAction
}
