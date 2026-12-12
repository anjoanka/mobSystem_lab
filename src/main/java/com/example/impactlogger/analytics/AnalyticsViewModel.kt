package com.example.impactlogger.analytics

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.impactlogger.repository.LocalRepository
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.receiveAsFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

class AnalyticsViewModel(app: Application) : AndroidViewModel(app) {

    private val repository = LocalRepository(app)

    private val _state = MutableStateFlow(AnalyticsState())
    val state: StateFlow<AnalyticsState> = _state.asStateFlow()

    private val _events = Channel<AnalyticsEvent>(Channel.BUFFERED)
    val events = _events.receiveAsFlow()

    init {
        viewModelScope.launch {
            repository.lastRecords(CHART_POINTS).collect { list ->
                _state.update { it.copy(points = list.reversed()) }
            }
        }
        viewModelScope.launch {
            repository.alarms(ALARMS_LIMIT).collect { list ->
                _state.update { it.copy(alarms = list) }
            }
        }
        viewModelScope.launch {
            repository.count().collect { count ->
                _state.update { it.copy(totalCount = count) }
            }
        }
    }

    fun onAction(action: AnalyticsAction) {
        when (action) {
            AnalyticsAction.Clear -> viewModelScope.launch {
                repository.clear()
                _events.send(AnalyticsEvent.ShowMessage("Базу даних очищено"))
            }
        }
    }

    private companion object {
        const val CHART_POINTS = 50
        const val ALARMS_LIMIT = 20
    }
}