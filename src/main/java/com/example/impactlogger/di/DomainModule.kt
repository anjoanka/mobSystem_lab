package com.example.impactlogger.di

import com.example.impactlogger.core.logging.AppLogger
import com.example.impactlogger.domain.engine.SmartSystemEngine
import com.example.impactlogger.domain.processing.NoiseFilter
import com.example.impactlogger.domain.usecase.EvaluateRulesUseCase
import com.example.impactlogger.domain.usecase.SyncRecordsUseCase
import com.example.impactlogger.domain.usecase.ValidateSettingsUseCase
import kotlinx.coroutines.CoroutineExceptionHandler
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import org.koin.dsl.module

val domainModule = module {
    factory { EvaluateRulesUseCase() }
    factory { ValidateSettingsUseCase() }
    factory { SyncRecordsUseCase(get(), get(), get()) }
    factory { NoiseFilter() }

    single {
        val logger: AppLogger = get()
        val handler = CoroutineExceptionHandler { _, error ->
            logger.e(SmartSystemEngine.TAG, "Uncaught engine error", error)
        }
        SmartSystemEngine(
            sensorRepository = get(),
            classifier = get(),
            recordRepository = get(),
            cloudRepository = get(),
            networkRepository = get(),
            settingsRepository = get(),
            actuatorRepository = get(),
            bleRepository = get(),
            evaluateRules = get(),
            syncRecords = get(),
            noiseFilter = get(),
            dispatchers = get(),
            time = get(),
            logger = logger,
            scope = CoroutineScope(SupervisorJob() + Dispatchers.Main.immediate + handler)
        )
    }
}
