package com.example.impactlogger.domain.usecase

import com.example.impactlogger.domain.model.AppSettings
import com.example.impactlogger.domain.model.RuleAction
import com.example.impactlogger.domain.model.RuleMetric
import com.example.impactlogger.domain.model.SettingsField
import com.example.impactlogger.domain.model.SettingsInput
import com.example.impactlogger.domain.model.ValidationError
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class ValidateSettingsUseCaseTest {

    private val validate = ValidateSettingsUseCase()
    private val valid = SettingsInput.from(AppSettings())

    @Test
    fun `default settings are valid`() {
        val result = validate(valid)
        assertTrue(result.isValid)
        assertEquals(AppSettings(), result.settings)
    }

    @Test
    fun `comma is accepted as decimal separator`() {
        val result = validate(valid.copy(impactThreshold = "2,5"))
        assertEquals(2.5f, result.settings!!.impactThresholdG, 0.0001f)
    }

    @Test
    fun `spaces around number are trimmed`() {
        assertTrue(validate(valid.copy(tiltLimit = "  30 ")).isValid)
    }

    @Test
    fun `empty field gives Empty error`() {
        val result = validate(valid.copy(impactThreshold = "   "))
        assertFalse(result.isValid)
        assertNull(result.settings)
        assertEquals(ValidationError.Empty, result.errors[SettingsField.IMPACT_THRESHOLD])
    }

    @Test
    fun `letters give NotANumber error`() {
        assertEquals(ValidationError.NotANumber, validate(valid.copy(tiltLimit = "abc")).errors[SettingsField.TILT_LIMIT])
    }

    @Test
    fun `NaN and Infinity are rejected`() {
        assertEquals(ValidationError.NotANumber, validate(valid.copy(impactThreshold = "NaN")).errors[SettingsField.IMPACT_THRESHOLD])
        assertEquals(ValidationError.NotANumber, validate(valid.copy(impactThreshold = "Infinity")).errors[SettingsField.IMPACT_THRESHOLD])
    }

    @Test
    fun `too long input is rejected`() {
        assertEquals(ValidationError.NotANumber, validate(valid.copy(impactThreshold = "1234567890")).errors[SettingsField.IMPACT_THRESHOLD])
        assertEquals(ValidationError.NotANumber, validate(valid.copy(aiConfidence = "1234567890")).errors[SettingsField.AI_CONFIDENCE])
    }

    @Test
    fun `values outside range are rejected`() {
        assertEquals(
            ValidationError.OutOfRange(AppSettings.MIN_IMPACT_THRESHOLD_G, AppSettings.MAX_IMPACT_THRESHOLD_G),
            validate(valid.copy(impactThreshold = "0.5")).errors[SettingsField.IMPACT_THRESHOLD]
        )
        assertTrue(validate(valid.copy(impactThreshold = "100")).errors.containsKey(SettingsField.IMPACT_THRESHOLD))
        assertTrue(validate(valid.copy(tiltLimit = "-5")).errors.containsKey(SettingsField.TILT_LIMIT))
        assertTrue(validate(valid.copy(aiConfidence = "100")).errors.containsKey(SettingsField.AI_CONFIDENCE))
    }

    @Test
    fun `confidence must be an integer`() {
        assertEquals(ValidationError.NotInteger, validate(valid.copy(aiConfidence = "75.5")).errors[SettingsField.AI_CONFIDENCE])
        assertEquals(ValidationError.NotANumber, validate(valid.copy(aiConfidence = "x")).errors[SettingsField.AI_CONFIDENCE])
        assertEquals(ValidationError.Empty, validate(valid.copy(aiConfidence = "")).errors[SettingsField.AI_CONFIDENCE])
    }

    @Test
    fun `rule threshold range depends on metric`() {
        val tiltRule = valid.copy(ruleMetric = RuleMetric.TILT, ruleThreshold = "60")
        assertTrue(validate(tiltRule).isValid)
        val gRule = valid.copy(ruleMetric = RuleMetric.G_FORCE, ruleThreshold = "60")
        assertTrue(validate(gRule).errors.containsKey(SettingsField.RULE_THRESHOLD))
    }

    @Test
    fun `disabled rule is not validated`() {
        val result = validate(valid.copy(ruleEnabled = false, ruleThreshold = "oops"))
        assertTrue(result.isValid)
        assertFalse(result.settings!!.customRule.enabled)
        assertEquals(RuleMetric.G_FORCE.minValue, result.settings!!.customRule.threshold, 0f)
    }

    @Test
    fun `disabled rule keeps valid threshold`() {
        val result = validate(valid.copy(ruleEnabled = false, ruleThreshold = "3"))
        assertEquals(3f, result.settings!!.customRule.threshold, 0f)
    }

    @Test
    fun `several errors are reported together`() {
        val result = validate(valid.copy(impactThreshold = "", tiltLimit = "999", ruleThreshold = "a"))
        assertEquals(3, result.errors.size)
    }

    @Test
    fun `valid custom input is mapped to settings`() {
        val result = validate(
            valid.copy(
                impactThreshold = "3.5",
                tiltLimit = "60",
                aiConfidence = "85",
                ruleMetric = RuleMetric.TILT,
                ruleThreshold = "20",
                ruleAction = RuleAction.RELAY
            )
        )
        val s = result.settings!!
        assertEquals(3.5f, s.impactThresholdG, 0f)
        assertEquals(60f, s.tiltLimitDeg, 0f)
        assertEquals(85, s.minAiConfidencePercent)
        assertEquals(RuleAction.RELAY, s.customRule.action)
        assertEquals(20f, s.customRule.threshold, 0f)
    }
}
