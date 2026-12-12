package com.example.impactlogger.presentation.settings

import com.example.impactlogger.domain.model.AppSettings
import com.example.impactlogger.domain.model.RuleAction
import com.example.impactlogger.domain.model.RuleMetric
import com.example.impactlogger.domain.model.SettingsField
import com.example.impactlogger.domain.usecase.ValidateSettingsUseCase
import com.example.impactlogger.fakes.FakeSettingsRepository
import com.example.impactlogger.fakes.MainDispatcherRule
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.launch
import kotlinx.coroutines.test.TestScope
import kotlinx.coroutines.test.UnconfinedTestDispatcher
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test

@OptIn(ExperimentalCoroutinesApi::class)
class SettingsViewModelTest {

    @get:Rule
    val mainRule = MainDispatcherRule()

    private val repository = FakeSettingsRepository(AppSettings(impactThresholdG = 3f))

    private fun TestScope.setup(): Pair<SettingsViewModel, MutableList<String>> {
        val vm = SettingsViewModel(repository, ValidateSettingsUseCase())
        val messages = mutableListOf<String>()
        backgroundScope.launch(UnconfinedTestDispatcher(testScheduler)) {
            vm.events.collect { if (it is SettingsEvent.ShowMessage) messages += it.text }
        }
        return vm to messages
    }

    @Test
    fun `initial input comes from saved settings`() = runTest {
        val (vm, _) = setup()
        assertEquals("3.0", vm.state.value.input.impactThreshold)
        assertFalse(vm.state.value.canSave)
    }

    @Test
    fun `valid change can be saved`() = runTest {
        val (vm, messages) = setup()
        vm.onAction(SettingsAction.ImpactThresholdChanged("2,5"))
        assertTrue(vm.state.value.canSave)
        vm.onAction(SettingsAction.Save)
        assertEquals(2.5f, repository.saved.last().impactThresholdG, 0f)
        assertFalse(vm.state.value.hasChanges)
        assertEquals(listOf("Налаштування збережено"), messages)
    }

    @Test
    fun `out of range value shows error and is not saved`() = runTest {
        val (vm, messages) = setup()
        vm.onAction(SettingsAction.TiltLimitChanged("150"))
        assertTrue(vm.state.value.errors.containsKey(SettingsField.TILT_LIMIT))
        assertFalse(vm.state.value.canSave)
        vm.onAction(SettingsAction.Save)
        assertTrue(repository.saved.isEmpty())
        assertEquals(listOf("Виправте помилки у формі"), messages)
    }

    @Test
    fun `letters and too long input are ignored`() = runTest {
        val (vm, _) = setup()
        vm.onAction(SettingsAction.ImpactThresholdChanged("abc"))
        vm.onAction(SettingsAction.ImpactThresholdChanged("1234567"))
        vm.onAction(SettingsAction.AiConfidenceChanged("7.5"))
        assertEquals("3.0", vm.state.value.input.impactThreshold)
        assertEquals("70", vm.state.value.input.aiConfidence)
        assertFalse(vm.state.value.hasChanges)
    }

    @Test
    fun `empty field is an error`() = runTest {
        val (vm, _) = setup()
        vm.onAction(SettingsAction.AiConfidenceChanged(""))
        assertTrue(vm.state.value.errors.containsKey(SettingsField.AI_CONFIDENCE))
    }

    @Test
    fun `rule can be configured`() = runTest {
        val (vm, _) = setup()
        vm.onAction(SettingsAction.RuleMetricChanged(RuleMetric.TILT))
        vm.onAction(SettingsAction.RuleThresholdChanged("30"))
        vm.onAction(SettingsAction.RuleActionChanged(RuleAction.FLASHLIGHT))
        vm.onAction(SettingsAction.RuleEnabledChanged(true))
        vm.onAction(SettingsAction.Save)
        val rule = repository.saved.last().customRule
        assertEquals(RuleMetric.TILT, rule.metric)
        assertEquals(30f, rule.threshold, 0f)
        assertEquals(RuleAction.FLASHLIGHT, rule.action)
    }

    @Test
    fun `reset restores defaults`() = runTest {
        val (vm, messages) = setup()
        vm.onAction(SettingsAction.ResetDefaults)
        assertEquals(AppSettings(), repository.saved.last())
        assertEquals("2.0", vm.state.value.input.impactThreshold)
        assertEquals(listOf("Повернено стандартні налаштування"), messages)
    }

    @Test
    fun `input filters`() {
        assertTrue(SettingsViewModel.isAllowedDecimal("1,5"))
        assertFalse(SettingsViewModel.isAllowedDecimal("-1"))
        assertTrue(SettingsViewModel.isAllowedInteger("75"))
        assertFalse(SettingsViewModel.isAllowedInteger("7.5"))
    }
}
