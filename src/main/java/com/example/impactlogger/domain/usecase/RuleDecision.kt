package com.example.impactlogger.domain.usecase

data class RuleDecision(
    val thresholdImpact: Boolean,
    val relayOn: Boolean,
    val customRuleTriggered: Boolean
)
