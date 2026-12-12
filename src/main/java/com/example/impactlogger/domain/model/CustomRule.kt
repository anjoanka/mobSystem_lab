package com.example.impactlogger.domain.model

data class CustomRule(
    val enabled: Boolean = true,
    val metric: RuleMetric = RuleMetric.G_FORCE,
    val threshold: Float = 1.5f,
    val action: RuleAction = RuleAction.VIBRATE
)
