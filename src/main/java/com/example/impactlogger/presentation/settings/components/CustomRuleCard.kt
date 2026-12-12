package com.example.impactlogger.presentation.settings.components

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import com.example.impactlogger.domain.model.AppSettings
import com.example.impactlogger.domain.model.RuleAction
import com.example.impactlogger.domain.model.RuleMetric
import com.example.impactlogger.domain.model.SettingsInput
import com.example.impactlogger.domain.model.ValidationError
import com.example.impactlogger.presentation.common.components.SectionCard
import com.example.impactlogger.presentation.common.components.SwitchLine
import com.example.impactlogger.presentation.common.formatNumber
import com.example.impactlogger.presentation.common.label
import com.example.impactlogger.presentation.common.unit
import com.example.impactlogger.presentation.settings.SettingsAction
import com.example.impactlogger.presentation.theme.ImpactLoggerTheme

@Composable
fun CustomRuleCard(
    input: SettingsInput,
    error: ValidationError?,
    onAction: (SettingsAction) -> Unit
) {
    val metric = input.ruleMetric
    SectionCard(title = "Smart-сценарій") {
        SwitchLine(
            label = "Увімкнути правило",
            checked = input.ruleEnabled,
            onChange = { onAction(SettingsAction.RuleEnabledChanged(it)) }
        )
        Text("Якщо…", style = MaterialTheme.typography.bodyMedium)
        OptionChips(
            options = RuleMetric.entries,
            selected = metric,
            labelOf = { it.label() },
            onSelect = { onAction(SettingsAction.RuleMetricChanged(it)) },
            enabled = input.ruleEnabled
        )
        NumberSettingField(
            label = "більше ніж",
            value = input.ruleThreshold,
            suffix = metric.unit(),
            hint = "від ${formatNumber(metric.minValue)} до ${formatNumber(metric.maxValue)}",
            error = error,
            onValueChange = { onAction(SettingsAction.RuleThresholdChanged(it)) }
        )
        Text("…тоді", style = MaterialTheme.typography.bodyMedium)
        OptionChips(
            options = RuleAction.entries,
            selected = input.ruleAction,
            labelOf = { it.label() },
            onSelect = { onAction(SettingsAction.RuleActionChanged(it)) },
            enabled = input.ruleEnabled
        )
        Text(
            if (input.ruleEnabled) {
                "Правило: ${metric.label()} > ${input.ruleThreshold.ifBlank { "?" }} ${metric.unit()} → ${input.ruleAction.label()}"
            } else {
                "Правило вимкнене"
            },
            style = MaterialTheme.typography.bodyMedium,
            fontWeight = FontWeight.SemiBold
        )
    }
}

@Preview(showBackground = true)
@Composable
private fun CustomRuleCardPreview() {
    ImpactLoggerTheme {
        CustomRuleCard(input = SettingsInput.from(AppSettings()), error = null, onAction = {})
    }
}
