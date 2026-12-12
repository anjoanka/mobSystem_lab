package com.example.impactlogger.data.ble

import com.example.impactlogger.core.logging.AppLogger
import com.example.impactlogger.domain.error.BusinessException
import com.example.impactlogger.domain.model.BleCommands
import com.example.impactlogger.domain.model.BleConnectionState
import com.example.impactlogger.domain.model.BleDevice
import com.example.impactlogger.domain.repository.BleRepository
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.flow

class MockBleRepository(
    private val logger: AppLogger,
    private val scanDelayMs: Long = 2000,
    private val connectDelayMs: Long = 1500,
    private val writeDelayMs: Long = 300,
    private val notifyIntervalMs: Long = 3000
) : BleRepository {

    private val _state = MutableStateFlow(BleConnectionState.Disconnected)
    override val state: StateFlow<BleConnectionState> = _state.asStateFlow()

    private val _connectedDevice = MutableStateFlow<BleDevice?>(null)
    override val connectedDevice: StateFlow<BleDevice?> = _connectedDevice.asStateFlow()

    private var battery = 100
    private var impacts = 0

    override fun isSupported(device: BleDevice): Boolean = device.name == BleProfile.DEVICE_NAME

    override suspend fun scan(): List<BleDevice> {
        _state.value = BleConnectionState.Scanning
        logger.d(TAG, "Scan started")
        delay(scanDelayMs)
        val devices = listOf(
            BleDevice(BleProfile.DEVICE_NAME, "AA:BB:CC:11:22:33", -58),
            BleDevice("Mi Smart Band 7", "D4:5E:9A:40:7C:01", -81)
        )
        _state.value = BleConnectionState.Disconnected
        logger.d(TAG, "Devices found: ${devices.size}")
        return devices
    }

    override suspend fun connect(device: BleDevice) {
        if (!isSupported(device)) throw BusinessException("Цей пристрій не підтримується")
        _state.value = BleConnectionState.Connecting
        logger.d(TAG, "Connecting to ${device.name} (${device.address})")
        delay(connectDelayMs)
        _connectedDevice.value = device
        _state.value = BleConnectionState.Connected
        logger.d(TAG, "Connected. Service: ${BleProfile.SERVICE_UUID}")
    }

    override fun disconnect() {
        _connectedDevice.value = null
        _state.value = BleConnectionState.Disconnected
        logger.d(TAG, "Disconnected")
    }

    override suspend fun send(command: String): String {
        if (!_state.value.isConnected) throw BusinessException("Немає з'єднання з пристроєм")
        _state.value = BleConnectionState.Transferring
        val uuid = if (command.startsWith("IMPACT")) BleProfile.IMPACT_UUID else BleProfile.COMMAND_UUID
        logger.d(TAG, "WRITE $uuid : $command")
        delay(writeDelayMs)

        val answer = when {
            command == BleCommands.PING -> "PONG"
            command == BleCommands.RESET -> {
                impacts = 0
                "OK: RESET"
            }
            command.startsWith("IMPACT") -> {
                impacts++
                "ACK: impact #$impacts saved"
            }
            command == BleCommands.RULE -> "ACK: rule event"
            else -> "ERROR: unknown command"
        }
        logger.d(TAG, "Answer: $answer")
        _state.value = BleConnectionState.Connected
        return answer
    }

    override suspend fun readStatus(): String {
        if (!_state.value.isConnected) throw BusinessException("Немає з'єднання з пристроєм")
        logger.d(TAG, "READ ${BleProfile.STATUS_UUID}")
        delay(writeDelayMs)
        return "STATUS: battery=$battery%, impacts=$impacts"
    }

    override fun notifications(): Flow<String> = flow {
        while (_state.value.isConnected) {
            delay(notifyIntervalMs)
            if (!_state.value.isConnected) break
            battery = (battery - 1).coerceAtLeast(0)
            emit("NOTIFY: battery=$battery%")
        }
    }

    companion object {
        const val TAG = "ImpactBLE"
    }
}
