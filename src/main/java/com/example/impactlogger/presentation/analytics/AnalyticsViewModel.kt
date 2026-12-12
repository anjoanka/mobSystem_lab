package com.example.impactlogger.presentation.analytics

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.impactlogger.domain.repository.RecordRepository
import com.example.impactlogger.presentation.common.UiErrorMapper
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.receiveAsFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

class AnalyticsViewModel(
    private val recordRepository: RecordRepository
) : ViewModel() {

    val state: StateFlow<AnalyticsState> = combine(
        recordRepository.observeLatest(CHART_POINTS),
        recordRepository.observeAlarms(ALARMS_LIMIT),
        recordRepository.observeCount()
    ) { points, alarms, count ->
        AnalyticsState(points = points.reversed(), alarms = alarms, totalCount = count)
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(STOP_TIMEOUT_MS), AnalyticsState())

    private val _events = Channel<AnalyticsEvent>(Channel.BUFFERED)
    val events: Flow<AnalyticsEvent> = _events.receiveAsFlow()

    fun onAction(action: AnalyticsAction) {
        when (action) {
            AnalyticsAction.Clear -> viewModelScope.launch {
                val message = try {
                    recordRepository.clear()
                    "Базу даних очищено"
                } catch (e: CancellationException) {
                    throw e
                } catch (e: Exception) {
                    UiErrorMapper.toMessage(e)
                }
                _events.send(AnalyticsEvent.ShowMessage(message))
            }
        }
    }

    companion object {
        const val CHART_POINTS = 50
        const val ALARMS_LIMIT = 20
        const val STOP_TIMEOUT_MS = 5000L
    }
}
