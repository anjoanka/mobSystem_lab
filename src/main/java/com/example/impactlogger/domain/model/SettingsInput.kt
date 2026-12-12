package com.example.impactlogger.domain.model

data class SettingsInput(
    val impactThreshold: String,
    val tiltLimit: String,
    val aiConfidence: String,
    val ruleEnabled: Boolean,
    val ruleMetric: RuleMetric,
    val ruleThreshold: String,
    val ruleAction: RuleAction
) {
    companion object {
        fun from(settings: AppSettings): SettingsInput = SettingsInput(
            impactThreshold = settings.impactThresholdG.toString(),
            tiltLimit = settings.tiltLimitDeg.toInt().toString(),
            aiConfidence = settings.minAiConfidencePercent.toString(),
            ruleEnabled = settings.customRule.enabled,
            ruleMetric = settings.customRule.metric,
            ruleThreshold = settings.customRule.threshold.toString(),
            ruleAction = settings.customRule.action
        )
    }
}
