package com.example.impactlogger.domain.usecase

import com.example.impactlogger.domain.model.AppSettings
import com.example.impactlogger.domain.model.CustomRule
import com.example.impactlogger.domain.model.SettingsField
import com.example.impactlogger.domain.model.SettingsInput
import com.example.impactlogger.domain.model.SettingsValidation
import com.example.impactlogger.domain.model.ValidationError

class ValidateSettingsUseCase {

    operator fun invoke(input: SettingsInput): SettingsValidation {
        val errors = mutableMapOf<SettingsField, ValidationError>()

        val impact = parseDecimal(
            input.impactThreshold,
            AppSettings.MIN_IMPACT_THRESHOLD_G,
            AppSettings.MAX_IMPACT_THRESHOLD_G
        ).also { it.error?.let { e -> errors[SettingsField.IMPACT_THRESHOLD] = e } }

        val tilt = parseDecimal(
            input.tiltLimit,
            AppSettings.MIN_TILT_LIMIT_DEG,
            AppSettings.MAX_TILT_LIMIT_DEG
        ).also { it.error?.let { e -> errors[SettingsField.TILT_LIMIT] = e } }

        val confidence = parseInteger(
            input.aiConfidence,
            AppSettings.MIN_AI_CONFIDENCE,
            AppSettings.MAX_AI_CONFIDENCE
        ).also { it.error?.let { e -> errors[SettingsField.AI_CONFIDENCE] = e } }

        val ruleThreshold = if (input.ruleEnabled) {
            parseDecimal(input.ruleThreshold, input.ruleMetric.minValue, input.ruleMetric.maxValue)
                .also { it.error?.let { e -> errors[SettingsField.RULE_THRESHOLD] = e } }
        } else {
            val parsed = parseDecimal(input.ruleThreshold, input.ruleMetric.minValue, input.ruleMetric.maxValue)
            Parsed(parsed.value ?: input.ruleMetric.minValue, null)
        }

        if (errors.isNotEmpty()) return SettingsValidation(null, errors)

        val settings = AppSettings(
            impactThresholdG = impact.value!!,
            tiltLimitDeg = tilt.value!!,
            minAiConfidencePercent = confidence.value!!.toInt(),
            customRule = CustomRule(
                enabled = input.ruleEnabled,
                metric = input.ruleMetric,
                threshold = ruleThreshold.value!!,
                action = input.ruleAction
            )
        )
        return SettingsValidation(settings, emptyMap())
    }

    private data class Parsed(val value: Float?, val error: ValidationError?)

    private fun parseDecimal(text: String, min: Float, max: Float): Parsed {
        val normalized = text.trim().replace(',', '.')
        if (normalized.isEmpty()) return Parsed(null, ValidationError.Empty)
        if (normalized.length > MAX_LENGTH) return Parsed(null, ValidationError.NotANumber)
        val value = normalized.toFloatOrNull()
        if (value == null || !value.isFinite()) return Parsed(null, ValidationError.NotANumber)
        if (value < min || value > max) return Parsed(null, ValidationError.OutOfRange(min, max))
        return Parsed(value, null)
    }

    private fun parseInteger(text: String, min: Int, max: Int): Parsed {
        val normalized = text.trim()
        if (normalized.isEmpty()) return Parsed(null, ValidationError.Empty)
        if (normalized.length > MAX_LENGTH) return Parsed(null, ValidationError.NotANumber)
        val value = normalized.toIntOrNull()
            ?: return if (normalized.replace(',', '.').toFloatOrNull()?.isFinite() == true) {
                Parsed(null, ValidationError.NotInteger)
            } else {
                Parsed(null, ValidationError.NotANumber)
            }
        if (value < min || value > max) {
            return Parsed(null, ValidationError.OutOfRange(min.toFloat(), max.toFloat()))
        }
        return Parsed(value.toFloat(), null)
    }

    companion object {
        const val MAX_LENGTH = 8
    }
}
