package com.example.impactlogger.domain.engine

import com.example.impactlogger.core.coroutines.DispatcherProvider
import com.example.impactlogger.core.logging.AppLogger
import com.example.impactlogger.core.time.TimeProvider
import com.example.impactlogger.domain.model.AccelerometerSample
import com.example.impactlogger.domain.model.AlarmSource
import com.example.impactlogger.domain.model.BleCommands
import com.example.impactlogger.domain.model.CargoState
import com.example.impactlogger.domain.model.CloudStatus
import com.example.impactlogger.domain.model.RuleAction
import com.example.impactlogger.domain.model.SensorRecord
import com.example.impactlogger.domain.model.SyncResult
import com.example.impactlogger.domain.processing.CircularBuffer
import com.example.impactlogger.domain.processing.NoiseFilter
import com.example.impactlogger.domain.processing.SensorMath
import com.example.impactlogger.domain.repository.ActuatorRepository
import com.example.impactlogger.domain.repository.BleRepository
import com.example.impactlogger.domain.repository.ClassifierRepository
import com.example.impactlogger.domain.repository.CloudRepository
import com.example.impactlogger.domain.repository.NetworkRepository
import com.example.impactlogger.domain.repository.RecordRepository
import com.example.impactlogger.domain.repository.SensorRepository
import com.example.impactlogger.domain.repository.SettingsRepository
import com.example.impactlogger.domain.usecase.EvaluateRulesUseCase
import com.example.impactlogger.domain.usecase.SyncRecordsUseCase
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharedFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.isActive
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import kotlin.math.abs

class SmartSystemEngine(
    private val sensorRepository: SensorRepository,
    private val classifier: ClassifierRepository,
    private val recordRepository: RecordRepository,
    private val cloudRepository: CloudRepository,
    private val networkRepository: NetworkRepository,
    private val settingsRepository: SettingsRepository,
    private val actuatorRepository: ActuatorRepository,
    private val bleRepository: BleRepository,
    private val evaluateRules: EvaluateRulesUseCase,
    private val syncRecords: SyncRecordsUseCase,
    private val noiseFilter: NoiseFilter,
    private val dispatchers: DispatcherProvider,
    private val time: TimeProvider,
    private val logger: AppLogger,
    private val scope: CoroutineScope
) {

    private val _state = MutableStateFlow(
        EngineState(
            isSensorAvailable = sensorRepository.isAvailable,
            isAiAvailable = classifier.isAvailable,
            hasFlash = actuatorRepository.hasFlash,
            hasVibrator = actuatorRepository.hasVibrator
        )
    )
    val state: StateFlow<EngineState> = _state.asStateFlow()

    private val _events = MutableSharedFlow<EngineEvent>(extraBufferCapacity = EVENT_BUFFER)
    val events: SharedFlow<EngineEvent> = _events.asSharedFlow()

    private val jobs = mutableListOf<Job>()
    private val window = CircularBuffer(ClassifierRepository.WINDOW_SIZE)
    private var aiPeak = 1f
    private var lastAutoRelay = false
    private var customRuleWasActive = false
    private var lastCriticalTime = Long.MIN_VALUE / 2

    val isRunning: Boolean get() = jobs.isNotEmpty()

    fun start() {
        if (isRunning) return
        _state.update { it.copy(isRunning = true) }
        jobs += scope.launch { collectSensor() }
        jobs += scope.launch { aiLoop() }
        jobs += scope.launch { recordLoop() }
        jobs += scope.launch { syncLoop() }
        jobs += scope.launch { controlLoop() }
        logger.d(TAG, "Engine started")
    }

    fun stop() {
        jobs.forEach { it.cancel() }
        jobs.clear()
        noiseFilter.reset()
        window.clear()
        _state.update { it.copy(isRunning = false) }
        logger.d(TAG, "Engine stopped")
    }

    fun setFlashlight(on: Boolean) {
        if (_state.value.flashlightOn == on) return
        actuatorRepository.setFlashlight(on)
        _state.update { it.copy(flashlightOn = on) }
    }

    fun setRelay(on: Boolean) {
        if (_state.value.relayOn == on) return
        _state.update { it.copy(relayOn = on) }
        _events.tryEmit(EngineEvent.RelayChanged(on))
    }

    fun testAlarm() {
        activateAlarm(_state.value.gForce, AlarmSource.TEST)
    }

    fun resetAlarm() {
        setFlashlight(false)
        _state.update { it.copy(alarmActive = false, alarmSource = null) }
    }

    private suspend fun collectSensor() {
        sensorRepository.readings()
            .catch { e -> report("Sensor error", e) }
            .collect { onSample(it) }
    }

    internal fun onSample(sample: AccelerometerSample) {
        val rawG = SensorMath.gForce(sample.x, sample.y, sample.z)
        val g = noiseFilter.denoiseGForce(rawG)
        val gravity = noiseFilter.smooth(sample)
        val tilt = SensorMath.tiltDeg(gravity.x, gravity.y, gravity.z)

        if (abs(g - 1f) > abs(aiPeak - 1f)) aiPeak = g

        _state.update { it.copy(x = sample.x, y = sample.y, z = sample.z, gForce = g, tiltDeg = tilt) }

        val settings = settingsRepository.settings.value
        val decision = evaluateRules(g, tilt, settings)

        if (decision.thresholdImpact) triggerCritical(g, AlarmSource.THRESHOLD)

        if (decision.relayOn != lastAutoRelay) {
            lastAutoRelay = decision.relayOn
            setRelay(decision.relayOn)
        }

        if (decision.customRuleTriggered && !customRuleWasActive) {
            runRuleAction(settings.customRule.action, g)
        }
        customRuleWasActive = decision.customRuleTriggered
        _state.update { it.copy(customRuleActive = decision.customRuleTriggered) }
    }

    private suspend fun aiLoop() {
        var step = 0
        while (scope.isActive) {
            delay(AI_SAMPLE_MS)
            window.add(takeAiSample())
            step++
            if (window.isFull() && step % AI_STEP == 0 && classifier.isAvailable) {
                classifyWindow()
            }
        }
    }

    private fun takeAiSample(): Float {
        val value = aiPeak
        aiPeak = _state.value.gForce
        return value
    }

    internal suspend fun classifyWindow() {
        val input = window.toArray()
        val prediction = try {
            withContext(dispatchers.default) { classifier.classify(input) }
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            report("Classification failed", e)
            return
        }

        val previous = _state.value.prediction?.state
        _state.update {
            it.copy(
                prediction = prediction,
                recordIntervalMs = if (prediction.state == CargoState.MOTION) RECORD_FAST_MS else RECORD_INTERVAL_MS
            )
        }
        if (prediction.state != previous) {
            logger.d(TAG, "AI: ${prediction.state} ${prediction.probabilities} ${prediction.inferenceUs} us")
        }

        val settings = settingsRepository.settings.value
        if (evaluateRules.isAiCritical(prediction, settings) && previous != CargoState.IMPACT) {
            val peak = input.maxByOrNull { abs(it - 1f) } ?: _state.value.gForce
            triggerCritical(peak, AlarmSource.AI)
        }
    }

    private fun triggerCritical(gForce: Float, source: AlarmSource) {
        val now = time.now()
        if (now - lastCriticalTime < CRITICAL_COOLDOWN_MS) return
        lastCriticalTime = now
        activateAlarm(gForce, source)
    }

    private fun activateAlarm(gForce: Float, source: AlarmSource) {
        actuatorRepository.vibrate()
        setFlashlight(true)
        _state.update { it.copy(alarmActive = true, alarmSource = source, lastAlarmG = gForce) }
        _events.tryEmit(EngineEvent.AlarmTriggered(gForce, source))
        logger.d(TAG, "CRITICAL ($source): $gForce g")

        scope.launch {
            saveRecord(gForce, actionTriggered = true, stateOverride = CargoState.IMPACT)
            sendBle(BleCommands.impact(gForce))
        }
    }

    private fun runRuleAction(action: RuleAction, value: Float) {
        logger.d(TAG, "Custom rule: $action (value=$value)")
        when (action) {
            RuleAction.VIBRATE -> actuatorRepository.vibrate()
            RuleAction.FLASHLIGHT -> setFlashlight(true)
            RuleAction.RELAY -> setRelay(true)
            RuleAction.BLE_COMMAND -> scope.launch { sendBle(BleCommands.RULE) }
        }
        _events.tryEmit(EngineEvent.RuleTriggered(action))
    }

    private suspend fun sendBle(command: String) {
        if (!bleRepository.state.value.isConnected) {
            logger.d(TAG, "BLE not connected, command skipped: $command")
            return
        }
        try {
            val answer = bleRepository.send(command)
            logger.d(TAG, "BLE $command -> $answer")
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            report("BLE send failed", e)
        }
    }

    private suspend fun recordLoop() {
        while (scope.isActive) {
            delay(_state.value.recordIntervalMs)
            saveRecord(_state.value.gForce, actionTriggered = false)
        }
    }

    internal suspend fun saveRecord(gForce: Float, actionTriggered: Boolean, stateOverride: CargoState? = null) {
        val s = _state.value
        val record = SensorRecord(
            timestamp = time.now(),
            gForce = gForce,
            tiltDeg = s.tiltDeg,
            state = stateOverride ?: s.prediction?.state ?: CargoState.UNKNOWN,
            confidence = s.prediction?.confidence ?: 0f,
            actionTriggered = actionTriggered
        )
        try {
            recordRepository.insert(record)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            report("DB insert failed", e)
        }
    }

    private suspend fun syncLoop() {
        while (scope.isActive) {
            delay(SYNC_INTERVAL_MS)
            runSync()
        }
    }

    internal suspend fun runSync() {
        val previous = _state.value.cloudStatus
        when (val result = syncRecords()) {
            is SyncResult.Success -> {
                _state.update { it.copy(cloudStatus = CloudStatus.Synced, lastSyncTime = time.now()) }
                if ((previous == CloudStatus.Pending || previous == CloudStatus.Error) && result.sent > 0) {
                    _events.tryEmit(EngineEvent.SyncRestored(result.sent))
                }
            }
            is SyncResult.Offline -> {
                _state.update { it.copy(cloudStatus = CloudStatus.Pending) }
                if (previous != CloudStatus.Pending) _events.tryEmit(EngineEvent.CloudOffline)
            }
            is SyncResult.Failed -> {
                _state.update { it.copy(cloudStatus = CloudStatus.Error) }
                if (previous != CloudStatus.Error) {
                    report("Cloud sync failed", result.error)
                } else {
                    logger.e(TAG, "Cloud sync failed again", result.error)
                }
            }
        }
    }

    private suspend fun controlLoop() {
        while (scope.isActive) {
            pollCloudCommand()
            delay(CONTROL_POLL_MS)
        }
    }

    internal suspend fun pollCloudCommand() {
        if (!networkRepository.isOnline()) return
        try {
            val led = cloudRepository.fetchLedStatus()
            if (led != _state.value.cloudLedOn) {
                _state.update { it.copy(cloudLedOn = led) }
                _events.tryEmit(EngineEvent.CloudCommand(led))
            }
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            logger.e(TAG, "Cloud command polling failed", e)
        }
    }

    private fun report(message: String, error: Throwable) {
        logger.e(TAG, message, error)
        _events.tryEmit(EngineEvent.Failure(error))
    }

    fun release() {
        stop()
        actuatorRepository.setFlashlight(false)
        classifier.close()
    }

    companion object {
        const val TAG = "SmartEngine"
        const val AI_SAMPLE_MS = 50L
        const val AI_STEP = 10
        const val RECORD_INTERVAL_MS = 500L
        const val RECORD_FAST_MS = 200L
        const val SYNC_INTERVAL_MS = 5000L
        const val CONTROL_POLL_MS = 3000L
        const val CRITICAL_COOLDOWN_MS = 1000L
        const val EVENT_BUFFER = 32
    }
}
