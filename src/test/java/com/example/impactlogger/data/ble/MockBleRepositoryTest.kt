package com.example.impactlogger.data.ble

import com.example.impactlogger.domain.error.BusinessException
import com.example.impactlogger.domain.model.BleCommands
import com.example.impactlogger.domain.model.BleConnectionState
import com.example.impactlogger.fakes.FakeLogger
import kotlinx.coroutines.flow.take
import kotlinx.coroutines.flow.toList
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Assert.fail
import org.junit.Test

class MockBleRepositoryTest {

    private val repository = MockBleRepository(FakeLogger())

    @Test
    fun `scan finds hub and foreign device`() = runTest {
        val devices = repository.scan()
        assertEquals(2, devices.size)
        assertTrue(repository.isSupported(devices[0]))
        assertFalse(repository.isSupported(devices[1]))
        assertEquals(BleConnectionState.Disconnected, repository.state.value)
    }

    @Test
    fun `full session with hub`() = runTest {
        val hub = repository.scan().first()
        repository.connect(hub)
        assertEquals(BleConnectionState.Connected, repository.state.value)
        assertEquals(hub, repository.connectedDevice.value)

        assertEquals("PONG", repository.send(BleCommands.PING))
        assertEquals("ACK: impact #1 saved", repository.send(BleCommands.impact(2f)))
        assertEquals("ACK: rule event", repository.send(BleCommands.RULE))
        assertEquals("ERROR: unknown command", repository.send("HELLO"))
        assertEquals("STATUS: battery=100%, impacts=1", repository.readStatus())
        assertEquals("OK: RESET", repository.send(BleCommands.RESET))

        val notifications = repository.notifications().take(2).toList()
        assertEquals(listOf("NOTIFY: battery=99%", "NOTIFY: battery=98%"), notifications)

        repository.disconnect()
        assertEquals(BleConnectionState.Disconnected, repository.state.value)
        assertNull(repository.connectedDevice.value)
        assertTrue(repository.notifications().toList().isEmpty())
    }

    @Test
    fun `foreign device cannot be connected`() = runTest {
        val other = repository.scan()[1]
        try {
            repository.connect(other)
            fail("Expected BusinessException")
        } catch (e: BusinessException) {
            assertEquals(BleConnectionState.Disconnected, repository.state.value)
        }
    }

    @Test(expected = BusinessException::class)
    fun `send without connection fails`() = runTest {
        repository.send(BleCommands.PING)
    }

    @Test(expected = BusinessException::class)
    fun `status without connection fails`() = runTest {
        repository.readStatus()
    }
}
