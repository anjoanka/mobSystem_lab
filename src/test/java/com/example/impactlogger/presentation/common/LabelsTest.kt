package com.example.impactlogger.presentation.common

import com.example.impactlogger.domain.error.BusinessException
import com.example.impactlogger.domain.model.AlarmSource
import com.example.impactlogger.domain.model.BleConnectionState
import com.example.impactlogger.domain.model.CargoState
import com.example.impactlogger.domain.model.CloudStatus
import com.example.impactlogger.domain.model.RuleAction
import com.example.impactlogger.domain.model.RuleMetric
import com.example.impactlogger.domain.model.SettingsField
import com.example.impactlogger.domain.model.ValidationError
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class LabelsTest {

    @Test
    fun `all enums have labels`() {
        CargoState.entries.forEach {
            assertTrue(it.label().isNotBlank())
            assertTrue(it.emoji().isNotBlank())
        }
        CloudStatus.entries.forEach { assertTrue(it.label().isNotBlank()) }
        BleConnectionState.entries.forEach { assertTrue(it.label().isNotBlank()) }
        AlarmSource.entries.forEach { assertTrue(it.label().isNotBlank()) }
        RuleMetric.entries.forEach {
            assertTrue(it.label().isNotBlank())
            assertTrue(it.unit().isNotBlank())
        }
        RuleAction.entries.forEach { assertTrue(it.label().isNotBlank()) }
        SettingsField.entries.forEach { assertTrue(it.label().isNotBlank()) }
    }

    @Test
    fun `validation messages`() {
        assertEquals("Поле не може бути порожнім", ValidationError.Empty.message())
        assertEquals("Введіть число", ValidationError.NotANumber.message())
        assertEquals("Введіть ціле число", ValidationError.NotInteger.message())
        assertEquals("Допустимо від 1.2 до 8", ValidationError.OutOfRange(1.2f, 8f).message())
    }

    @Test
    fun `number formatting`() {
        assertEquals("2", formatNumber(2f))
        assertEquals("1.5", formatNumber(1.5f))
    }

    @Test
    fun `time is formatted as HH mm ss`() {
        assertTrue(formatTime(0L).matches(Regex("\\d{2}:\\d{2}:\\d{2}")))
    }

    @Test
    fun `error mapper hides technical details`() {
        assertEquals(UiErrorMapper.GENERIC_MESSAGE, UiErrorMapper.toMessage(java.io.IOException("timeout")))
        assertEquals("Текст", UiErrorMapper.toMessage(BusinessException("Текст")))
    }
}
