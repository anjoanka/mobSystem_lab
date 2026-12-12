package com.example.impactlogger.presentation.dashboard

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.impactlogger.domain.engine.SmartSystemEngine
import com.example.impactlogger.domain.repository.BleRepository
import com.example.impactlogger.domain.repository.RecordRepository
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn

class DashboardViewModel(
    private val engine: SmartSystemEngine,
    bleRepository: BleRepository,
    recordRepository: RecordRepository
) : ViewModel() {

    val state: StateFlow<DashboardState> = combine(
        engine.state,
        bleRepository.state,
        bleRepository.connectedDevice,
        recordRepository.observeLatest(RECENT_LIMIT),
        recordRepository.observeUnsyncedCount()
    ) { engineState, bleState, device, recent, pending ->
        DashboardState(
            engine = engineState,
            bleState = bleState,
            bleDeviceName = device?.name,
            recentRecords = recent,
            pendingRecords = pending
        )
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(STOP_TIMEOUT_MS), DashboardState())

    fun onAction(action: DashboardAction) {
        when (action) {
            is DashboardAction.SetFlashlight -> engine.setFlashlight(action.on)
            is DashboardAction.SetRelay -> engine.setRelay(action.on)
            DashboardAction.TestAlarm -> engine.testAlarm()
            DashboardAction.ResetAlarm -> engine.resetAlarm()
        }
    }

    companion object {
        const val RECENT_LIMIT = 5
        const val STOP_TIMEOUT_MS = 5000L
    }
}
