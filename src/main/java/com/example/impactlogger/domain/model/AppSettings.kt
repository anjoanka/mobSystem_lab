package com.example.impactlogger.domain.model

data class AppSettings(
    val impactThresholdG: Float = DEFAULT_IMPACT_THRESHOLD_G,
    val tiltLimitDeg: Float = DEFAULT_TILT_LIMIT_DEG,
    val minAiConfidencePercent: Int = DEFAULT_MIN_AI_CONFIDENCE,
    val customRule: CustomRule = CustomRule()
) {
    val minAiConfidence: Float get() = minAiConfidencePercent / 100f

    companion object {
        const val DEFAULT_IMPACT_THRESHOLD_G = 2.0f
        const val DEFAULT_TILT_LIMIT_DEG = 45f
        const val DEFAULT_MIN_AI_CONFIDENCE = 70

        const val MIN_IMPACT_THRESHOLD_G = 1.2f
        const val MAX_IMPACT_THRESHOLD_G = 8.0f
        const val MIN_TILT_LIMIT_DEG = 10f
        const val MAX_TILT_LIMIT_DEG = 90f
        const val MIN_AI_CONFIDENCE = 50
        const val MAX_AI_CONFIDENCE = 99
    }
}
