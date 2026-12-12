package com.example.impactlogger.presentation.settings

import com.example.impactlogger.domain.model.AppSettings
import com.example.impactlogger.domain.model.RuleAction
import com.example.impactlogger.domain.model.RuleMetric
import com.example.impactlogger.domain.model.SettingsField
import com.example.impactlogger.domain.model.SettingsInput
import com.example.impactlogger.domain.model.ValidationError

data class SettingsState(
    val input: SettingsInput = SettingsInput.from(AppSettings()),
    val errors: Map<SettingsField, ValidationError> = emptyMap(),
    val hasChanges: Boolean = false
) {
    val canSave: Boolean get() = hasChanges && errors.isEmpty()
}

sealed interface SettingsAction {
    data class ImpactThresholdChanged(val text: String) : SettingsAction
    data class TiltLimitChanged(val text: String) : SettingsAction
    data class AiConfidenceChanged(val text: String) : SettingsAction
    data class RuleEnabledChanged(val enabled: Boolean) : SettingsAction
    data class RuleMetricChanged(val metric: RuleMetric) : SettingsAction
    data class RuleThresholdChanged(val text: String) : SettingsAction
    data class RuleActionChanged(val action: RuleAction) : SettingsAction
    data object Save : SettingsAction
    data object ResetDefaults : SettingsAction
}

sealed interface SettingsEvent {
    data class ShowMessage(val text: String) : SettingsEvent
}
