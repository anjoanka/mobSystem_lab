package com.example.impactlogger.presentation.device

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.impactlogger.core.logging.AppLogger
import com.example.impactlogger.core.time.TimeProvider
import com.example.impactlogger.domain.error.BusinessException
import com.example.impactlogger.domain.model.BleDevice
import com.example.impactlogger.domain.repository.BleRepository
import com.example.impactlogger.presentation.common.UiErrorMapper
import com.example.impactlogger.presentation.common.formatTime
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Job
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.receiveAsFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

class DeviceViewModel(
    private val bleRepository: BleRepository,
    private val time: TimeProvider,
    private val logger: AppLogger
) : ViewModel() {

    private val _state = MutableStateFlow(DeviceState(connectedDevice = bleRepository.connectedDevice.value))
    val state: StateFlow<DeviceState> = _state.asStateFlow()

    private val _events = Channel<DeviceEvent>(Channel.BUFFERED)
    val events: Flow<DeviceEvent> = _events.receiveAsFlow()

    private var notifyJob: Job? = null

    init {
        viewModelScope.launch {
            bleRepository.state.collect { bleState -> _state.update { it.copy(bleState = bleState) } }
        }
        viewModelScope.launch {
            bleRepository.connectedDevice.collect { device -> _state.update { it.copy(connectedDevice = device) } }
        }
    }

    fun onAction(action: DeviceAction) {
        when (action) {
            DeviceAction.StartScan -> startScan()
            is DeviceAction.Connect -> connect(action.device)
            DeviceAction.Disconnect -> disconnect()
            is DeviceAction.SendCommand -> send(action.command)
            DeviceAction.ReadStatus -> readStatus()
            DeviceAction.ClearLog -> _state.update { it.copy(log = emptyList()) }
        }
    }

    private fun startScan() = launchSafely {
        _state.update { it.copy(devices = emptyList()) }
        addLog("Пошук пристроїв...")
        val found = bleRepository.scan()
        _state.update { it.copy(devices = found) }
        addLog("Знайдено пристроїв: ${found.size}")
    }

    private fun connect(device: BleDevice) {
        if (!bleRepository.isSupported(device)) {
            showMessage("Цей пристрій не підтримується")
            return
        }
        launchSafely {
            addLog("Підключення до ${device.name}...")
            bleRepository.connect(device)
            addLog("Підключено до ${device.name}")
            startNotifications()
        }
    }

    private fun startNotifications() {
        notifyJob?.cancel()
        notifyJob = viewModelScope.launch {
            bleRepository.notifications().collect { addLog("← $it") }
        }
    }

    private fun disconnect() {
        notifyJob?.cancel()
        notifyJob = null
        bleRepository.disconnect()
        addLog("Відключено")
    }

    private fun send(command: String) = launchSafely {
        addLog("→ $command")
        addLog("← ${bleRepository.send(command)}")
    }

    private fun readStatus() = launchSafely {
        addLog("→ READ STATUS")
        addLog("← ${bleRepository.readStatus()}")
    }

    private fun launchSafely(block: suspend () -> Unit) {
        viewModelScope.launch {
            try {
                block()
            } catch (e: CancellationException) {
                throw e
            } catch (e: BusinessException) {
                showMessage(UiErrorMapper.toMessage(e))
            } catch (e: Exception) {
                logger.e(TAG, "BLE operation failed", e)
                showMessage(UiErrorMapper.toMessage(e))
            }
        }
    }

    private fun addLog(text: String) {
        val line = "${formatTime(time.now())}  $text"
        logger.d(TAG, line)
        _state.update { it.copy(log = (it.log + line).takeLast(MAX_LOG_LINES)) }
    }

    private fun showMessage(text: String) {
        viewModelScope.launch { _events.send(DeviceEvent.ShowMessage(text)) }
    }

    companion object {
        const val TAG = "ImpactBLE"
        const val MAX_LOG_LINES = 200
    }
}
