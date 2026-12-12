package com.example.impactlogger.fakes

import com.example.impactlogger.core.coroutines.DispatcherProvider
import com.example.impactlogger.core.logging.AppLogger
import com.example.impactlogger.core.time.TimeProvider
import com.example.impactlogger.domain.model.AccelerometerSample
import com.example.impactlogger.domain.model.AppSettings
import com.example.impactlogger.domain.model.BleConnectionState
import com.example.impactlogger.domain.model.BleDevice
import com.example.impactlogger.domain.model.CargoState
import com.example.impactlogger.domain.model.Prediction
import com.example.impactlogger.domain.model.SensorRecord
import com.example.impactlogger.domain.repository.ActuatorRepository
import com.example.impactlogger.domain.repository.BleRepository
import com.example.impactlogger.domain.repository.ClassifierRepository
import com.example.impactlogger.domain.repository.CloudRepository
import com.example.impactlogger.domain.repository.NetworkRepository
import com.example.impactlogger.domain.repository.RecordRepository
import com.example.impactlogger.domain.repository.SensorRepository
import com.example.impactlogger.domain.repository.SettingsRepository
import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.flow.map

class FakeLogger : AppLogger {
    val debug = mutableListOf<String>()
    val warnings = mutableListOf<String>()
    val errors = mutableListOf<Pair<String, Throwable?>>()

    override fun d(tag: String, message: String) {
        debug += message
    }

    override fun w(tag: String, message: String, error: Throwable?) {
        warnings += message
    }

    override fun e(tag: String, message: String, error: Throwable?) {
        errors += message to error
    }
}

class TestDispatcherProvider(dispatcher: CoroutineDispatcher) : DispatcherProvider {
    override val io: CoroutineDispatcher = dispatcher
    override val default: CoroutineDispatcher = dispatcher
}

class FakeTime(var now: Long = 10_000L) : TimeProvider {
    override fun now(): Long = now
}

class FakeSensorRepository(
    override val isAvailable: Boolean = true,
    private val error: Throwable? = null
) : SensorRepository {
    val samples = MutableSharedFlow<AccelerometerSample>(extraBufferCapacity = 64)

    override fun readings(): Flow<AccelerometerSample> =
        if (error != null) flow { throw error } else samples
}

class FakeClassifier(
    var next: Prediction = prediction(CargoState.CALM, 0.99f),
    override var isAvailable: Boolean = true
) : ClassifierRepository {
    var calls = 0
    var error: Exception? = null
    var lastWindow: FloatArray? = null
    var closed = false

    override fun classify(window: FloatArray): Prediction {
        error?.let { throw it }
        calls++
        lastWindow = window
        return next
    }

    override fun close() {
        closed = true
    }
}

fun prediction(state: CargoState, confidence: Float): Prediction {
    val probabilities = CargoState.MODEL_CLASSES.map { if (it == state) confidence else (1f - confidence) / 2f }
    return Prediction(state, confidence, probabilities, inferenceUs = 150)
}

fun record(
    id: Long = 0,
    timestamp: Long = 1_000L,
    gForce: Float = 1f,
    action: Boolean = false,
    synced: Boolean = false,
    state: CargoState = CargoState.CALM
) = SensorRecord(
    id = id,
    timestamp = timestamp,
    gForce = gForce,
    tiltDeg = 5f,
    state = state,
    confidence = 0.9f,
    actionTriggered = action,
    synced = synced
)

class FakeRecordRepository : RecordRepository {
    val records = MutableStateFlow<List<SensorRecord>>(emptyList())
    var insertError: Exception? = null
    var clearError: Exception? = null
    private var nextId = 1L

    override suspend fun insert(record: SensorRecord): Long {
        insertError?.let { throw it }
        val id = nextId++
        records.value = records.value + record.copy(id = id)
        return id
    }

    override fun observeLatest(limit: Int): Flow<List<SensorRecord>> =
        records.map { list -> list.sortedByDescending { it.timestamp }.take(limit) }

    override fun observeAlarms(limit: Int): Flow<List<SensorRecord>> =
        records.map { list -> list.filter { it.actionTriggered }.sortedByDescending { it.timestamp }.take(limit) }

    override fun observeCount(): Flow<Int> = records.map { it.size }

    override fun observeUnsyncedCount(): Flow<Int> = records.map { list -> list.count { !it.synced } }

    override suspend fun getUnsynced(limit: Int): List<SensorRecord> =
        records.value.filter { !it.synced }.sortedBy { it.timestamp }.take(limit)

    override suspend fun countUnsynced(): Int = records.value.count { !it.synced }

    override suspend fun markSynced(ids: List<Long>) {
        records.value = records.value.map { if (it.id in ids) it.copy(synced = true) else it }
    }

    override suspend fun clear() {
        clearError?.let { throw it }
        records.value = emptyList()
    }
}

class FakeCloudRepository : CloudRepository {
    val uploaded = mutableListOf<SensorRecord>()
    var failAfter: Int? = null
    var uploadError: Exception = java.io.IOException("network down")
    var ledStatus = false
    var ledError: Exception? = null

    override suspend fun upload(record: SensorRecord): String {
        val limit = failAfter
        if (limit != null && uploaded.size >= limit) throw uploadError
        uploaded += record
        return "-key${uploaded.size}"
    }

    override suspend fun fetchLedStatus(): Boolean {
        ledError?.let { throw it }
        return ledStatus
    }
}

class FakeNetworkRepository(var online: Boolean = true) : NetworkRepository {
    override fun isOnline(): Boolean = online
}

class FakeSettingsRepository(initial: AppSettings = AppSettings()) : SettingsRepository {
    private val _settings = MutableStateFlow(initial)
    override val settings: StateFlow<AppSettings> = _settings
    val saved = mutableListOf<AppSettings>()

    override fun save(settings: AppSettings) {
        saved += settings
        _settings.value = settings
    }
}

class FakeActuatorRepository(
    override val hasVibrator: Boolean = true,
    override val hasFlash: Boolean = true
) : ActuatorRepository {
    var vibrations = 0
    var flashlight = false

    override fun vibrate() {
        vibrations++
    }

    override fun setFlashlight(on: Boolean): Boolean {
        flashlight = on
        return hasFlash
    }
}

class FakeBleRepository : BleRepository {
    override val state = MutableStateFlow(BleConnectionState.Disconnected)
    override val connectedDevice = MutableStateFlow<BleDevice?>(null)
    val sent = mutableListOf<String>()
    var sendError: Exception? = null
    var connectError: Exception? = null
    val devices = listOf(
        BleDevice("ImpactHub-01", "AA:BB:CC:11:22:33", -58),
        BleDevice("Other", "00:00:00:00:00:01", -90)
    )

    override fun isSupported(device: BleDevice): Boolean = device.name == "ImpactHub-01"

    override suspend fun scan(): List<BleDevice> = devices

    override suspend fun connect(device: BleDevice) {
        connectError?.let { throw it }
        connectedDevice.value = device
        state.value = BleConnectionState.Connected
    }

    override fun disconnect() {
        connectedDevice.value = null
        state.value = BleConnectionState.Disconnected
    }

    override suspend fun send(command: String): String {
        sendError?.let { throw it }
        sent += command
        return "ACK"
    }

    override suspend fun readStatus(): String {
        sendError?.let { throw it }
        return "STATUS: battery=100%, impacts=0"
    }

    override fun notifications(): Flow<String> = flowOf("NOTIFY: battery=99%")
}
