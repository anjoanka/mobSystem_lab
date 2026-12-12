package com.example.impactlogger.presentation.settings

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.impactlogger.domain.model.AppSettings
import com.example.impactlogger.domain.model.SettingsInput
import com.example.impactlogger.domain.repository.SettingsRepository
import com.example.impactlogger.domain.usecase.ValidateSettingsUseCase
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.receiveAsFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

class SettingsViewModel(
    private val settingsRepository: SettingsRepository,
    private val validateSettings: ValidateSettingsUseCase
) : ViewModel() {

    private val _state = MutableStateFlow(SettingsState(input = SettingsInput.from(settingsRepository.settings.value)))
    val state: StateFlow<SettingsState> = _state.asStateFlow()

    private val _events = Channel<SettingsEvent>(Channel.BUFFERED)
    val events: Flow<SettingsEvent> = _events.receiveAsFlow()

    fun onAction(action: SettingsAction) {
        when (action) {
            is SettingsAction.ImpactThresholdChanged ->
                if (isAllowedDecimal(action.text)) edit { it.copy(impactThreshold = action.text) }
            is SettingsAction.TiltLimitChanged ->
                if (isAllowedDecimal(action.text)) edit { it.copy(tiltLimit = action.text) }
            is SettingsAction.AiConfidenceChanged ->
                if (isAllowedInteger(action.text)) edit { it.copy(aiConfidence = action.text) }
            is SettingsAction.RuleEnabledChanged -> edit { it.copy(ruleEnabled = action.enabled) }
            is SettingsAction.RuleMetricChanged -> edit { it.copy(ruleMetric = action.metric) }
            is SettingsAction.RuleThresholdChanged ->
                if (isAllowedDecimal(action.text)) edit { it.copy(ruleThreshold = action.text) }
            is SettingsAction.RuleActionChanged -> edit { it.copy(ruleAction = action.action) }
            SettingsAction.Save -> save()
            SettingsAction.ResetDefaults -> resetDefaults()
        }
    }

    private fun edit(transform: (SettingsInput) -> SettingsInput) {
        val input = transform(_state.value.input)
        val validation = validateSettings(input)
        _state.update { it.copy(input = input, errors = validation.errors, hasChanges = true) }
    }

    private fun save() {
        val validation = validateSettings(_state.value.input)
        val settings = validation.settings
        if (!validation.isValid || settings == null) {
            _state.update { it.copy(errors = validation.errors) }
            showMessage("Виправте помилки у формі")
            return
        }
        settingsRepository.save(settings)
        _state.update { it.copy(errors = emptyMap(), hasChanges = false) }
        showMessage("Налаштування збережено")
    }

    private fun resetDefaults() {
        val defaults = AppSettings()
        settingsRepository.save(defaults)
        _state.value = SettingsState(input = SettingsInput.from(defaults))
        showMessage("Повернено стандартні налаштування")
    }

    private fun showMessage(text: String) {
        viewModelScope.launch { _events.send(SettingsEvent.ShowMessage(text)) }
    }

    companion object {
        const val MAX_INPUT_LENGTH = 6

        internal fun isAllowedDecimal(text: String): Boolean =
            text.length <= MAX_INPUT_LENGTH && text.all { it.isDigit() || it == '.' || it == ',' }

        internal fun isAllowedInteger(text: String): Boolean =
            text.length <= MAX_INPUT_LENGTH && text.all { it.isDigit() }
    }
}
