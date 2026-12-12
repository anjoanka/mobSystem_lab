package com.example.impactlogger.presentation.dashboard

import com.example.impactlogger.domain.model.BleConnectionState
import com.example.impactlogger.domain.model.BleDevice
import com.example.impactlogger.fakes.FakeActuatorRepository
import com.example.impactlogger.fakes.FakeBleRepository
import com.example.impactlogger.fakes.FakeRecordRepository
import com.example.impactlogger.fakes.MainDispatcherRule
import com.example.impactlogger.fakes.record
import com.example.impactlogger.fakes.testEngine
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.launch
import kotlinx.coroutines.test.UnconfinedTestDispatcher
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test

@OptIn(ExperimentalCoroutinesApi::class)
class DashboardViewModelTest {

    @get:Rule
    val mainRule = MainDispatcherRule()

    private val records = FakeRecordRepository()
    private val ble = FakeBleRepository()
    private val actuator = FakeActuatorRepository()

    @Test
    fun `state combines engine, ble and database`() = runTest {
        val engine = testEngine(records, ble, actuator)
        val vm = DashboardViewModel(engine, ble, records)
        backgroundScope.launch(UnconfinedTestDispatcher(testScheduler)) { vm.state.collect {} }

        repeat(7) { records.insert(record(timestamp = it.toLong(), synced = it < 3)) }
        ble.state.value = BleConnectionState.Connected
        ble.connectedDevice.value = BleDevice("ImpactHub-01", "AA", -50)

        val s = vm.state.value
        assertEquals(DashboardViewModel.RECENT_LIMIT, s.recentRecords.size)
        assertEquals(6L, s.recentRecords.first().timestamp)
        assertEquals(4, s.pendingRecords)
        assertEquals(BleConnectionState.Connected, s.bleState)
        assertEquals("ImpactHub-01", s.bleDeviceName)
    }

    @Test
    fun `quick actions control actuators through engine`() = runTest {
        val engine = testEngine(records, ble, actuator)
        val vm = DashboardViewModel(engine, ble, records)
        backgroundScope.launch(UnconfinedTestDispatcher(testScheduler)) { vm.state.collect {} }

        vm.onAction(DashboardAction.SetFlashlight(true))
        vm.onAction(DashboardAction.SetRelay(true))
        assertTrue(vm.state.value.engine.flashlightOn)
        assertTrue(vm.state.value.engine.relayOn)

        vm.onAction(DashboardAction.TestAlarm)
        assertTrue(vm.state.value.engine.alarmActive)
        assertEquals(1, actuator.vibrations)

        vm.onAction(DashboardAction.ResetAlarm)
        assertFalse(vm.state.value.engine.alarmActive)
        assertFalse(vm.state.value.engine.flashlightOn)
    }
}
