package com.example.impactlogger.domain.model

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class ModelsTest {

    @Test
    fun `cargo state parses known and unknown names`() {
        assertEquals(CargoState.IMPACT, CargoState.fromName("IMPACT"))
        assertEquals(CargoState.UNKNOWN, CargoState.fromName("garbage"))
        assertEquals(CargoState.UNKNOWN, CargoState.fromName(null))
    }

    @Test
    fun `model classes are in tensor order`() {
        assertEquals(listOf(CargoState.CALM, CargoState.MOTION, CargoState.IMPACT), CargoState.MODEL_CLASSES)
    }

    @Test
    fun `ble connected states`() {
        assertTrue(BleConnectionState.Connected.isConnected)
        assertTrue(BleConnectionState.Transferring.isConnected)
        assertFalse(BleConnectionState.Scanning.isConnected)
        assertFalse(BleConnectionState.Disconnected.isConnected)
    }

    @Test
    fun `impact command always uses dot as decimal separator`() {
        assertEquals("IMPACT:1.50", BleCommands.impact(1.5f))
    }

    @Test
    fun `confidence percent converts to fraction`() {
        assertEquals(0.7f, AppSettings(minAiConfidencePercent = 70).minAiConfidence, 0.0001f)
    }

    @Test
    fun `settings input is created from settings`() {
        val input = SettingsInput.from(AppSettings())
        assertEquals("2.0", input.impactThreshold)
        assertEquals("45", input.tiltLimit)
        assertEquals("70", input.aiConfidence)
        assertEquals(RuleMetric.G_FORCE, input.ruleMetric)
    }

    @Test
    fun `validation without errors is valid`() {
        assertTrue(SettingsValidation(AppSettings(), emptyMap()).isValid)
        assertFalse(SettingsValidation(null, emptyMap()).isValid)
        assertFalse(SettingsValidation(AppSettings(), mapOf(SettingsField.TILT_LIMIT to ValidationError.Empty)).isValid)
    }
}
