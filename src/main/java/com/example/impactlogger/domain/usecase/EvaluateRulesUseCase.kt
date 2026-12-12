package com.example.impactlogger.domain.usecase

import com.example.impactlogger.domain.model.AppSettings
import com.example.impactlogger.domain.model.CargoState
import com.example.impactlogger.domain.model.Prediction
import com.example.impactlogger.domain.model.RuleMetric

class EvaluateRulesUseCase {

    operator fun invoke(gForce: Float, tiltDeg: Float, settings: AppSettings): RuleDecision {
        val rule = settings.customRule
        val ruleValue = when (rule.metric) {
            RuleMetric.G_FORCE -> gForce
            RuleMetric.TILT -> tiltDeg
        }
        return RuleDecision(
            thresholdImpact = gForce >= settings.impactThresholdG,
            relayOn = tiltDeg > settings.tiltLimitDeg,
            customRuleTriggered = rule.enabled && ruleValue > rule.threshold
        )
    }

    fun isAiCritical(prediction: Prediction, settings: AppSettings): Boolean =
        prediction.state == CargoState.IMPACT && prediction.confidence >= settings.minAiConfidence
}
