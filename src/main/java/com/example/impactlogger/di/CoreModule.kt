package com.example.impactlogger.di

import com.example.impactlogger.BuildConfig
import com.example.impactlogger.core.coroutines.DefaultDispatcherProvider
import com.example.impactlogger.core.coroutines.DispatcherProvider
import com.example.impactlogger.core.logging.AppLogger
import com.example.impactlogger.core.logging.DebugLogger
import com.example.impactlogger.core.logging.ReleaseLogger
import com.example.impactlogger.core.time.SystemTimeProvider
import com.example.impactlogger.core.time.TimeProvider
import org.koin.dsl.module

val coreModule = module {
    single<AppLogger> { if (BuildConfig.DEBUG) DebugLogger() else ReleaseLogger() }
    single<DispatcherProvider> { DefaultDispatcherProvider() }
    single<TimeProvider> { SystemTimeProvider() }
}
