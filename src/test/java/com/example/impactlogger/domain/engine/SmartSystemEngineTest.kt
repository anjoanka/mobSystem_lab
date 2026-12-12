package com.example.impactlogger.domain.engine

import com.example.impactlogger.domain.model.AccelerometerSample
import com.example.impactlogger.domain.model.AlarmSource
import com.example.impactlogger.domain.model.AppSettings
import com.example.impactlogger.domain.model.BleConnectionState
import com.example.impactlogger.domain.model.CargoState
import com.example.impactlogger.domain.model.CloudStatus
import com.example.impactlogger.domain.model.CustomRule
import com.example.impactlogger.domain.model.RuleAction
import com.example.impactlogger.domain.model.RuleMetric
import com.example.impactlogger.domain.processing.NoiseFilter
import com.example.impactlogger.domain.processing.SensorMath
import com.example.impactlogger.domain.repository.SensorRepository
import com.example.impactlogger.domain.usecase.EvaluateRulesUseCase
import com.example.impactlogger.domain.usecase.SyncRecordsUseCase
import com.example.impactlogger.fakes.FakeActuatorRepository
import com.example.impactlogger.fakes.FakeBleRepository
import com.example.impactlogger.fakes.FakeClassifier
import com.example.impactlogger.fakes.FakeCloudRepository
import com.example.impactlogger.fakes.FakeLogger
import com.example.impactlogger.fakes.FakeNetworkRepository
import com.example.impactlogger.fakes.FakeRecordRepository
import com.example.impactlogger.fakes.FakeSensorRepository
import com.example.impactlogger.fakes.FakeSettingsRepository
import com.example.impactlogger.fakes.FakeTime
import com.example.impactlogger.fakes.TestDispatcherProvider
import com.example.impactlogger.fakes.prediction
import com.example.impactlogger.fakes.record
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.launch
import kotlinx.coroutines.test.StandardTestDispatcher
import kotlinx.coroutines.test.TestScope
import kotlinx.coroutines.test.UnconfinedTestDispatcher
import kotlinx.coroutines.test.advanceTimeBy
import kotlinx.coroutines.test.runCurrent
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

@OptIn(ExperimentalCoroutinesApi::class)
class SmartSystemEngineTest {

    private val sensor = FakeSensorRepository()
    private val classifier = FakeClassifier()
    private val records = FakeRecordRepository()
    private val cloud = FakeCloudRepository()
    private val network = FakeNetworkRepository()
    private val settings = FakeSettingsRepository(AppSettings(customRule = CustomRule(enabled = false)))
    private val actuator = FakeActuatorRepository()
    private val ble = FakeBleRepository()
    private val time = FakeTime()
    private val logger = FakeLogger()

    private val flat = AccelerometerSample(0f, 0f, SensorMath.GRAVITY)
    private fun g(value: Float) = AccelerometerSample(0f, 0f, value * SensorMath.GRAVITY)

    private fun TestScope.createEngine(sensorRepository: SensorRepository = sensor) = SmartSystemEngine(
        sensorRepository = sensorRepository,
        classifier = classifier,
        recordRepository = records,
        cloudRepository = cloud,
        networkRepository = network,
        settingsRepository = settings,
        actuatorRepository = actuator,
        bleRepository = ble,
        evaluateRules = EvaluateRulesUseCase(),
        syncRecords = SyncRecordsUseCase(records, cloud, network),
        noiseFilter = NoiseFilter(),
        dispatchers = TestDispatcherProvider(StandardTestDispatcher(testScheduler)),
        time = time,
        logger = logger,
        scope = backgroundScope
    )

    private fun TestScope.collectEvents(engine: SmartSystemEngine): MutableList<EngineEvent> {
        val events = mutableListOf<EngineEvent>()
        backgroundScope.launch(UnconfinedTestDispatcher(testScheduler)) {
            engine.events.collect { events += it }
        }
        return events
    }

    private fun enableRule(metric: RuleMetric, threshold: Float, action: RuleAction) {
        settings.save(AppSettings(customRule = CustomRule(true, metric, threshold, action)))
    }

    @Test
    fun `initial state reflects hardware`() = runTest {
        val engine = createEngine()
        val s = engine.state.value
        assertTrue(s.isSensorAvailable)
        assertTrue(s.isAiAvailable)
        assertTrue(s.hasFlash)
        assertTrue(s.hasVibrator)
        assertFalse(s.isRunning)
    }

    @Test
    fun `start and stop change running state`() = runTest {
        val engine = createEngine()
        engine.start()
        engine.start()
        assertTrue(engine.isRunning)
        assertTrue(engine.state.value.isRunning)
        engine.stop()
        assertFalse(engine.isRunning)
        assertFalse(engine.state.value.isRunning)
    }

    @Test
    fun `calm sample does not trigger anything`() = runTest {
        val engine = createEngine()
        engine.onSample(flat)
        val s = engine.state.value
        assertEquals(1f, s.gForce, 0.001f)
        assertEquals(0f, s.tiltDeg, 0.01f)
        assertFalse(s.alarmActive)
        assertEquals(0, actuator.vibrations)
    }

    @Test
    fun `impact above threshold activates actuators and saves event`() = runTest {
        val engine = createEngine()
        val events = collectEvents(engine)
        engine.onSample(g(2.5f))
        runCurrent()

        val s = engine.state.value
        assertTrue(s.alarmActive)
        assertEquals(AlarmSource.THRESHOLD, s.alarmSource)
        assertEquals(1, actuator.vibrations)
        assertTrue(actuator.flashlight)
        assertTrue(events.any { it is EngineEvent.AlarmTriggered && it.source == AlarmSource.THRESHOLD })
        val saved = records.records.value.single()
        assertTrue(saved.actionTriggered)
        assertEquals(CargoState.IMPACT, saved.state)
    }

    @Test
    fun `cooldown prevents double alarm from one impact`() = runTest {
        val engine = createEngine()
        engine.onSample(g(2.5f))
        engine.onSample(g(2.6f))
        assertEquals(1, actuator.vibrations)
        time.now += 1500
        engine.onSample(g(2.5f))
        assertEquals(2, actuator.vibrations)
    }

    @Test
    fun `critical state sends command to connected ble device`() = runTest {
        ble.state.value = BleConnectionState.Connected
        val engine = createEngine()
        engine.onSample(g(2.5f))
        runCurrent()
        assertEquals(listOf("IMPACT:2.50"), ble.sent)
    }

    @Test
    fun `ble command is skipped when device is not connected`() = runTest {
        val engine = createEngine()
        engine.onSample(g(2.5f))
        runCurrent()
        assertTrue(ble.sent.isEmpty())
        assertTrue(logger.debug.any { it.contains("BLE not connected") })
    }

    @Test
    fun `ble error is reported`() = runTest {
        ble.state.value = BleConnectionState.Connected
        ble.sendError = IllegalStateException("gatt error")
        val engine = createEngine()
        val events = collectEvents(engine)
        engine.onSample(g(2.5f))
        runCurrent()
        assertTrue(events.any { it is EngineEvent.Failure })
        assertTrue(logger.errors.isNotEmpty())
    }

    @Test
    fun `tilt over limit turns relay on and back off`() = runTest {
        val engine = createEngine()
        val events = collectEvents(engine)
        engine.onSample(AccelerometerSample(SensorMath.GRAVITY, 0f, 0f))
        assertTrue(engine.state.value.relayOn)
        assertTrue(events.contains(EngineEvent.RelayChanged(true)))
        repeat(30) { engine.onSample(flat) }
        assertFalse(engine.state.value.relayOn)
        assertTrue(events.contains(EngineEvent.RelayChanged(false)))
    }

    @Test
    fun `custom vibrate rule fires once per crossing`() = runTest {
        enableRule(RuleMetric.G_FORCE, 1.5f, RuleAction.VIBRATE)
        val engine = createEngine()
        val events = collectEvents(engine)
        engine.onSample(g(1.7f))
        engine.onSample(g(1.7f))
        assertEquals(1, actuator.vibrations)
        assertTrue(engine.state.value.customRuleActive)
        assertTrue(events.contains(EngineEvent.RuleTriggered(RuleAction.VIBRATE)))
        engine.onSample(flat)
        assertFalse(engine.state.value.customRuleActive)
        engine.onSample(g(1.7f))
        assertEquals(2, actuator.vibrations)
    }

    @Test
    fun `custom flashlight rule turns flashlight on`() = runTest {
        enableRule(RuleMetric.G_FORCE, 1.2f, RuleAction.FLASHLIGHT)
        val engine = createEngine()
        engine.onSample(g(1.5f))
        assertTrue(engine.state.value.flashlightOn)
        assertTrue(actuator.flashlight)
    }

    @Test
    fun `custom tilt rule can switch relay`() = runTest {
        enableRule(RuleMetric.TILT, 20f, RuleAction.RELAY)
        val engine = createEngine()
        engine.onSample(AccelerometerSample(5f, 0f, 8.4f))
        assertTrue(engine.state.value.relayOn)
    }

    @Test
    fun `custom ble rule sends rule command`() = runTest {
        ble.state.value = BleConnectionState.Connected
        enableRule(RuleMetric.G_FORCE, 1.2f, RuleAction.BLE_COMMAND)
        val engine = createEngine()
        engine.onSample(g(1.5f))
        runCurrent()
        assertEquals(listOf("RULE:TRIGGERED"), ble.sent)
    }

    @Test
    fun `ai impact with enough confidence triggers alarm`() = runTest {
        classifier.next = prediction(CargoState.IMPACT, 0.95f)
        val engine = createEngine()
        engine.start()
        advanceTimeBy(SmartSystemEngine.AI_SAMPLE_MS * SmartSystemEngine.AI_STEP * 2 + 10)
        runCurrent()
        val s = engine.state.value
        assertEquals(CargoState.IMPACT, s.prediction?.state)
        assertTrue(s.alarmActive)
        assertEquals(AlarmSource.AI, s.alarmSource)
        assertEquals(20, classifier.lastWindow?.size)
        engine.stop()
    }

    @Test
    fun `ai impact with low confidence does not trigger alarm`() = runTest {
        classifier.next = prediction(CargoState.IMPACT, 0.5f)
        val engine = createEngine()
        engine.start()
        advanceTimeBy(1100)
        runCurrent()
        assertFalse(engine.state.value.alarmActive)
        engine.stop()
    }

    @Test
    fun `ai motion speeds up database recording`() = runTest {
        classifier.next = prediction(CargoState.MOTION, 0.9f)
        val engine = createEngine()
        engine.start()
        advanceTimeBy(1100)
        runCurrent()
        assertEquals(SmartSystemEngine.RECORD_FAST_MS, engine.state.value.recordIntervalMs)
        engine.stop()
    }

    @Test
    fun `classifier error is reported`() = runTest {
        classifier.error = IllegalStateException("bad tensor")
        val engine = createEngine()
        val events = collectEvents(engine)
        engine.start()
        advanceTimeBy(1100)
        runCurrent()
        assertTrue(events.any { it is EngineEvent.Failure })
        assertNull(engine.state.value.prediction)
        engine.stop()
    }

    @Test
    fun `unavailable model is never called`() = runTest {
        classifier.isAvailable = false
        val engine = createEngine()
        engine.start()
        advanceTimeBy(2100)
        runCurrent()
        assertEquals(0, classifier.calls)
        engine.stop()
    }

    @Test
    fun `record loop writes regular records`() = runTest {
        val engine = createEngine()
        engine.start()
        advanceTimeBy(1100)
        runCurrent()
        val saved = records.records.value
        assertTrue(saved.size >= 2)
        assertTrue(saved.none { it.actionTriggered })
        engine.stop()
    }

    @Test
    fun `sensor samples from flow are processed`() = runTest {
        val engine = createEngine()
        engine.start()
        runCurrent()
        sensor.samples.tryEmit(g(2.5f))
        runCurrent()
        assertTrue(engine.state.value.alarmActive)
        engine.stop()
    }

    @Test
    fun `sensor error is reported`() = runTest {
        val engine = createEngine(FakeSensorRepository(error = IllegalStateException("sensor broken")))
        val events = collectEvents(engine)
        engine.start()
        runCurrent()
        assertTrue(events.any { it is EngineEvent.Failure })
        engine.stop()
    }

    @Test
    fun `successful sync marks cloud synced`() = runTest {
        records.insert(record(timestamp = 1))
        val engine = createEngine()
        engine.runSync()
        assertEquals(CloudStatus.Synced, engine.state.value.cloudStatus)
        assertEquals(time.now, engine.state.value.lastSyncTime)
        assertEquals(1, cloud.uploaded.size)
    }

    @Test
    fun `offline then online sync reports restore`() = runTest {
        val engine = createEngine()
        val events = collectEvents(engine)
        network.online = false
        records.insert(record(timestamp = 1))
        engine.runSync()
        engine.runSync()
        assertEquals(CloudStatus.Pending, engine.state.value.cloudStatus)
        assertEquals(1, events.count { it == EngineEvent.CloudOffline })

        network.online = true
        engine.runSync()
        assertEquals(CloudStatus.Synced, engine.state.value.cloudStatus)
        assertTrue(events.contains(EngineEvent.SyncRestored(1)))
    }

    @Test
    fun `sync failure is reported once`() = runTest {
        cloud.failAfter = 0
        records.insert(record(timestamp = 1))
        val engine = createEngine()
        val events = collectEvents(engine)
        engine.runSync()
        engine.runSync()
        assertEquals(CloudStatus.Error, engine.state.value.cloudStatus)
        assertEquals(1, events.count { it is EngineEvent.Failure })
        assertEquals(2, logger.errors.size)
    }

    @Test
    fun `cloud command changes lamp`() = runTest {
        cloud.ledStatus = true
        val engine = createEngine()
        val events = collectEvents(engine)
        engine.pollCloudCommand()
        assertTrue(engine.state.value.cloudLedOn)
        assertTrue(events.contains(EngineEvent.CloudCommand(true)))
    }

    @Test
    fun `cloud command is skipped offline and errors are logged`() = runTest {
        cloud.ledStatus = true
        network.online = false
        val engine = createEngine()
        engine.pollCloudCommand()
        assertFalse(engine.state.value.cloudLedOn)

        network.online = true
        cloud.ledError = IllegalStateException("HTTP 500")
        engine.pollCloudCommand()
        assertFalse(engine.state.value.cloudLedOn)
        assertEquals(1, logger.errors.size)
    }

    @Test
    fun `database error is reported`() = runTest {
        records.insertError = IllegalStateException("disk full")
        val engine = createEngine()
        val events = collectEvents(engine)
        engine.saveRecord(1f, actionTriggered = false)
        assertTrue(events.any { it is EngineEvent.Failure })
    }

    @Test
    fun `manual controls work`() = runTest {
        val engine = createEngine()
        engine.setFlashlight(true)
        engine.setFlashlight(true)
        engine.setRelay(true)
        assertTrue(engine.state.value.flashlightOn)
        assertTrue(engine.state.value.relayOn)

        engine.testAlarm()
        assertEquals(AlarmSource.TEST, engine.state.value.alarmSource)
        assertEquals(1, actuator.vibrations)

        engine.resetAlarm()
        assertFalse(engine.state.value.alarmActive)
        assertFalse(engine.state.value.flashlightOn)
        assertFalse(actuator.flashlight)
    }

    @Test
    fun `release stops engine and frees resources`() = runTest {
        val engine = createEngine()
        engine.start()
        engine.setFlashlight(true)
        engine.release()
        assertFalse(engine.isRunning)
        assertTrue(classifier.closed)
        assertFalse(actuator.flashlight)
    }
}
