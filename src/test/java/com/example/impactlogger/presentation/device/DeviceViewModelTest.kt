package com.example.impactlogger.presentation.device

import com.example.impactlogger.domain.error.BusinessException
import com.example.impactlogger.domain.model.BleConnectionState
import com.example.impactlogger.fakes.FakeBleRepository
import com.example.impactlogger.fakes.FakeLogger
import com.example.impactlogger.fakes.FakeTime
import com.example.impactlogger.fakes.MainDispatcherRule
import com.example.impactlogger.presentation.common.UiErrorMapper
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.launch
import kotlinx.coroutines.test.TestScope
import kotlinx.coroutines.test.UnconfinedTestDispatcher
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test

@OptIn(ExperimentalCoroutinesApi::class)
class DeviceViewModelTest {

    @get:Rule
    val mainRule = MainDispatcherRule()

    private val ble = FakeBleRepository()
    private val logger = FakeLogger()

    private fun TestScope.setup(): Pair<DeviceViewModel, MutableList<String>> {
        val vm = DeviceViewModel(ble, FakeTime(), logger)
        val messages = mutableListOf<String>()
        backgroundScope.launch(UnconfinedTestDispatcher(testScheduler)) {
            vm.events.collect { if (it is DeviceEvent.ShowMessage) messages += it.text }
        }
        return vm to messages
    }

    @Test
    fun `scan shows found devices`() = runTest {
        val (vm, _) = setup()
        vm.onAction(DeviceAction.StartScan)
        assertEquals(2, vm.state.value.devices.size)
        assertTrue(vm.state.value.log.last().contains("Знайдено пристроїв: 2"))
    }

    @Test
    fun `unsupported device is rejected with message`() = runTest {
        val (vm, messages) = setup()
        vm.onAction(DeviceAction.Connect(ble.devices[1]))
        assertEquals(listOf("Цей пристрій не підтримується"), messages)
        assertEquals(BleConnectionState.Disconnected, vm.state.value.bleState)
    }

    @Test
    fun `connect, send, read status and disconnect`() = runTest {
        val (vm, _) = setup()
        vm.onAction(DeviceAction.Connect(ble.devices[0]))
        assertEquals(BleConnectionState.Connected, vm.state.value.bleState)
        assertEquals("ImpactHub-01", vm.state.value.connectedDevice?.name)
        assertTrue(vm.state.value.log.any { it.contains("NOTIFY") })

        vm.onAction(DeviceAction.SendCommand("PING"))
        assertEquals(listOf("PING"), ble.sent)
        assertTrue(vm.state.value.log.last().contains("ACK"))

        vm.onAction(DeviceAction.ReadStatus)
        assertTrue(vm.state.value.log.last().contains("STATUS"))

        vm.onAction(DeviceAction.Disconnect)
        assertEquals(BleConnectionState.Disconnected, vm.state.value.bleState)

        vm.onAction(DeviceAction.ClearLog)
        assertTrue(vm.state.value.log.isEmpty())
    }

    @Test
    fun `business error text is shown as is`() = runTest {
        val (vm, messages) = setup()
        ble.sendError = BusinessException("Немає з'єднання з пристроєм")
        vm.onAction(DeviceAction.SendCommand("PING"))
        assertEquals(listOf("Немає з'єднання з пристроєм"), messages)
    }

    @Test
    fun `technical error is hidden and logged`() = runTest {
        val (vm, messages) = setup()
        ble.sendError = IllegalStateException("GATT 133")
        vm.onAction(DeviceAction.ReadStatus)
        assertEquals(listOf(UiErrorMapper.GENERIC_MESSAGE), messages)
        assertEquals(1, logger.errors.size)
    }
}
