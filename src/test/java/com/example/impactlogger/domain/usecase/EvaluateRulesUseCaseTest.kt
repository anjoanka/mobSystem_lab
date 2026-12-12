package com.example.impactlogger.domain.usecase

import com.example.impactlogger.domain.model.AppSettings
import com.example.impactlogger.domain.model.CargoState
import com.example.impactlogger.domain.model.CustomRule
import com.example.impactlogger.domain.model.RuleMetric
import com.example.impactlogger.fakes.prediction
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class EvaluateRulesUseCaseTest {

    private val evaluate = EvaluateRulesUseCase()
    private val settings = AppSettings(impactThresholdG = 2f, tiltLimitDeg = 45f)

    @Test
    fun `calm sample triggers nothing`() {
        val decision = evaluate(1f, 0f, settings.copy(customRule = CustomRule(enabled = false)))
        assertFalse(decision.thresholdImpact)
        assertFalse(decision.relayOn)
        assertFalse(decision.customRuleTriggered)
    }

    @Test
    fun `g equal to threshold is an impact`() {
        assertTrue(evaluate(2f, 0f, settings).thresholdImpact)
    }

    @Test
    fun `tilt above limit turns relay on`() {
        assertTrue(evaluate(1f, 46f, settings).relayOn)
        assertFalse(evaluate(1f, 45f, settings).relayOn)
    }

    @Test
    fun `custom g rule fires above its own threshold`() {
        val s = settings.copy(customRule = CustomRule(enabled = true, metric = RuleMetric.G_FORCE, threshold = 1.5f))
        assertTrue(evaluate(1.6f, 0f, s).customRuleTriggered)
        assertFalse(evaluate(1.4f, 0f, s).customRuleTriggered)
    }

    @Test
    fun `custom tilt rule uses tilt value`() {
        val s = settings.copy(customRule = CustomRule(enabled = true, metric = RuleMetric.TILT, threshold = 30f))
        assertTrue(evaluate(1f, 31f, s).customRuleTriggered)
        assertFalse(evaluate(3f, 10f, s).customRuleTriggered)
    }

    @Test
    fun `disabled custom rule never fires`() {
        val s = settings.copy(customRule = CustomRule(enabled = false, threshold = 1.1f))
        assertFalse(evaluate(5f, 0f, s).customRuleTriggered)
    }

    @Test
    fun `ai impact is critical only with enough confidence`() {
        val s = AppSettings(minAiConfidencePercent = 70)
        assertTrue(evaluate.isAiCritical(prediction(CargoState.IMPACT, 0.9f), s))
        assertFalse(evaluate.isAiCritical(prediction(CargoState.IMPACT, 0.6f), s))
        assertFalse(evaluate.isAiCritical(prediction(CargoState.MOTION, 0.99f), s))
    }
}
