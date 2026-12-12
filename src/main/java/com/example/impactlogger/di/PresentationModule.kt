package com.example.impactlogger.di

import com.example.impactlogger.presentation.analytics.AnalyticsViewModel
import com.example.impactlogger.presentation.dashboard.DashboardViewModel
import com.example.impactlogger.presentation.device.DeviceViewModel
import com.example.impactlogger.presentation.main.MainViewModel
import com.example.impactlogger.presentation.settings.SettingsViewModel
import org.koin.core.module.dsl.viewModel
import org.koin.dsl.module

val presentationModule = module {
    viewModel { MainViewModel(get(), get()) }
    viewModel { DashboardViewModel(get(), get(), get()) }
    viewModel { DeviceViewModel(get(), get(), get()) }
    viewModel { AnalyticsViewModel(get()) }
    viewModel { SettingsViewModel(get(), get()) }
}
