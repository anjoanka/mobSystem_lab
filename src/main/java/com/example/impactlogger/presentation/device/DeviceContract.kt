package com.example.impactlogger.presentation.device

import com.example.impactlogger.domain.model.BleConnectionState
import com.example.impactlogger.domain.model.BleDevice

data class DeviceState(
    val bleState: BleConnectionState = BleConnectionState.Disconnected,
    val devices: List<BleDevice> = emptyList(),
    val connectedDevice: BleDevice? = null,
    val log: List<String> = emptyList()
)

sealed interface DeviceAction {
    data object StartScan : DeviceAction
    data class Connect(val device: BleDevice) : DeviceAction
    data object Disconnect : DeviceAction
    data class SendCommand(val command: String) : DeviceAction
    data object ReadStatus : DeviceAction
    data object ClearLog : DeviceAction
}

sealed interface DeviceEvent {
    data class ShowMessage(val text: String) : DeviceEvent
}
