package com.example.impactlogger.domain.model

data class SettingsValidation(
    val settings: AppSettings?,
    val errors: Map<SettingsField, ValidationError>
) {
    val isValid: Boolean get() = errors.isEmpty() && settings != null
}
