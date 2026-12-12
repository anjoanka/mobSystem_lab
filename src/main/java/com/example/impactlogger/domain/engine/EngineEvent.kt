package com.example.impactlogger.domain.engine

import com.example.impactlogger.domain.model.AlarmSource
import com.example.impactlogger.domain.model.RuleAction

sealed interface EngineEvent {
    data class AlarmTriggered(val gForce: Float, val source: AlarmSource) : EngineEvent
    data class RuleTriggered(val action: RuleAction) : EngineEvent
    data class RelayChanged(val on: Boolean) : EngineEvent
    data class CloudCommand(val ledOn: Boolean) : EngineEvent
    data object CloudOffline : EngineEvent
    data class SyncRestored(val sent: Int) : EngineEvent
    data class Failure(val error: Throwable) : EngineEvent
}
