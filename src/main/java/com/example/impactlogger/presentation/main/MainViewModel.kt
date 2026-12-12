package com.example.impactlogger.presentation.main

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.impactlogger.core.logging.AppLogger
import com.example.impactlogger.domain.engine.EngineEvent
import com.example.impactlogger.domain.engine.SmartSystemEngine
import com.example.impactlogger.presentation.common.UiErrorMapper
import com.example.impactlogger.presentation.common.label
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.receiveAsFlow
import kotlinx.coroutines.launch

class MainViewModel(
    engine: SmartSystemEngine,
    private val logger: AppLogger
) : ViewModel() {

    private val _events = Channel<MainEvent>(Channel.BUFFERED)
    val events: Flow<MainEvent> = _events.receiveAsFlow()

    init {
        viewModelScope.launch {
            engine.events.collect { event ->
                toMessage(event)?.let { _events.send(MainEvent.ShowMessage(it)) }
            }
        }
    }

    internal fun toMessage(event: EngineEvent): String? = when (event) {
        is EngineEvent.AlarmTriggered ->
            "ТРИВОГА (${event.source.label()}): %.2f g".format(event.gForce)
        is EngineEvent.RuleTriggered -> "Спрацювало правило: ${event.action.label()}"
        is EngineEvent.RelayChanged -> "Реле ${if (event.on) "увімкнено" else "вимкнено"}"
        is EngineEvent.CloudCommand -> "Команда з хмари: лампа ${if (event.ledOn) "ON" else "OFF"}"
        EngineEvent.CloudOffline -> "Немає мережі. Записи накопичуються в БД"
        is EngineEvent.SyncRestored -> "Мережу відновлено. Відправлено записів: ${event.sent}"
        is EngineEvent.Failure -> {
            logger.e(TAG, "Engine failure shown to user", event.error)
            UiErrorMapper.toMessage(event.error)
        }
    }

    companion object {
        const val TAG = "MainViewModel"
    }
}
