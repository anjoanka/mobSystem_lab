package com.example.impactlogger.fakes

import com.example.impactlogger.domain.engine.SmartSystemEngine
import com.example.impactlogger.domain.model.AppSettings
import com.example.impactlogger.domain.model.CustomRule
import com.example.impactlogger.domain.processing.NoiseFilter
import com.example.impactlogger.domain.usecase.EvaluateRulesUseCase
import com.example.impactlogger.domain.usecase.SyncRecordsUseCase
import kotlinx.coroutines.test.StandardTestDispatcher
import kotlinx.coroutines.test.TestScope

fun TestScope.testEngine(
    records: FakeRecordRepository = FakeRecordRepository(),
    ble: FakeBleRepository = FakeBleRepository(),
    actuator: FakeActuatorRepository = FakeActuatorRepository(),
    logger: FakeLogger = FakeLogger()
): SmartSystemEngine {
    val cloud = FakeCloudRepository()
    val network = FakeNetworkRepository()
    return SmartSystemEngine(
        sensorRepository = FakeSensorRepository(),
        classifier = FakeClassifier(),
        recordRepository = records,
        cloudRepository = cloud,
        networkRepository = network,
        settingsRepository = FakeSettingsRepository(AppSettings(customRule = CustomRule(enabled = false))),
        actuatorRepository = actuator,
        bleRepository = ble,
        evaluateRules = EvaluateRulesUseCase(),
        syncRecords = SyncRecordsUseCase(records, cloud, network),
        noiseFilter = NoiseFilter(),
        dispatchers = TestDispatcherProvider(StandardTestDispatcher(testScheduler)),
        time = FakeTime(),
        logger = logger,
        scope = backgroundScope
    )
}
