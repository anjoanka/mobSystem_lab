package com.example.impactlogger.analytics

import com.example.impactlogger.repository.SensorRecord

data class AnalyticsState(
    val points: List<SensorRecord> = emptyList(),
    val alarms: List<SensorRecord> = emptyList(),
    val totalCount: Int = 0
)

sealed interface AnalyticsAction {
    data object Clear : AnalyticsAction
}

sealed interface AnalyticsEvent {
    data class ShowMessage(val text: String) : AnalyticsEvent
}