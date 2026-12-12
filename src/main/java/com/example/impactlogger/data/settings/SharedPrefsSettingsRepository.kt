package com.example.impactlogger.data.settings

import android.content.Context
import com.example.impactlogger.domain.model.AppSettings
import com.example.impactlogger.domain.model.CustomRule
import com.example.impactlogger.domain.model.RuleAction
import com.example.impactlogger.domain.model.RuleMetric
import com.example.impactlogger.domain.repository.SettingsRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow

class SharedPrefsSettingsRepository(context: Context) : SettingsRepository {

    private val prefs = context.applicationContext.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)

    private val _settings = MutableStateFlow(load())
    override val settings: StateFlow<AppSettings> = _settings.asStateFlow()

    override fun save(settings: AppSettings) {
        prefs.edit()
            .putFloat(KEY_IMPACT, settings.impactThresholdG)
            .putFloat(KEY_TILT, settings.tiltLimitDeg)
            .putInt(KEY_CONFIDENCE, settings.minAiConfidencePercent)
            .putBoolean(KEY_RULE_ENABLED, settings.customRule.enabled)
            .putString(KEY_RULE_METRIC, settings.customRule.metric.name)
            .putFloat(KEY_RULE_THRESHOLD, settings.customRule.threshold)
            .putString(KEY_RULE_ACTION, settings.customRule.action.name)
            .apply()
        _settings.value = settings
    }

    private fun load(): AppSettings {
        val defaults = AppSettings()
        val rule = defaults.customRule
        return AppSettings(
            impactThresholdG = prefs.getFloat(KEY_IMPACT, defaults.impactThresholdG),
            tiltLimitDeg = prefs.getFloat(KEY_TILT, defaults.tiltLimitDeg),
            minAiConfidencePercent = prefs.getInt(KEY_CONFIDENCE, defaults.minAiConfidencePercent),
            customRule = CustomRule(
                enabled = prefs.getBoolean(KEY_RULE_ENABLED, rule.enabled),
                metric = RuleMetric.entries.firstOrNull { it.name == prefs.getString(KEY_RULE_METRIC, null) }
                    ?: rule.metric,
                threshold = prefs.getFloat(KEY_RULE_THRESHOLD, rule.threshold),
                action = RuleAction.entries.firstOrNull { it.name == prefs.getString(KEY_RULE_ACTION, null) }
                    ?: rule.action
            )
        )
    }

    companion object {
        const val PREFS_NAME = "impact_logger_settings"
        const val KEY_IMPACT = "impact_threshold_g"
        const val KEY_TILT = "tilt_limit_deg"
        const val KEY_CONFIDENCE = "ai_confidence"
        const val KEY_RULE_ENABLED = "rule_enabled"
        const val KEY_RULE_METRIC = "rule_metric"
        const val KEY_RULE_THRESHOLD = "rule_threshold"
        const val KEY_RULE_ACTION = "rule_action"
    }
}
