package com.example.impactlogger.domain.model

enum class RuleMetric(val minValue: Float, val maxValue: Float) {
    G_FORCE(1.1f, 8.0f),
    TILT(5f, 90f)
}
