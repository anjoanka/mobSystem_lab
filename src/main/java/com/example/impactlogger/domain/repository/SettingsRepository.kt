package com.example.impactlogger.domain.repository

import com.example.impactlogger.domain.model.AppSettings
import kotlinx.coroutines.flow.StateFlow

interface SettingsRepository {
    val settings: StateFlow<AppSettings>
    fun save(settings: AppSettings)
}
